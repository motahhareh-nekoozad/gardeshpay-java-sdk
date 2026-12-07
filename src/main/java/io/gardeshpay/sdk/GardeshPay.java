package io.gardeshpay.sdk;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.URLEncoder;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.time.Duration;
import java.util.Objects;

/**
 * Official GardeshPay Merchant API client (mirrors Node class {@code GardeshPay}).
 */
public final class GardeshPay {
    private static final ObjectMapper MAPPER = new ObjectMapper();

    private final String apiKey;
    private final String hmacSecret;
    private final String baseUrl;
    private final HttpClient http;
    private final Duration timeout;

    public GardeshPay(GardeshPayOptions options) {
        Objects.requireNonNull(options, "options");
        if (isBlank(options.getApiKey())) throw new IllegalArgumentException("apiKey is required");
        if (isBlank(options.getHmacSecret())) throw new IllegalArgumentException("hmacSecret is required");
        if (isBlank(options.getBaseUrl())) {
            throw new IllegalArgumentException("baseUrl is required (include /v1)");
        }
        this.apiKey = options.getApiKey().trim();
        this.hmacSecret = options.getHmacSecret().trim();
        this.baseUrl = trimTrailingSlash(options.getBaseUrl().trim());
        int timeoutMs = options.getTimeoutMs() > 0 ? options.getTimeoutMs() : 30_000;
        this.timeout = Duration.ofMillis(timeoutMs);
        this.http = options.getHttpClient() != null
                ? options.getHttpClient()
                : HttpClient.newBuilder().connectTimeout(this.timeout).build();
    }

    public String getApiKey() { return apiKey; }
    public String getHmacSecret() { return hmacSecret; }
    public String getBaseUrl() { return baseUrl; }

    /** Create a payment and get checkout / start-pay URLs. */
    public CreatePaymentResult createPayment(CreatePaymentInput input) {
        Objects.requireNonNull(input, "input");
        ObjectNode body = MAPPER.createObjectNode();
        putIfPresent(body, "orderRef", input.getOrderRef());
        body.put("amountRial", input.getAmountRial());
        putIfPresent(body, "returnUrl", input.getReturnUrl());
        putIfPresent(body, "callbackUrl", input.getCallbackUrl());
        putIfPresent(body, "description", input.getDescription());
        if (input.getExpiresInSec() != null) body.put("expiresInSec", input.getExpiresInSec());
        putIfPresent(body, "gatewayId", input.getGatewayId());
        putIfPresent(body, "customerMobile", input.getCustomerMobile());
        putIfPresent(body, "customerFullName", input.getCustomerFullName());

        String idem = isBlank(input.getIdempotencyKey())
                ? Hmac.newIdempotencyKey()
                : input.getIdempotencyKey();

        return request("POST", "/payments", body, idem, input.getCorrelationId(), CreatePaymentResult.class);
    }

    /** GET payment status (masked). */
    public PaymentResult getPayment(String paymentId) {
        if (isBlank(paymentId)) throw new IllegalArgumentException("paymentId is required");
        String path = "/payments/" + urlEncode(paymentId);
        return request("GET", path, null, null, null, PaymentResult.class);
    }

    /**
     * Authoritative verify before fulfillment (idempotent).
     * Fulfill only when {@code status.equals("SUCCEEDED")}.
     */
    public VerifyPaymentResult verifyPayment(String paymentId) {
        return verifyPayment(paymentId, null);
    }

    public VerifyPaymentResult verifyPayment(String paymentId, String idempotencyKey) {
        if (isBlank(paymentId)) throw new IllegalArgumentException("paymentId is required");
        String path = "/payments/" + urlEncode(paymentId) + "/verify";
        String idem = isBlank(idempotencyKey) ? Hmac.newIdempotencyKey() : idempotencyKey;
        // Empty body — matches typical verify clients; HMAC hashes empty string.
        return request("POST", path, null, idem, null, VerifyPaymentResult.class);
    }

    private <T> T request(
            String method,
            String path,
            ObjectNode body,
            String idempotencyKey,
            String correlationId,
            Class<T> type) {
        String pathWithQuery = path.startsWith("/") ? path : "/" + path;
        String url = baseUrl + pathWithQuery;

        String bodyText;
        try {
            bodyText = ("GET".equals(method) || body == null) ? "" : MAPPER.writeValueAsString(body);
        } catch (Exception e) {
            throw new GardeshPayException("failed to serialize body", 0);
        }

        String timestamp = Hmac.unixSeconds();
        String nonce = Hmac.newNonce();
        // Sign against the public path as exposed under /v1 (matches Java filter).
        String signPath = "/v1" + pathWithQuery;
        String signature = Hmac.signMerchantRequest(
                hmacSecret, method, signPath, timestamp, nonce, bodyText);

        HttpRequest.Builder builder = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(timeout)
                .header("Accept", "application/json")
                .header("X-Api-Key", apiKey)
                .header("X-Timestamp", timestamp)
                .header("X-Nonce", nonce)
                .header("X-Signature", signature);

        if (!isBlank(idempotencyKey)) builder.header("Idempotency-Key", idempotencyKey);
        if (!isBlank(correlationId)) builder.header("X-Correlation-Id", correlationId);

        if (bodyText.isEmpty()) {
            builder.method(method, HttpRequest.BodyPublishers.noBody());
        } else {
            builder.header("Content-Type", "application/json");
            builder.method(method, HttpRequest.BodyPublishers.ofString(bodyText, StandardCharsets.UTF_8));
        }

        HttpResponse<String> res;
        try {
            res = http.send(builder.build(), HttpResponse.BodyHandlers.ofString(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new GardeshPayException(e.getMessage() != null ? e.getMessage() : "network error", 0);
        }

        String text = res.body() == null ? "" : res.body();
        JsonNode json = null;
        if (!text.isEmpty()) {
            try {
                json = MAPPER.readTree(text);
            } catch (Exception ignored) {
                json = null;
            }
        }

        if (res.statusCode() < 200 || res.statusCode() >= 300) {
            ProblemDetails problem = null;
            if (json != null && json.isObject()) {
                problem = MAPPER.convertValue(json, ProblemDetails.class);
            }
            String message = "HTTP " + res.statusCode();
            if (problem != null) {
                if (!isBlank(problem.getDetail())) message = problem.getDetail();
                else if (!isBlank(problem.getTitle())) message = problem.getTitle();
            }
            throw new GardeshPayException(
                    message,
                    res.statusCode(),
                    problem != null ? problem.getCode() : null,
                    problem != null ? problem.getCorrelationId() : null,
                    problem,
                    text);
        }

        try {
            JsonNode payload = json;
            if (json != null && json.isObject() && json.has("data")) {
                payload = json.get("data");
            }
            if (payload == null || payload.isNull()) {
                throw new GardeshPayException("empty response", res.statusCode(), null, null, null, text);
            }
            return MAPPER.convertValue(payload, type);
        } catch (GardeshPayException e) {
            throw e;
        } catch (Exception e) {
            throw new GardeshPayException("failed to parse response", res.statusCode(), null, null, null, text);
        }
    }

    private static void putIfPresent(ObjectNode node, String key, String value) {
        if (!isBlank(value)) node.put(key, value);
    }

    private static boolean isBlank(String s) {
        return s == null || s.trim().isEmpty();
    }

    private static String trimTrailingSlash(String s) {
        int end = s.length();
        while (end > 0 && s.charAt(end - 1) == '/') end--;
        return s.substring(0, end);
    }

    private static String urlEncode(String value) {
        return URLEncoder.encode(value, StandardCharsets.UTF_8).replace("+", "%20");
    }
}
