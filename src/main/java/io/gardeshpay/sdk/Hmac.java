package io.gardeshpay.sdk;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.UUID;

/**
 * Merchant API HMAC helpers (must match Node / Java HmacSigner).
 */
public final class Hmac {
    private Hmac() {}

    /** SHA-256 hex of UTF-8 body (empty string when body is empty). */
    public static String sha256Hex(String body) {
        byte[] bytes = body == null ? new byte[0] : body.getBytes(StandardCharsets.UTF_8);
        return sha256Hex(bytes);
    }

    public static String sha256Hex(byte[] body) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            return toHex(md.digest(body == null ? new byte[0] : body));
        } catch (Exception e) {
            throw new IllegalStateException("SHA-256 not available", e);
        }
    }

    /**
     * Merchant API canonical string:
     * {@code METHOD\nPATH?QUERY\nTIMESTAMP\nNONCE\nSHA256_HEX(body)}
     */
    public static String merchantCanonical(
            String method,
            String pathWithQuery,
            String timestamp,
            String nonce,
            String bodySha256Hex) {
        return String.join("\n", method, pathWithQuery, timestamp, nonce, bodySha256Hex);
    }

    /** Base64(HMAC-SHA256(secret, canonical)) — value for {@code X-Signature}. */
    public static String hmacSha256Base64(String secret, String canonical) {
        return java.util.Base64.getEncoder().encodeToString(hmacSha256(secret, canonical));
    }

    /** Hex(HMAC-SHA256(secret, message)) — used for live webhook signatures. */
    public static String hmacSha256Hex(String secret, String message) {
        return toHex(hmacSha256(secret, message));
    }

    public static String signMerchantRequest(
            String secret,
            String method,
            String pathWithQuery,
            String timestamp,
            String nonce,
            String body) {
        String bodyHash = sha256Hex(body == null ? "" : body);
        String canonical = merchantCanonical(
                method.toUpperCase(),
                pathWithQuery,
                timestamp,
                nonce,
                bodyHash);
        return hmacSha256Base64(secret, canonical);
    }

    public static String newNonce() {
        return "n-" + UUID.randomUUID();
    }

    public static String newIdempotencyKey() {
        return UUID.randomUUID().toString();
    }

    public static String unixSeconds() {
        return String.valueOf(System.currentTimeMillis() / 1000L);
    }

    public static String unixSeconds(long epochMillis) {
        return String.valueOf(epochMillis / 1000L);
    }

    public static boolean safeEqualHex(String a, String b) {
        if (a == null || b == null) return false;
        byte[] left = a.getBytes(StandardCharsets.UTF_8);
        byte[] right = b.getBytes(StandardCharsets.UTF_8);
        if (left.length != right.length) return false;
        int diff = 0;
        for (int i = 0; i < left.length; i++) {
            diff |= left[i] ^ right[i];
        }
        return diff == 0;
    }

    private static byte[] hmacSha256(String secret, String message) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
            return mac.doFinal(message.getBytes(StandardCharsets.UTF_8));
        } catch (Exception e) {
            throw new IllegalStateException("HMAC-SHA256 failed", e);
        }
    }

    private static String toHex(byte[] bytes) {
        StringBuilder sb = new StringBuilder(bytes.length * 2);
        for (byte b : bytes) {
            sb.append(String.format("%02x", b));
        }
        return sb.toString();
    }
}
