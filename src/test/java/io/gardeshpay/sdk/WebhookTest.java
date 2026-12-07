package io.gardeshpay.sdk;

import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class WebhookTest {

    @Test
    void verifyAcceptsLivePayGateSignature() {
        String secret = "test-secret-16chars";
        String rawBody = "{\"paymentId\":\"p1\",\"status\":\"SUCCEEDED\"}";
        String ts = "1698052800";
        String sig = Hmac.hmacSha256Hex(secret, ts + "." + rawBody);

        Map<String, String> headers = new HashMap<>();
        headers.put("X-PayGate-Signature", "sha256=" + sig);
        headers.put("X-PayGate-Timestamp", ts);
        headers.put("X-PayGate-Event", "payment.succeeded");

        Webhooks.VerifyResult result = Webhooks.verify(secret, rawBody, headers, 300, 1698052800L);
        assertTrue(result.isOk());
        assertEquals("payment.succeeded", result.getEventType());
    }

    @Test
    void verifyRejectsBadSignature() {
        Map<String, String> headers = new HashMap<>();
        headers.put("X-PayGate-Signature", "sha256=deadbeef");
        headers.put("X-PayGate-Timestamp", "1698052800");

        Webhooks.VerifyResult result = Webhooks.verify(
                "test-secret-16chars", "{}", headers, 300, 1698052800L);
        assertFalse(result.isOk());
        assertEquals("invalid signature", result.getReason());
    }

    @Test
    void verifyAcceptsPg365Header() {
        String secret = "test-secret-16chars";
        String rawBody = "{\"ok\":true}";
        String ts = "1698052800";
        String v1 = Hmac.hmacSha256Hex(secret, ts + "." + rawBody);

        Map<String, String> headers = new HashMap<>();
        headers.put("X-PG365-Signature", "t=" + ts + ",v1=" + v1);

        Webhooks.VerifyResult result = Webhooks.verify(secret, rawBody, headers, 300, 1698052800L);
        assertTrue(result.isOk());
        assertEquals(ts, result.getTimestamp());
    }
}
