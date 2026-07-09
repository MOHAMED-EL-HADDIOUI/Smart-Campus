package fr.smartcampus.infrastructure.security.sso;

import fr.smartcampus.domain.entity.FederatedIdentity;
import fr.smartcampus.domain.entity.IdentityProvider;
import fr.smartcampus.infrastructure.persistence.repository.FederatedIdentityRepository;
import fr.smartcampus.infrastructure.persistence.repository.IdentityProviderRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@Service
@RequiredArgsConstructor
@Slf4j
public class SSOService {

    private final IdentityProviderRepository identityProviderRepository;
    private final FederatedIdentityRepository federatedIdentityRepository;
    private final OIDCService oidcService;
    private final SAMLService samlService;
    private final LDAPService ldapService;

    public Map<String, String> initiateSSO(Long providerId, String redirectUri) {
        IdentityProvider provider = identityProviderRepository.findById(providerId)
                .orElseThrow(() -> new RuntimeException("Identity provider not found"));

        if (provider.getStatus() != IdentityProvider.ProviderStatus.ACTIVE) {
            throw new RuntimeException("Identity provider is not active");
        }

        return switch (provider.getType()) {
            case OIDC, OAUTH2 -> oidcService.buildAuthorizationUrl(provider, redirectUri);
            case SAML -> samlService.buildAuthnRequest(provider, redirectUri);
            default -> throw new RuntimeException("SSO not supported for provider type: " + provider.getType());
        };
    }

    @Transactional
    public Map<String, Object> handleCallback(Long providerId, String code, String state) {
        IdentityProvider provider = identityProviderRepository.findById(providerId)
                .orElseThrow(() -> new RuntimeException("Identity provider not found"));

        Map<String, Object> userInfo = switch (provider.getType()) {
            case OIDC, OAUTH2 -> oidcService.exchangeCode(provider, code, state);
            case SAML -> samlService.processResponse(provider, code);
            case LDAP -> ldapService.authenticate(provider, code, state);
            default -> throw new RuntimeException("Callback not supported for provider type: " + provider.getType());
        };

        String externalId = (String) userInfo.get("sub");
        if (externalId == null) {
            externalId = (String) userInfo.get("email");
        }

        Optional<FederatedIdentity> existing = federatedIdentityRepository
                .findByProviderIdAndExternalId(providerId, externalId);

        FederatedIdentity identity;
        if (existing.isPresent()) {
            identity = existing.get();
            identity.setAttributes(convertToJson(userInfo));
        } else {
            Long userId = resolveUserId(userInfo);
            identity = FederatedIdentity.builder()
                    .userId(userId)
                    .provider(provider)
                    .externalId(externalId)
                    .attributes(convertToJson(userInfo))
                    .build();
        }

        federatedIdentityRepository.save(identity);

        Map<String, Object> result = new HashMap<>(userInfo);
        result.put("federatedIdentityId", identity.getId());
        result.put("userId", identity.getUserId());
        return result;
    }

    public boolean validateToken(Long providerId, String token) {
        IdentityProvider provider = identityProviderRepository.findById(providerId)
                .orElseThrow(() -> new RuntimeException("Identity provider not found"));

        return switch (provider.getType()) {
            case OIDC, OAUTH2 -> oidcService.validateToken(provider, token);
            default -> throw new RuntimeException("Token validation not supported for provider type: " + provider.getType());
        };
    }

    public Map<String, String> logout(Long providerId, String token) {
        IdentityProvider provider = identityProviderRepository.findById(providerId)
                .orElseThrow(() -> new RuntimeException("Identity provider not found"));

        return switch (provider.getType()) {
            case OIDC, OAUTH2 -> oidcService.buildLogoutUrl(provider, token);
            case SAML -> samlService.buildLogoutRequest(provider, token);
            default -> Map.of("message", "Logout completed locally");
        };
    }

    private Long resolveUserId(Map<String, Object> userInfo) {
        Object userId = userInfo.get("user_id");
        if (userId != null) {
            return Long.valueOf(userId.toString());
        }
        return null;
    }

    private String convertToJson(Map<String, Object> map) {
        try {
            return new com.fasterxml.jackson.databind.ObjectMapper().writeValueAsString(map);
        } catch (Exception e) {
            log.error("Failed to convert map to JSON", e);
            return "{}";
        }
    }
}
