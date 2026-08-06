package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ApiKeyService;
import fr.smartcampus.application.service.SecurityMonitoringService;
import fr.smartcampus.domain.entity.ApiKey;
import fr.smartcampus.domain.entity.SecurityEvent;
import fr.smartcampus.shared.dto.PaginatedResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/security")
@RequiredArgsConstructor
@Tag(name = "Security", description = "Security monitoring and API key management")
public class SecurityController extends BaseApiController {

    private final ApiKeyService apiKeyService;
    private final SecurityMonitoringService securityMonitoringService;

    private Long getCurrentUserId() {
        return 1L; // Simplified - extract from JWT
    }

    @PostMapping("/api-keys")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Generate a new API key")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "API key generated successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<Map<String, Object>> generateApiKey(
            @RequestBody Map<String, Object> request,
            Authentication authentication) {
        String username = authentication.getName();
        String name = (String) request.get("name");
        @SuppressWarnings("unchecked")
        List<String> scopes = (List<String>) request.getOrDefault("scopes", List.of("read"));
        Long organizationId = request.get("organizationId") != null ?
                Long.valueOf(request.get("organizationId").toString()) : null;

        ApiKeyService.ApiKeyResult result = apiKeyService.createApiKey(organizationId, name, scopes, getCurrentUserId());
        securityMonitoringService.logSecurityEvent(
                "API_KEY_GENERATED",
                "API key generated: " + name,
                null,
                username
        );
        return ResponseEntity.ok(Map.of(
                "apiKey", result.apiKey(),
                "rawKey", result.rawKey()
        ));
    }

    @GetMapping("/api-keys")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "List all API keys")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "API keys retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<List<ApiKey>> getApiKeys(@RequestParam(required = false) Long organizationId) {
        List<ApiKey> apiKeys = apiKeyService.getApiKeys(organizationId);
        return ResponseEntity.ok(apiKeys);
    }

    @DeleteMapping("/api-keys/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Revoke an API key")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "API key revoked successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied"),
            @ApiResponse(responseCode = "404", description = "API key not found")
    })
    public ResponseEntity<Map<String, String>> revokeApiKey(
            @PathVariable Long id,
            @RequestParam(required = false) Long organizationId,
            Authentication authentication) {
        apiKeyService.revokeApiKey(id, organizationId);
        securityMonitoringService.logSecurityEvent(
                "API_KEY_REVOKED",
                "API key revoked with id: " + id,
                null,
                authentication.getName()
        );
        return ResponseEntity.ok(Map.of("message", "API key revoked successfully"));
    }

    @GetMapping("/events")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get security events")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Security events retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<PaginatedResponse<SecurityEvent>> getSecurityEvents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "timestamp") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<SecurityEvent> result = securityMonitoringService.getSecurityEvents(pageable);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/events/type/{eventType}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get security events by type")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Security events retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<PaginatedResponse<SecurityEvent>> getSecurityEventsByType(
            @PathVariable String eventType,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "timestamp") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<SecurityEvent> result = securityMonitoringService.getSecurityEventsByType(eventType, pageable);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/suspicious/{username}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Check suspicious activity for a user")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Suspicious activity check completed"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<Map<String, Object>> checkSuspiciousActivity(@PathVariable String username) {
        Map<String, Object> result = securityMonitoringService.checkSuspiciousActivity(username);
        return ResponseEntity.ok(result);
    }
}
