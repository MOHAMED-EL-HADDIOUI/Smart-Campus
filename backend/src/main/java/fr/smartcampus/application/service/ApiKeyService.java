package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.ApiKey;
import fr.smartcampus.infrastructure.persistence.repository.ApiKeyRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class ApiKeyService {

    private final ApiKeyRepository apiKeyRepository;

    private static final String KEY_PREFIX = "sk_";
    private static final int KEY_LENGTH = 48;

    public ApiKeyResult createApiKey(Long organizationId, String name, List<String> scopes, Long createdBy) {
        // Generate API key
        String rawKey = generateApiKey();
        String keyHash = hashApiKey(rawKey);
        String keyPrefix = rawKey.substring(0, 8);

        ApiKey apiKey = ApiKey.builder()
                .organizationId(organizationId)
                .name(name)
                .keyHash(keyHash)
                .keyPrefix(keyPrefix)
                .scopes(scopes)
                .createdBy(createdBy)
                .build();

        ApiKey saved = apiKeyRepository.save(apiKey);
        log.info("API key '{}' created for organization {}", name, organizationId);

        // Return the raw key only once
        return new ApiKeyResult(saved, rawKey);
    }

    @Transactional(readOnly = true)
    public List<ApiKey> getApiKeys(Long organizationId) {
        return apiKeyRepository.findByOrganizationId(organizationId);
    }

    @Transactional(readOnly = true)
    public ApiKey getApiKey(Long id) {
        return apiKeyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ApiKey", id));
    }

    @Transactional(readOnly = true)
    public ApiKey validateApiKey(String rawKey) {
        String keyHash = hashApiKey(rawKey);
        ApiKey apiKey = apiKeyRepository.findByKeyHash(keyHash)
                .orElseThrow(() -> new BadRequestException("Invalid API key"));

        if (!apiKey.isValid()) {
            throw new BadRequestException("API key is expired or disabled");
        }

        // Update last used
        apiKey.setLastUsedAt(LocalDateTime.now());
        apiKeyRepository.save(apiKey);

        return apiKey;
    }

    public void revokeApiKey(Long id, Long organizationId) {
        ApiKey apiKey = apiKeyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ApiKey"));

        if (!apiKey.getOrganizationId().equals(organizationId)) {
            throw new BadRequestException("API key does not belong to this organization");
        }

        apiKey.setActive(false);
        apiKeyRepository.save(apiKey);
        log.info("API key {} revoked", id);
    }

    public void deleteApiKey(Long id, Long organizationId) {
        ApiKey apiKey = apiKeyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ApiKey"));

        if (!apiKey.getOrganizationId().equals(organizationId)) {
            throw new BadRequestException("API key does not belong to this organization");
        }

        apiKeyRepository.delete(apiKey);
        log.info("API key {} deleted", id);
    }

    private String generateApiKey() {
        byte[] buffer = new byte[KEY_LENGTH];
        new SecureRandom().nextBytes(buffer);
        return KEY_PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(buffer);
    }

    private String hashApiKey(String rawKey) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(rawKey.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to hash API key", e);
        }
    }

    public record ApiKeyResult(ApiKey apiKey, String rawKey) {}
}
