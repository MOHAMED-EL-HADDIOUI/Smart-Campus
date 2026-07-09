package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.ApiKey;
import fr.smartcampus.infrastructure.persistence.repository.ApiKeyRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.security.spec.InvalidKeySpecException;
import java.time.LocalDateTime;
import java.util.Base64;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ApiKeyService {

    private static final String KEY_PREFIX = "sc_";
    private static final int KEY_LENGTH = 40;
    private static final int SALT_LENGTH = 16;
    private static final int ITERATIONS = 10000;
    private static final int KEY_HASH_LENGTH = 256;

    private final ApiKeyRepository apiKeyRepository;

    public ApiKey generateApiKey(Long userId, String name) {
        String rawKey = generateRawApiKey();
        byte[] salt = generateSalt();
        String keyHash = hashKey(rawKey, salt);

        ApiKey apiKey = ApiKey.builder()
                .keyHash(keyHash)
                .keyPrefix(rawKey.substring(0, 8))
                .name(name)
                .userId(userId)
                .isActive(true)
                .expiresAt(LocalDateTime.now().plusDays(90))
                .build();

        ApiKey saved = apiKeyRepository.save(apiKey);
        saved.setKeyHash(rawKey);
        return saved;
    }

    @Transactional(readOnly = true)
    public boolean validateApiKey(String key) {
        if (key == null || !key.startsWith(KEY_PREFIX)) {
            return false;
        }
        return apiKeyRepository.findByKeyHashAndIsActiveTrue(key)
                .filter(apiKey -> apiKey.getExpiresAt() == null || apiKey.getExpiresAt().isAfter(LocalDateTime.now()))
                .isPresent();
    }

    public void revokeApiKey(Long id) {
        ApiKey apiKey = apiKeyRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("API key not found with id: " + id));
        apiKey.setActive(false);
        apiKeyRepository.save(apiKey);
    }

    @Transactional(readOnly = true)
    public Page<ApiKey> getApiKeysByUser(Long userId, Pageable pageable) {
        return apiKeyRepository.findByUserId(userId, pageable);
    }

    @Transactional(readOnly = true)
    public List<ApiKey> getActiveApiKeysByUser(Long userId) {
        return apiKeyRepository.findByUserIdAndIsActiveTrue(userId);
    }

    private String generateRawApiKey() {
        SecureRandom random = new SecureRandom();
        byte[] keyBytes = new byte[KEY_LENGTH];
        random.nextBytes(keyBytes);
        return KEY_PREFIX + Base64.getUrlEncoder().withoutPadding().encodeToString(keyBytes);
    }

    private byte[] generateSalt() {
        SecureRandom random = new SecureRandom();
        byte[] salt = new byte[SALT_LENGTH];
        random.nextBytes(salt);
        return salt;
    }

    private String hashKey(String key, byte[] salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(key.toCharArray(), salt, ITERATIONS, KEY_HASH_LENGTH);
            SecretKeyFactory factory = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256");
            byte[] hash = factory.generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(salt) + ":" + Base64.getEncoder().encodeToString(hash);
        } catch (NoSuchAlgorithmException | InvalidKeySpecException e) {
            throw new RuntimeException("Failed to hash API key", e);
        }
    }
}
