package io.gardeshpay.sdk;

import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

/**
 * Verify inbound GardeshPay / PayGate365 webhooks.
 * Webhooks are <b>notifications only</b>. Always call {@link GardeshPay#verifyPayment(String)}
 * (or GET) before fulfilling an order.
 */
public final class Webhooks {
    private Webhooks() {}

    public static final class VerifyResult {
        private final boolean ok;
        private final String reason;
        private final String timestamp;
        private final String eventType;

        private VerifyResult(boolean ok, String reason, String timestamp, String eventType) {
            this.ok = ok;
            this.reason = reason;
            this.timestamp = timestamp;
            this.eventType = eventType;
        }

        public static VerifyResult success(String timestamp, String eventType) {
            return new VerifyResult(true, null, timestamp, eventType);
        }

        public static VerifyResult failure(String reason) {
            return new VerifyResult(false, reason, null, null);
        }

        public boolean isOk() { return ok; }
        public String getReason() { return reason; }
        public String getTimestamp() { return timestamp; }
        public String getEventType() { return eventType; }
    }

    /**
     * Live notification-service signs with:
     * <ul>
     *   <li>{@code X-PayGate-Signature: sha256=<hex(HMAC-SHA256(secret, t + "." + rawBody))>}</li>
     *   <li>{@code X-PayGate-Timestamp: <unix seconds>}</li>
     * </ul>
     * Docs also mention {@code X-PG365-Signature: t=…,v1=…} — both are accepted.
     */
    public static VerifyResult verify(
            String secret,
            String rawBody,
            Map<String, String> headers) {
        return verify(secret, rawBody, headers, 300, System.currentTimeMillis() / 1000L);
    }

    public static VerifyResult verify(
            String secret,
            byte[] rawBody,
            Map<String, String> headers) {
        String raw = rawBody == null ? "" : new String(rawBody, StandardCharsets.UTF_8);
        return verify(secret, raw, headers, 300, System.currentTimeMillis() / 1000L);
    }

    public static VerifyResult verify(
            String secret,
            String rawBody,
            Map<String, String> headers,
            int skewSeconds,
            long nowSeconds) {
        String raw = rawBody == null ? "" : rawBody;

        String paygateSig = header(headers, "X-PayGate-Signature");
        String paygateTs = header(headers, "X-PayGate-Timestamp");
        if (paygateSig != null && !paygateSig.isEmpty() && paygateTs != null && !paygateTs.isEmpty()) {
            long ts;
            try {
                ts = Long.parseLong(paygateTs);
            } catch (NumberFormatException e) {
                return VerifyResult.failure("timestamp skew");
            }
            if (Math.abs(nowSeconds - ts) > skewSeconds) {
                return VerifyResult.failure("timestamp skew");
            }
            String expectedHex = Hmac.hmacSha256Hex(secret, paygateTs + "." + raw);
            String presented = paygateSig;
            if (presented.regionMatches(true, 0, "sha256=", 0, 7)) {
                presented = presented.substring(7).trim();
            }
            if (!Hmac.safeEqualHex(expectedHex, presented)) {
                return VerifyResult.failure("invalid signature");
            }
            return VerifyResult.success(paygateTs, header(headers, "X-PayGate-Event"));
        }

        String pg365 = header(headers, "X-PG365-Signature");
        if (pg365 != null && !pg365.isEmpty()) {
            Map<String, String> parts = new HashMap<>();
            for (String piece : pg365.split(",")) {
                String trimmed = piece.trim();
                int eq = trimmed.indexOf('=');
                if (eq <= 0) continue;
                parts.put(trimmed.substring(0, eq), trimmed.substring(eq + 1));
            }
            String t = parts.get("t");
            String v1 = parts.get("v1");
            if (t == null || t.isEmpty() || v1 == null || v1.isEmpty()) {
                return VerifyResult.failure("malformed X-PG365-Signature");
            }
            long ts;
            try {
                ts = Long.parseLong(t);
            } catch (NumberFormatException e) {
                return VerifyResult.failure("timestamp skew");
            }
            if (Math.abs(nowSeconds - ts) > skewSeconds) {
                return VerifyResult.failure("timestamp skew");
            }
            String expected = Hmac.hmacSha256Hex(secret, t + "." + raw);
            if (!Hmac.safeEqualHex(expected, v1)) {
                return VerifyResult.failure("invalid signature");
            }
            return VerifyResult.success(t, null);
        }

        return VerifyResult.failure("missing webhook signature headers");
    }

    private static String header(Map<String, String> headers, String name) {
        if (headers == null) return null;
        String direct = headers.get(name);
        if (direct != null && !direct.isEmpty()) return direct;
        String lower = headers.get(name.toLowerCase(Locale.ROOT));
        if (lower != null && !lower.isEmpty()) return lower;
        for (Map.Entry<String, String> e : headers.entrySet()) {
            if (e.getKey() != null && e.getKey().equalsIgnoreCase(name)) {
                return e.getValue();
            }
        }
        return null;
    }
}
