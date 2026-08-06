package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.ApiKeyService;
import fr.smartcampus.domain.entity.ApiKey;
import fr.smartcampus.infrastructure.persistence.repository.ApiKeyRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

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
    @DisplayName("Should create API key returning raw key once")
    void createApiKey_shouldReturnRawKeyOnce() {
        when(apiKeyRepository.save(any(ApiKey.class))).thenAnswer(inv -> {
            ApiKey key = inv.getArgument(0);
            key.setId(1L);
            return key;
        });

        ApiKeyService.ApiKeyResult result = apiKeyService.createApiKey(1L, "My App Key", List.of("read"), 5L);

        assertThat(result).isNotNull();
        assertThat(result.apiKey().getId()).isEqualTo(1L);
        assertThat(result.apiKey().getOrganizationId()).isEqualTo(1L);
        assertThat(result.apiKey().getName()).isEqualTo("My App Key");
        assertThat(result.apiKey().getKeyHash()).isNotEqualTo(result.rawKey());
        assertThat(result.rawKey()).startsWith("sk_");
        verify(apiKeyRepository).save(any(ApiKey.class));
    }

    @Test
    @DisplayName("Should list API keys for an organization")
    void getApiKeys_shouldReturnOrganizationKeys() {
        ApiKey key = ApiKey.builder().id(1L).organizationId(1L).name("Key 1").build();
        when(apiKeyRepository.findByOrganizationId(1L)).thenReturn(List.of(key));

        List<ApiKey> result = apiKeyService.getApiKeys(1L);

        assertThat(result).hasSize(1);
        assertThat(result.get(0).getOrganizationId()).isEqualTo(1L);
    }

    @Test
    @DisplayName("Should get API key by id")
    void getApiKey_shouldReturnKey() {
        ApiKey key = ApiKey.builder().id(1L).organizationId(1L).name("Key 1").build();
        when(apiKeyRepository.findById(1L)).thenReturn(Optional.of(key));

        ApiKey result = apiKeyService.getApiKey(1L);

        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getName()).isEqualTo("Key 1");
    }

    @Test
    @DisplayName("Should throw when getting non-existent API key")
    void getApiKey_shouldThrowWhenNotFound() {
        when(apiKeyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> apiKeyService.getApiKey(99L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    @DisplayName("Should validate an active, non-expired API key")
    void validateApiKey_shouldReturnKeyForValidKey() {
        ApiKey apiKey = ApiKey.builder()
                .id(1L)
                .organizationId(1L)
                .keyHash("stored-hash")
                .expiresAt(LocalDateTime.now().plusDays(30))
                .build();

        when(apiKeyRepository.findByKeyHash(any(String.class))).thenReturn(Optional.of(apiKey));

        ApiKey result = apiKeyService.validateApiKey("sk_someRawKey");

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        verify(apiKeyRepository).save(apiKey);
    }

    @Test
    @DisplayName("Should reject API key with unknown hash")
    void validateApiKey_shouldThrowForUnknownKey() {
        when(apiKeyRepository.findByKeyHash(any(String.class))).thenReturn(Optional.empty());

        assertThatThrownBy(() -> apiKeyService.validateApiKey("sk_unknown"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("Invalid API key");
    }

    @Test
    @DisplayName("Should reject expired API key")
    void validateApiKey_shouldThrowForExpiredKey() {
        ApiKey apiKey = ApiKey.builder()
                .id(1L)
                .organizationId(1L)
                .keyHash("stored-hash")
                .isActive(true)
                .expiresAt(LocalDateTime.now().minusDays(1))
                .build();

        when(apiKeyRepository.findByKeyHash(any(String.class))).thenReturn(Optional.of(apiKey));

        assertThatThrownBy(() -> apiKeyService.validateApiKey("sk_expired"))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("expired or disabled");
    }

    @Test
    @DisplayName("Should deactivate API key on revocation")
    void revokeApiKey_shouldDeactivateKey() {
        ApiKey apiKey = ApiKey.builder()
                .id(1L)
                .organizationId(1L)
                .isActive(true)
                .build();

        when(apiKeyRepository.findById(1L)).thenReturn(Optional.of(apiKey));

        apiKeyService.revokeApiKey(1L, 1L);

        assertThat(apiKey.isActive()).isFalse();
        verify(apiKeyRepository).save(apiKey);
    }

    @Test
    @DisplayName("Should throw when revoking non-existent key")
    void revokeApiKey_shouldThrowWhenNotFound() {
        when(apiKeyRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> apiKeyService.revokeApiKey(99L, 1L))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("ApiKey");
    }

    @Test
    @DisplayName("Should throw when revoking key of another organization")
    void revokeApiKey_shouldThrowWhenOrgMismatch() {
        ApiKey apiKey = ApiKey.builder().id(1L).organizationId(2L).build();
        when(apiKeyRepository.findById(1L)).thenReturn(Optional.of(apiKey));

        assertThatThrownBy(() -> apiKeyService.revokeApiKey(1L, 1L))
                .isInstanceOf(BadRequestException.class)
                .hasMessageContaining("does not belong to this organization");
    }

    @Test
    @DisplayName("Should delete API key")
    void deleteApiKey_shouldDeleteKey() {
        ApiKey apiKey = ApiKey.builder().id(1L).organizationId(1L).build();
        when(apiKeyRepository.findById(1L)).thenReturn(Optional.of(apiKey));

        apiKeyService.deleteApiKey(1L, 1L);

        verify(apiKeyRepository).delete(apiKey);
    }
}