package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.ApiKeyService;
import fr.smartcampus.domain.entity.ApiKey;
import fr.smartcampus.infrastructure.persistence.repository.ApiKeyRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ApiKeyService Tests")
class ApiKeyServiceTest {

    @Mock
    private ApiKeyRepository apiKeyRepository;

    @InjectMocks
    private ApiKeyService apiKeyService;

    @Test
    @DisplayName("Should generate API key with prefix sc_")
    void generateApiKey_shouldReturnKeyWithPrefix() {
        when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(inv -> {
            ApiKey key = inv.getArgument(0);
            key.setId(1L);
            return key;
        });

        ApiKey result = apiKeyService.generateApiKey(1L, "My App Key");

        assertThat(result).isNotNull();
        assertThat(result.getKeyHash()).startsWith("sc_");
        assertThat(result.isActive()).isTrue();
        assertThat(result.getExpiresAt()).isAfter(LocalDateTime.now());
        assertThat(result.getName()).isEqualTo("My App Key");
        assertThat(result.getUserId()).isEqualTo(1L);
        verify(apiKeyRepository).save(any(ApiKey.class));
    }

    @Test
    @DisplayName("Should validate active API key")
    void validateApiKey_shouldReturnTrueForValidKey() {
        String key = "sc_testkey123456789";
        ApiKey apiKey = ApiKey.builder()
                .id(1L)
                .keyHash(key)
                .isActive(true)
                .expiresAt(LocalDateTime.now().plusDays(30))
                .build();

        when(apiKeyRepository.findByKeyHashAndIsActiveTrue(key)).thenReturn(Optional.of(apiKey));

        boolean result = apiKeyService.validateApiKey(key);

        assertThat(result).isTrue();
    }

    @Test
    @DisplayName("Should reject null API key")
    void validateApiKey_shouldReturnFalseForNull() {
        boolean result = apiKeyService.validateApiKey(null);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Should reject API key without sc_ prefix")
    void validateApiKey_shouldReturnFalseForWrongPrefix() {
        boolean result = apiKeyService.validateApiKey("invalid_key");

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Should reject expired API key")
    void validateApiKey_shouldReturnFalseForExpiredKey() {
        String key = "sc_expiredkey12345";
        ApiKey apiKey = ApiKey.builder()
                .id(1L)
                .keyHash(key)
                .isActive(true)
                .expiresAt(LocalDateTime.now().minusDays(1))
                .build();

        when(apiKeyRepository.findByKeyHashAndIsActiveTrue(key)).thenReturn(Optional.of(apiKey));

        boolean result = apiKeyService.validateApiKey(key);

        assertThat(result).isFalse();
    }

    @Test
    @DisplayName("Should revoke API key")
    void revokeApiKey_shouldDeactivateKey() {
        ApiKey apiKey = ApiKey.builder()
                .id(1L)
                .isActive(true)
                .build();

        when(apiKeyRepository.findById(1L)).thenReturn(Optional.of(apiKey));
        when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(inv -> inv.getArgument(0));

        apiKeyService.revokeApiKey(1L);

        assertThat(apiKey.isActive()).isFalse();
        verify(apiKeyRepository).save(apiKey);
    }

    @Test
    @DisplayName("Should throw RuntimeException when revoking non-existent key")
    void revokeApiKey_shouldThrowWhenNotFound() {
        when(apiKeyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> apiKeyService.revokeApiKey(99L))
                .isInstanceOf(RuntimeException.class)
                .hasMessageContaining("API key not found");
    }

    @Test
    @DisplayName("Should get API keys by user with pagination")
    void getApiKeysByUser_shouldReturnPaginatedKeys() {
        Pageable pageable = PageRequest.of(0, 10);
        ApiKey key = ApiKey.builder().id(1L).userId(1L).name("Key 1").build();
        Page<ApiKey> page = new PageImpl<>(List.of(key), pageable, 1);

        when(apiKeyRepository.findByUserId(1L, pageable)).thenReturn(page);

        Page<ApiKey> result = apiKeyService.getApiKeysByUser(1L, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should get active API keys by user")
    void getActiveApiKeysByUser_shouldReturnActiveKeys() {
        ApiKey key = ApiKey.builder().id(1L).userId(1L).isActive(true).build();
        when(apiKeyRepository.findByUserIdAndIsActiveTrue(1L)).thenReturn(List.of(key));

        List<ApiKey> result = apiKeyService.getActiveApiKeysByUser(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).isActive()).isTrue();
    }
}
