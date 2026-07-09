package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ABACService;
import fr.smartcampus.domain.entity.AccessPolicy;
import fr.smartcampus.domain.entity.IdentityProvider;
import fr.smartcampus.infrastructure.persistence.repository.AccessPolicyRepository;
import fr.smartcampus.infrastructure.persistence.repository.IdentityProviderRepository;
import fr.smartcampus.infrastructure.security.encryption.EncryptionService;
import fr.smartcampus.infrastructure.security.sso.SSOService;
import fr.smartcampus.infrastructure.security.secrets.SecretsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/security-platform")
@RequiredArgsConstructor
@Tag(name = "Security Platform", description = "Enterprise security, IAM, and SSO management")
public class SecurityPlatformController extends BaseApiController {

    private final IdentityProviderRepository identityProviderRepository;
    private final AccessPolicyRepository accessPolicyRepository;
    private final SSOService ssoService;
    private final ABACService abacService;
    private final SecretsService secretsService;
    private final EncryptionService encryptionService;

    // Identity Provider CRUD

    @GetMapping("/providers")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "List all identity providers")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Providers retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<List<IdentityProvider>> getProviders() {
        return ResponseEntity.ok(identityProviderRepository.findAll());
    }

    @GetMapping("/providers/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get identity provider by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Provider retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Provider not found")
    })
    public ResponseEntity<IdentityProvider> getProvider(@PathVariable Long id) {
        return identityProviderRepository.findById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @PostMapping("/providers")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Create a new identity provider")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Provider created successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<IdentityProvider> createProvider(@RequestBody IdentityProvider provider) {
        IdentityProvider saved = identityProviderRepository.save(provider);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/providers/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Update an identity provider")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Provider updated successfully"),
            @ApiResponse(responseCode = "404", description = "Provider not found")
    })
    public ResponseEntity<IdentityProvider> updateProvider(
            @PathVariable Long id,
            @RequestBody IdentityProvider provider) {
        if (!identityProviderRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        provider.setId(id);
        return ResponseEntity.ok(identityProviderRepository.save(provider));
    }

    @DeleteMapping("/providers/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Delete an identity provider")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Provider deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Provider not found")
    })
    public ResponseEntity<Void> deleteProvider(@PathVariable Long id) {
        if (!identityProviderRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        identityProviderRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    // SSO Endpoints

    @PostMapping("/sso/initiate")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Initiate SSO authentication")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "SSO initiated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid provider")
    })
    public ResponseEntity<Map<String, String>> initiateSSO(
            @RequestParam Long providerId,
            @RequestParam String redirectUri) {
        Map<String, String> result = ssoService.initiateSSO(providerId, redirectUri);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/sso/callback")
    @Operation(summary = "Handle SSO callback")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Callback processed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid callback")
    })
    public ResponseEntity<Map<String, Object>> handleCallback(
            @RequestParam Long providerId,
            @RequestParam String code,
            @RequestParam(required = false) String state) {
        Map<String, Object> result = ssoService.handleCallback(providerId, code, state);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/sso/validate")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Validate SSO token")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Token validated"),
            @ApiResponse(responseCode = "401", description = "Invalid token")
    })
    public ResponseEntity<Map<String, Boolean>> validateToken(
            @RequestParam Long providerId,
            @RequestParam String token) {
        boolean valid = ssoService.validateToken(providerId, token);
        return ResponseEntity.ok(Map.of("valid", valid));
    }

    @PostMapping("/sso/logout")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Logout from SSO")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logout URL generated")
    })
    public ResponseEntity<Map<String, String>> logout(
            @RequestParam Long providerId,
            @RequestParam String token) {
        Map<String, String> result = ssoService.logout(providerId, token);
        return ResponseEntity.ok(result);
    }

    // ABAC Policy Endpoints

    @GetMapping("/policies")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "List all access policies")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policies retrieved successfully")
    })
    public ResponseEntity<List<AccessPolicy>> getPolicies() {
        return ResponseEntity.ok(accessPolicyRepository.findAllActivePolicies());
    }

    @PostMapping("/policies")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Create a new access policy")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Policy created successfully")
    })
    public ResponseEntity<AccessPolicy> createPolicy(@RequestBody AccessPolicy policy) {
        AccessPolicy saved = accessPolicyRepository.save(policy);
        return ResponseEntity.ok(saved);
    }

    @PutMapping("/policies/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Update an access policy")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policy updated successfully"),
            @ApiResponse(responseCode = "404", description = "Policy not found")
    })
    public ResponseEntity<AccessPolicy> updatePolicy(
            @PathVariable Long id,
            @RequestBody AccessPolicy policy) {
        if (!accessPolicyRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        policy.setId(id);
        return ResponseEntity.ok(accessPolicyRepository.save(policy));
    }

    @DeleteMapping("/policies/{id}")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Delete an access policy")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policy deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Policy not found")
    })
    public ResponseEntity<Void> deletePolicy(@PathVariable Long id) {
        if (!accessPolicyRepository.existsById(id)) {
            return ResponseEntity.notFound().build();
        }
        accessPolicyRepository.deleteById(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/policies/evaluate")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Evaluate access against policies")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Access decision made")
    })
    public ResponseEntity<Map<String, Boolean>> evaluateAccess(
            @RequestBody Map<String, Object> accessRequest) {
        @SuppressWarnings("unchecked")
        Map<String, Object> subject = (Map<String, Object>) accessRequest.get("subject");
        @SuppressWarnings("unchecked")
        Map<String, Object> resource = (Map<String, Object>) accessRequest.get("resource");
        @SuppressWarnings("unchecked")
        Map<String, Object> action = (Map<String, Object>) accessRequest.get("action");
        @SuppressWarnings("unchecked")
        Map<String, Object> environment = (Map<String, Object>) accessRequest.get("environment");

        boolean allowed = abacService.checkAccess(subject, resource, action, environment);
        return ResponseEntity.ok(Map.of("allowed", allowed));
    }

    // Secrets Management

    @PostMapping("/secrets/rotate")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Rotate a secret")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Secret rotated successfully")
    })
    public ResponseEntity<Map<String, String>> rotateSecret(
            @RequestParam String secretName,
            @RequestBody Map<String, String> body) {
        String newValue = body.get("value");
        secretsService.rotateSecret(secretName, newValue);
        return ResponseEntity.ok(Map.of("message", "Secret rotated successfully"));
    }

    @GetMapping("/secrets")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "List secrets metadata")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Secrets listed successfully")
    })
    public ResponseEntity<Map<String, SecretsService.SecretMetadata>> listSecrets() {
        return ResponseEntity.ok(secretsService.listSecrets());
    }

    // Encryption

    @PostMapping("/encryption/rotate-keys")
    @PreAuthorize("hasRole('SUPER_ADMIN')")
    @Operation(summary = "Rotate encryption keys")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Keys rotated successfully")
    })
    public ResponseEntity<Map<String, String>> rotateEncryptionKeys() {
        encryptionService.rotateKeys();
        return ResponseEntity.ok(Map.of("message", "Encryption keys rotated successfully"));
    }

    @PostMapping("/encryption/encrypt")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Encrypt data")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Data encrypted successfully")
    })
    public ResponseEntity<Map<String, String>> encrypt(@RequestBody Map<String, String> body) {
        String plaintext = body.get("plaintext");
        String encrypted = encryptionService.encryptAtRest(plaintext);
        return ResponseEntity.ok(Map.of("encrypted", encrypted));
    }

    @PostMapping("/encryption/decrypt")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Decrypt data")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Data decrypted successfully")
    })
    public ResponseEntity<Map<String, String>> decrypt(@RequestBody Map<String, String> body) {
        String encrypted = body.get("encrypted");
        String decrypted = encryptionService.decryptAtRest(encrypted);
        return ResponseEntity.ok(Map.of("decrypted", decrypted));
    }
}
