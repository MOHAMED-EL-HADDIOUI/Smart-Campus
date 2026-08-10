package fr.smartcampus.infrastructure.security.secrets;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.auth.credentials.DefaultCredentialsProvider;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.secretsmanager.SecretsManagerClient;
import software.amazon.awssdk.services.secretsmanager.model.*;

@Component
@Slf4j
public class AWSSecretsManager {

    @Value("${security.aws.region:us-east-1}")
    private String awsRegion;

    private SecretsManagerClient getClient() {
        return SecretsManagerClient.builder()
                .region(Region.of(awsRegion))
                .credentialsProvider(DefaultCredentialsProvider.create())
                .build();
    }

    public String getSecret(String name) {
        try (SecretsManagerClient client = getClient()) {
            GetSecretValueRequest request = GetSecretValueRequest.builder()
                    .secretId(name)
                    .build();

            GetSecretValueResponse response = client.getSecretValue(request);
            return response.secretString();
        } catch (Exception e) {
            log.error("Failed to retrieve secret from AWS: {}", name, e);
            throw new RuntimeException("Failed to retrieve secret from AWS", e);
        }
    }

    public void setSecret(String name, String secretValue) {
        try (SecretsManagerClient client = getClient()) {
            try {
                // Try to update existing secret
                UpdateSecretRequest updateRequest = UpdateSecretRequest.builder()
                        .secretId(name)
                        .secretString(secretValue)
                        .build();
                client.updateSecret(updateRequest);
                log.info("Secret updated in AWS: {}", name);
            } catch (ResourceNotFoundException e) {
                // Create new secret if it doesn't exist
                CreateSecretRequest createRequest = CreateSecretRequest.builder()
                        .name(name)
                        .secretString(secretValue)
                        .build();
                client.createSecret(createRequest);
                log.info("Secret created in AWS: {}", name);
            }
        }
    }

    public void deleteSecret(String name) {
        try (SecretsManagerClient client = getClient()) {
            DeleteSecretRequest request = DeleteSecretRequest.builder()
                    .secretId(name)
                    .forceDeleteWithoutRecovery(true)
                    .build();
            client.deleteSecret(request);
            log.info("Secret deleted from AWS: {}", name);
        } catch (Exception e) {
            log.error("Failed to delete secret from AWS: {}", name, e);
            throw new RuntimeException("Failed to delete secret from AWS", e);
        }
    }

    public String rotateSecret(String name, String newValue) {
        try (SecretsManagerClient client = getClient()) {
            // AWS rotation typically uses a Lambda function
            // For manual rotation, we update the secret value
            UpdateSecretRequest request = UpdateSecretRequest.builder()
                    .secretId(name)
                    .secretString(newValue)
                    .build();
            client.updateSecret(request);
            log.info("Secret rotated in AWS: {}", name);
            return newValue;
        }
    }
}