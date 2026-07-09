package fr.smartcampus.infrastructure.security.sso;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import fr.smartcampus.domain.entity.IdentityProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

@Service
@Slf4j
public class OIDCService {

    private final RestTemplate restTemplate = new RestTemplate();
    private final ObjectMapper objectMapper = new ObjectMapper();

    public Map<String, String> buildAuthorizationUrl(IdentityProvider provider, String redirectUri) {
        try {
            JsonNode config = objectMapper.readTree(provider.getConfig());

            String state = generateRandomState();
            String nonce = generateRandomState();
            String codeVerifier = generateCodeVerifier();
            String codeChallenge = generateCodeChallenge(codeVerifier);

            StringBuilder urlBuilder = new StringBuilder(config.get("authorizationEndpoint").asText());
            urlBuilder.append("?response_type=code");
            urlBuilder.append("&client_id=").append(config.get("clientId").asText());
            urlBuilder.append("&redirect_uri=").append(encodeUri(redirectUri));
            urlBuilder.append("&scope=").append(config.has("scope") ? config.get("scope").asText() : "openid profile email");
            urlBuilder.append("&state=").append(state);
            urlBuilder.append("&nonce=").append(nonce);
            urlBuilder.append("&code_challenge=").append(codeChallenge);
            urlBuilder.append("&code_challenge_method=S256");

            Map<String, String> result = new HashMap<>();
            result.put("authorizationUrl", urlBuilder.toString());
            result.put("state", state);
            result.put("nonce", nonce);
            result.put("codeVerifier", codeVerifier);
            return result;
        } catch (Exception e) {
            log.error("Failed to build OIDC authorization URL", e);
            throw new RuntimeException("Failed to build authorization URL", e);
        }
    }

    public Map<String, Object> exchangeCode(IdentityProvider provider, String code, String state) {
        try {
            JsonNode config = objectMapper.readTree(provider.getConfig());

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

            String credentials = config.get("clientId").asText() + ":" + config.get("clientSecret").asText();
            String encodedCredentials = Base64.getEncoder().encodeToString(credentials.getBytes(StandardCharsets.UTF_8));
            headers.setBasicAuth(encodedCredentials);

            String body = "grant_type=authorization_code"
                    + "&code=" + code
                    + "&redirect_uri=" + config.get("redirectUri").asText();

            HttpEntity<String> request = new HttpEntity<>(body, headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    config.get("tokenEndpoint").asText(),
                    HttpMethod.POST,
                    request,
                    String.class
            );

            JsonNode tokenResponse = objectMapper.readTree(response.getBody());
            String accessToken = tokenResponse.get("access_token").asText();

            return fetchUserInfo(config.get("userInfoEndpoint").asText(), accessToken);
        } catch (Exception e) {
            log.error("Failed to exchange OIDC code", e);
            throw new RuntimeException("Failed to exchange code", e);
        }
    }

    public boolean validateToken(IdentityProvider provider, String token) {
        try {
            JsonNode config = objectMapper.readTree(provider.getConfig());

            HttpHeaders headers = new HttpHeaders();
            headers.setBearerAuth(token);

            HttpEntity<Void> request = new HttpEntity<>(headers);
            ResponseEntity<String> response = restTemplate.exchange(
                    config.get("introspectionEndpoint").asText(),
                    HttpMethod.POST,
                    request,
                    String.class
            );

            JsonNode introspection = objectMapper.readTree(response.getBody());
            return introspection.get("active").asBoolean();
        } catch (Exception e) {
            log.error("Failed to validate OIDC token", e);
            return false;
        }
    }

    public Map<String, String> buildLogoutUrl(IdentityProvider provider, String token) {
        try {
            JsonNode config = objectMapper.readTree(provider.getConfig());

            Map<String, String> result = new HashMap<>();
            if (config.has("endSessionEndpoint")) {
                String logoutUrl = config.get("endSessionEndpoint").asText()
                        + "?id_token_hint=" + token
                        + "&post_logout_redirect_uri=" + config.get("postLogoutRedirectUri").asText();
                result.put("logoutUrl", logoutUrl);
            } else {
                result.put("message", "Logout completed locally");
            }
            return result;
        } catch (Exception e) {
            log.error("Failed to build OIDC logout URL", e);
            return Map.of("message", "Logout completed locally");
        }
    }

    private Map<String, Object> fetchUserInfo(String userInfoEndpoint, String accessToken) throws Exception {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);

        HttpEntity<Void> request = new HttpEntity<>(headers);
        ResponseEntity<String> response = restTemplate.exchange(
                userInfoEndpoint,
                HttpMethod.GET,
                request,
                String.class
        );

        Map<String, Object> userInfo = objectMapper.readValue(response.getBody(), Map.class);
        return userInfo;
    }

    private String generateRandomState() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String generateCodeVerifier() {
        byte[] bytes = new byte[32];
        new SecureRandom().nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String generateCodeChallenge(String verifier) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(verifier.getBytes(StandardCharsets.US_ASCII));
            return Base64.getUrlEncoder().withoutPadding().encodeToString(hash);
        } catch (Exception e) {
            throw new RuntimeException("Failed to generate code challenge", e);
        }
    }

    private String encodeUri(String uri) {
        return Base64.getUrlEncoder().encodeToString(uri.getBytes(StandardCharsets.UTF_8));
    }
}
