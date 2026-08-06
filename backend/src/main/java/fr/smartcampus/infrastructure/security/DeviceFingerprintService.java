package fr.smartcampus.infrastructure.security;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.util.Base64;

/**
 * Device fingerprinting for session security.
 * Generates device fingerprints from request headers.
 */
@Component
@Slf4j
public class DeviceFingerprintService {

    /**
     * Generate a device fingerprint from request headers.
     */
    public String generateFingerprint(String userAgent, String acceptLanguage, String acceptEncoding) {
        try {
            StringBuilder sb = new StringBuilder();
            sb.append(sanitize(userAgent));
            sb.append("|");
            sb.append(sanitize(acceptLanguage));
            sb.append("|");
            sb.append(sanitize(acceptEncoding));

            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(sb.toString().getBytes(StandardCharsets.UTF_8));

            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            log.error("Failed to generate device fingerprint", e);
            return "unknown";
        }
    }

    /**
     * Validate that a fingerprint matches the current request.
     */
    public boolean validateFingerprint(String storedFingerprint, String currentFingerprint) {
        if (storedFingerprint == null || currentFingerprint == null) {
            return false;
        }
        return storedFingerprint.equals(currentFingerprint);
    }

    /**
     * Check if the device has changed since last login.
     */
    public boolean isDeviceChanged(String storedFingerprint, String userAgent, String acceptLanguage, String acceptEncoding) {
        String currentFingerprint = generateFingerprint(userAgent, acceptLanguage, acceptEncoding);
        return !currentFingerprint.equals(storedFingerprint);
    }

    private String sanitize(String input) {
        if (input == null) return "";
        return input.replaceAll("[^a-zA-Z0-9\\s\\-]", "").trim();
    }
}
