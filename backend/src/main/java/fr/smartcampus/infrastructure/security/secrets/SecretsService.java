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

    public String getSecret(String name) {
        log.info("Retrieving secret: {}", name);

        return switch (secretsProvider.toLowerCase()) {
            case "vault" -> vaultIntegration.getSecret(name);
            case "aws" -> awsSecretsManager.getSecret(name);
            default -> getLocalSecret(name);
        };
    }

    public void setSecret(String name, String value) {
        log.info("Setting secret: {}", name);

        switch (secretsProvider.toLowerCase()) {
            case "vault" -> vaultIntegration.setSecret(name, value);
            case "aws" -> awsSecretsManager.setSecret(name, value);
            default -> setLocalSecret(name, value);
        }

        secretMetadata.put(name, new SecretMetadata(
                name,
                LocalDateTime.now(),
                null,
                secretsProvider
        ));
    }

    public void rotateSecret(String name, String newValue) {
        log.info("Rotating secret: {}", name);

        SecretMetadata metadata = secretMetadata.get(name);
        if (metadata != null) {
            secretMetadata.put(name, new SecretMetadata(
                    metadata.name(), metadata.createdAt(), LocalDateTime.now(), metadata.provider()
            ));
        }

        setSecret(name, newValue);
    }

    public void deleteSecret(String name) {
        log.info("Deleting secret: {}", name);

        switch (secretsProvider.toLowerCase()) {
            case "vault" -> vaultIntegration.deleteSecret(name);
            case "aws" -> awsSecretsManager.deleteSecret(name);
            default -> deleteLocalSecret(name);
        }

        secretMetadata.remove(name);
    }

    public Map<String, SecretMetadata> listSecrets() {
        return Map.copyOf(secretMetadata);
    }

    private String getLocalSecret(String name) {
        // Local development fallback - in production, always use vault or AWS
        log.warn("Using local secret storage (not recommended for production)");
        return System.getenv(name.toUpperCase().replace(".", "_"));
    }

    private void setLocalSecret(String name, String value) {
        log.warn("Local secret storage is not persistent");
    }

    private void deleteLocalSecret(String name) {
        log.warn("Local secret deletion is not persistent");
    }

    public record SecretMetadata(
            String name,
            LocalDateTime createdAt,
            LocalDateTime lastRotatedAt,
            String provider
    ) {}
}