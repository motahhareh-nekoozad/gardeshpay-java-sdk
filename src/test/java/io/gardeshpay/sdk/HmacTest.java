package io.gardeshpay.sdk;

import org.junit.jupiter.api.Test;

import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class HmacTest {

    @Test
    void matchesPlatformContractsFixtureWhenPresent() throws Exception {
        Path fixture = Path.of("..", "platform-contracts", "fixtures", "merchant-api-hmac.json")
                .toAbsolutePath()
                .normalize();
        if (!Files.exists(fixture)) {
            signMerchantRequestIsStable();
            return;
        }

        String raw = Files.readString(fixture);
        // Minimal parse without requiring Jackson in test helpers beyond what's available
        String method = jsonString(raw, "method");
        String pathWithQuery = jsonString(raw, "pathWithQuery");
        String timestamp = jsonString(raw, "timestamp");
        String nonce = jsonString(raw, "nonce");
        String body = jsonString(raw, "body");
        String bodySha256Hex = jsonString(raw, "bodySha256Hex");
        String secret = jsonString(raw, "secret");

        assertEquals(bodySha256Hex, Hmac.sha256Hex(body));

        String canonical = Hmac.merchantCanonical(method, pathWithQuery, timestamp, nonce, bodySha256Hex);
        String signature = Hmac.hmacSha256Base64(secret, canonical);
        String got = Hmac.signMerchantRequest(secret, method, pathWithQuery, timestamp, nonce, body);
        assertEquals(signature, got);
        assertTrue(signature.matches("^[A-Za-z0-9+/=]+$"));
    }

    @Test
    void signMerchantRequestIsStable() {
        String body =
                "{\"orderRef\":\"ORD-1001\",\"amountRial\":250000,\"returnUrl\":\"https://merchant.example/return\"}";
        String wantHash = "8a9bfcfb9ddd132d870714e8e5b3d51d2864c44e86fbc2f16502afa565f94a6c";
        assertEquals(wantHash, Hmac.sha256Hex(body));

        String sig = Hmac.signMerchantRequest(
                "test-only-not-for-production",
                "POST",
                "/v1/payments",
                "1698052800",
                "n-test-001",
                body);
        assertFalse(sig.isEmpty());
        assertTrue(sig.matches("^[A-Za-z0-9+/=]+$"));
    }

    private static String jsonString(String json, String key) {
        String needle = "\"" + key + "\"";
        int i = json.indexOf(needle);
        if (i < 0) throw new IllegalArgumentException("missing " + key);
        int colon = json.indexOf(':', i + needle.length());
        int startQuote = json.indexOf('"', colon + 1);
        StringBuilder sb = new StringBuilder();
        for (int p = startQuote + 1; p < json.length(); p++) {
            char c = json.charAt(p);
            if (c == '\\' && p + 1 < json.length()) {
                sb.append(json.charAt(p + 1));
                p++;
                continue;
            }
            if (c == '"') break;
            sb.append(c);
        }
        return sb.toString();
    }
}
