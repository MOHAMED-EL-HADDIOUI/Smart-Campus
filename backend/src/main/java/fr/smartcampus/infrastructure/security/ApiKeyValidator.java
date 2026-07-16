package fr.smartcampus.infrastructure.security;

import fr.smartcampus.domain.entity.ApiKey;
import fr.smartcampus.infrastructure.persistence.repository.ApiKeyRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.Set;

/**
 * API key validation and management.
 * Handles secure API key validation with hash-based storage.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class ApiKeyValidator {

    private final ApiKeyRepository apiKeyRepository;

    /**
     * Validate an API key and return the associated organization.
     */
    public ApiKey validateApiKey(String rawApiKey) {
        if (rawApiKey == null || rawApiKey.isEmpty()) {
            return null;
        }

        String keyHash = hashApiKey(rawApiKey);
        return apiKeyRepository.findByKeyHash(keyHash)
                .filter(ApiKey::isValid)
                .orElse(null);
    }

    /**
     * Check if an API key has the required scope.
     */
    public boolean hasScope(ApiKey apiKey, String requiredScope) {
        if (apiKey == null || apiKey.getScopes() == null) {
            return false;
        }
        return apiKey.getScopes().contains(requiredScope) || apiKey.getScopes().contains("admin");
    }

    /**
     * Check if an API key is valid and not expired.
     */
    public boolean isKeyValid(ApiKey apiKey) {
        if (apiKey == null) {
            return false;
        }

        if (!apiKey.isActive()) {
            log.warn("API key is inactive: {}", apiKey.getKeyPrefix());
            return false;
        }

        if (apiKey.getExpiresAt() != null && apiKey.getExpiresAt().isBefore(LocalDateTime.now())) {
            log.warn("API key has expired: {}", apiKey.getKeyPrefix());
            return false;
        }

        return true;
    }

    /**
     * Hash an API key for secure storage.
     */
    private String hashApiKey(String rawKey) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawKey.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to hash API key", e);
        }
    }

    /**
     * Extract the prefix from an API key for display purposes.
     */
    public String extractPrefix(String rawKey) {
        if (rawKey == null || rawKey.length() < 8) {
            return "****";
        }
        return rawKey.substring(0, 8) + "...";
    }
}
