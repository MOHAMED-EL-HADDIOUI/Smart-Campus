package fr.smartcampus.shared.security;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.HexFormat;

/**
 * HMAC-SHA256 signature verification for incoming webhooks.
 * Senders sign the raw request body with a per-trigger secret and provide
 * the hex digest in the {@code X-Webhook-Signature} header.
 */
public final class WebhookSignatureVerifier {

    public static final String SIGNATURE_HEADER = "X-Webhook-Signature";

    private static final String HMAC_ALGORITHM = "HmacSHA256";

    private WebhookSignatureVerifier() {
    }

    public static String sign(String secret, String payload) {
        try {
            Mac mac = Mac.getInstance(HMAC_ALGORITHM);
            mac.init(new SecretKeySpec(secret.getBytes(StandardCharsets.UTF_8), HMAC_ALGORITHM));
            return HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
        } catch (Exception e) {
            throw new IllegalStateException("Unable to sign webhook payload", e);
        }
    }

    /**
     * Constant-time comparison of the provided signature against the expected
     * HMAC-SHA256 digest of the raw payload.
     */
    public static boolean isValid(String secret, String payload, String providedSignature) {
        if (secret == null || secret.isBlank() || providedSignature == null || providedSignature.isBlank()) {
            return false;
        }
        String expected = sign(secret, payload);
        return MessageDigest.isEqual(
                expected.getBytes(StandardCharsets.UTF_8),
                providedSignature.getBytes(StandardCharsets.UTF_8));
    }
}