package io.gardeshpay.sdk;

import java.net.http.HttpClient;

/** Options for {@link GardeshPay}. */
public final class GardeshPayOptions {
    private String apiKey;
    private String hmacSecret;
    private String baseUrl;
    private HttpClient httpClient;
    private int timeoutMs = 30_000;

    public String getApiKey() { return apiKey; }
    public GardeshPayOptions apiKey(String apiKey) { this.apiKey = apiKey; return this; }

    public String getHmacSecret() { return hmacSecret; }
    public GardeshPayOptions hmacSecret(String hmacSecret) { this.hmacSecret = hmacSecret; return this; }

    /** Public Merchant API base including {@code /v1}, e.g. {@code https://api.example.com/v1}. */
    public String getBaseUrl() { return baseUrl; }
    public GardeshPayOptions baseUrl(String baseUrl) { this.baseUrl = baseUrl; return this; }

    public HttpClient getHttpClient() { return httpClient; }
    public GardeshPayOptions httpClient(HttpClient httpClient) { this.httpClient = httpClient; return this; }

    public int getTimeoutMs() { return timeoutMs; }
    public GardeshPayOptions timeoutMs(int timeoutMs) { this.timeoutMs = timeoutMs; return this; }
}
