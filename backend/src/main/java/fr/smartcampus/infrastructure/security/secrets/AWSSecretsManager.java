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

    public String getSecret(String secretName) {
        try (SecretsManagerClient client = getClient()) {
            GetSecretValueRequest request = GetSecretValueRequest.builder()
                    .secretId(secretName)
                    .build();

            GetSecretValueResponse response = client.getSecretValue(request);
            return response.secretString();
        } catch (Exception e) {
            log.error("Failed to retrieve secret from AWS: {}", secretName, e);
            throw new RuntimeException("Failed to retrieve secret from AWS", e);
        }
    }

    public void setSecret(String secretName, String secretValue) {
        try (SecretsManagerClient client = getClient()) {
            try {
                // Try to update existing secret
                UpdateSecretRequest updateRequest = UpdateSecretRequest.builder()
                        .secretId(secretName)
                        .secretString(secretValue)
                        .build();
                client.updateSecret(updateRequest);
                log.info("Secret updated in AWS: {}", secretName);
            } catch (ResourceNotFoundException e) {
                // Create new secret if it doesn't exist
                CreateSecretRequest createRequest = CreateSecretRequest.builder()
                        .name(secretName)
                        .secretString(secretValue)
                        .build();
                client.createSecret(createRequest);
                log.info("Secret created in AWS: {}", secretName);
            }
        }
    }

    public void deleteSecret(String secretName) {
        try (SecretsManagerClient client = getClient()) {
            DeleteSecretRequest request = DeleteSecretRequest.builder()
                    .secretId(secretName)
                    .forceDeleteWithoutRecovery(true)
                    .build();
            client.deleteSecret(request);
            log.info("Secret deleted from AWS: {}", secretName);
        } catch (Exception e) {
            log.error("Failed to delete secret from AWS: {}", secretName, e);
            throw new RuntimeException("Failed to delete secret from AWS", e);
        }
    }

    public String rotateSecret(String secretName, String newValue) {
        try (SecretsManagerClient client = getClient()) {
            // AWS rotation typically uses a Lambda function
            // For manual rotation, we update the secret value
            UpdateSecretRequest request = UpdateSecretRequest.builder()
                    .secretId(secretName)
                    .secretString(newValue)
                    .build();
            client.updateSecret(request);
            log.info("Secret rotated in AWS: {}", secretName);
            return newValue;
        }
    }
}
