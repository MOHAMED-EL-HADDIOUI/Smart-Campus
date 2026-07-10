package fr.smartcampus.infrastructure.security.secrets;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class SecretsService {

    private final VaultIntegration vaultIntegration;
    private final AWSSecretsManager awsSecretsManager;

    @Value("${security.secrets.provider:local}")
    private String secretsProvider;

    private final Map<String, SecretMetadata> secretMetadata = new ConcurrentHashMap<>();

    public String getSecret(String secretName) {
        log.info("Retrieving secret: {}", secretName);

        return switch (secretsProvider.toLowerCase()) {
            case "vault" -> vaultIntegration.getSecret(secretName);
            case "aws" -> awsSecretsManager.getSecret(secretName);
            default -> getLocalSecret(secretName);
        };
    }

    public void setSecret(String secretName, String secretValue) {
        log.info("Setting secret: {}", secretName);

        switch (secretsProvider.toLowerCase()) {
            case "vault" -> vaultIntegration.setSecret(secretName, secretValue);
            case "aws" -> awsSecretsManager.setSecret(secretName, secretValue);
            default -> setLocalSecret(secretName, secretValue);
        }

        secretMetadata.put(secretName, new SecretMetadata(
                secretName,
                LocalDateTime.now(),
                null,
                secretsProvider
        ));
    }

    public void rotateSecret(String secretName, String newValue) {
        log.info("Rotating secret: {}", secretName);

        SecretMetadata metadata = secretMetadata.get(secretName);
        if (metadata != null) {
            secretMetadata.put(secretName, new SecretMetadata(
                    metadata.name(), metadata.createdAt(), LocalDateTime.now(), metadata.provider()
            ));
        }

        setSecret(secretName, newValue);
    }

    public void deleteSecret(String secretName) {
        log.info("Deleting secret: {}", secretName);

        switch (secretsProvider.toLowerCase()) {
            case "vault" -> vaultIntegration.deleteSecret(secretName);
            case "aws" -> awsSecretsManager.deleteSecret(secretName);
            default -> deleteLocalSecret(secretName);
        }

        secretMetadata.remove(secretName);
    }

    public Map<String, SecretMetadata> listSecrets() {
        return Map.copyOf(secretMetadata);
    }

    private String getLocalSecret(String secretName) {
        // Local development fallback - in production, always use vault or AWS
        log.warn("Using local secret storage (not recommended for production)");
        return System.getenv(secretName.toUpperCase().replace(".", "_"));
    }

    private void setLocalSecret(String secretName, String secretValue) {
        log.warn("Local secret storage is not persistent");
    }

    private void deleteLocalSecret(String secretName) {
        log.warn("Local secret deletion is not persistent");
    }

    public record SecretMetadata(
            String name,
            LocalDateTime createdAt,
            LocalDateTime lastRotatedAt,
            String provider
    ) {}
}
