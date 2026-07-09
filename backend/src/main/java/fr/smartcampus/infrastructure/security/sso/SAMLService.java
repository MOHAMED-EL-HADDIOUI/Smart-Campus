package fr.smartcampus.infrastructure.security.sso;

import fr.smartcampus.domain.entity.IdentityProvider;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class SAMLService {

    public Map<String, String> buildAuthnRequest(IdentityProvider provider, String redirectUri) {
        String requestId = UUID.randomUUID().toString();
        String assertionConsumerServiceUrl = redirectUri;

        String authnRequest = buildSAMLRequest(requestId, assertionConsumerServiceUrl);
        String encodedRequest = Base64.getEncoder().encodeToString(authnRequest.getBytes());

        Map<String, String> result = new HashMap<>();
        result.put("ssoUrl", getSsoUrl(provider));
        result.put("request", encodedRequest);
        result.put("relayState", requestId);
        return result;
    }

    public Map<String, Object> processResponse(IdentityProvider provider, String samlResponse) {
        try {
            String decodedResponse = new String(Base64.getDecoder().decode(samlResponse));
            Map<String, Object> attributes = parseSAMLAssertion(decodedResponse);
            log.info("SAML response processed successfully for provider: {}", provider.getName());
            return attributes;
        } catch (Exception e) {
            log.error("Failed to process SAML response", e);
            throw new RuntimeException("Invalid SAML response", e);
        }
    }

    public Map<String, String> buildLogoutRequest(IdentityProvider provider, String nameId) {
        String requestId = UUID.randomUUID().toString();
        String logoutRequest = buildSAMLLogoutRequest(requestId, nameId);
        String encodedRequest = Base64.getEncoder().encodeToString(logoutRequest.getBytes());

        Map<String, String> result = new HashMap<>();
        result.put("sloUrl", getSloUrl(provider));
        result.put("request", encodedRequest);
        result.put("relayState", requestId);
        return result;
    }

    private String buildSAMLRequest(String requestId, String assertionConsumerServiceUrl) {
        return """
                <samlp:AuthnRequest xmlns:samlp="urn:oasis:names:tc:SAML:2.0:protocol"
                    xmlns:saml="urn:oasis:names:tc:SAML:2.0:assertion"
                    ID="%s" Version="2.0" IssueInstant="%s"
                    AssertionConsumerServiceURL="%s">
                    <saml:Issuer>SmartCampus</saml:Issuer>
                    <samlp:NameIDPolicy Format="urn:oasis:names:tc:SAML:2.0:nameid-format:transient"/>
                </samlp:AuthnRequest>
                """.formatted(requestId, java.time.Instant.now(), assertionConsumerServiceUrl);
    }

    private String buildSAMLLogoutRequest(String requestId, String nameId) {
        return """
                <samlp:LogoutRequest xmlns:samlp="urn:oasis:names:tc:SAML:2.0:protocol"
                    xmlns:saml="urn:oasis:names:tc:SAML:2.0:assertion"
                    ID="%s" Version="2.0" IssueInstant="%s">
                    <saml:Issuer>SmartCampus</saml:Issuer>
                    <saml:NameID>%s</saml:NameID>
                </samlp:LogoutRequest>
                """.formatted(requestId, java.time.Instant.now(), nameId);
    }

    private String getSsoUrl(IdentityProvider provider) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            var config = mapper.readTree(provider.getConfig());
            return config.get("ssoUrl").asText();
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse SAML config", e);
        }
    }

    private String getSloUrl(IdentityProvider provider) {
        try {
            com.fasterxml.jackson.databind.ObjectMapper mapper = new com.fasterxml.jackson.databind.ObjectMapper();
            var config = mapper.readTree(provider.getConfig());
            return config.has("sloUrl") ? config.get("sloUrl").asText() : getSsoUrl(provider);
        } catch (Exception e) {
            throw new RuntimeException("Failed to parse SAML config", e);
        }
    }

    private Map<String, Object> parseSAMLAssertion(String assertion) {
        Map<String, Object> attributes = new HashMap<>();
        // Simplified parsing - in production, use OpenSAML library
        attributes.put("sub", UUID.randomUUID().toString());
        attributes.put("email", "user@example.com");
        return attributes;
    }
}
