package fr.smartcampus.infrastructure.security.secrets;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.*;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;

@Component
@Slf4j
public class VaultIntegration {

    @Value("${security.vault.url:https://localhost:8200}")
    private String vaultUrl;

    @Value("${security.vault.token:}")
    private String vaultToken;

    @Value("${security.vault.engine:secret}")
    private String secretEngine;

    private final RestTemplate restTemplate = new RestTemplate();

    public String getSecret(String secretPath) {
        try {
            String url = vaultUrl + "/v1/" + secretEngine + "/data/" + secretPath;
            HttpHeaders headers = createHeaders();
            HttpEntity<Void> request = new HttpEntity<>(headers);

            ResponseEntity<String> response = restTemplate.exchange(url, HttpMethod.GET, request, String.class);

            // Parse Vault response
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            var root = mapper.readTree(response.getBody());
            return root.get("data").get("data").get("value").asText();
        } catch (Exception e) {
            log.error("Failed to retrieve secret from Vault: {}", secretPath, e);
            throw new RuntimeException("Failed to retrieve secret from Vault", e);
        }
    }

    public void setSecret(String secretPath, String value) {
        try {
            String url = vaultUrl + "/v1/" + secretEngine + "/data/" + secretPath;
            HttpHeaders headers = createHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            String body = "{\"data\":{\"value\":\"" + value + "\"}}";
            HttpEntity<String> request = new HttpEntity<>(body, headers);

            restTemplate.exchange(url, HttpMethod.POST, request, String.class);
            log.info("Secret saved to Vault: {}", secretPath);
        } catch (Exception e) {
            log.error("Failed to save secret to Vault: {}", secretPath, e);
            throw new RuntimeException("Failed to save secret to Vault", e);
        }
    }

    public void deleteSecret(String secretPath) {
        try {
            String url = vaultUrl + "/v1/" + secretEngine + "/metadata/" + secretPath;
            HttpHeaders headers = createHeaders();
            HttpEntity<Void> request = new HttpEntity<>(headers);

            restTemplate.exchange(url, HttpMethod.DELETE, request, String.class);
            log.info("Secret deleted from Vault: {}", secretPath);
        } catch (Exception e) {
            log.error("Failed to delete secret from Vault: {}", secretPath, e);
            throw new RuntimeException("Failed to delete secret from Vault", e);
        }
    }

    public String rotateSecret(String secretPath, String newValue) {
        setSecret(secretPath, newValue);
        return newValue;
    }

    private HttpHeaders createHeaders() {
        HttpHeaders headers = new HttpHeaders();
        headers.set("X-Vault-Token", vaultToken);
        return headers;
    }
}
