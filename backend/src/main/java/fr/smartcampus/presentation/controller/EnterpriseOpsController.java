package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ent.*;
import fr.smartcampus.domain.entity.ent.*;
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
@RequestMapping("/v1/enterprise")
@RequiredArgsConstructor
@Tag(name = "Enterprise Operations", description = "Feature flags, licensing, configuration, governance")
public class EnterpriseOpsController extends BaseApiController {

    private final FeatureFlagService featureFlagService;
    private final LicenseService licenseService;
    private final TenantConfigService configService;
    private final TenantQuotaService quotaService;
    private final PolicyService policyService;

    // ============ Feature Flags ============

    @PostMapping("/feature-flags")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Create feature flag")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Flag created")
    })
    public ResponseEntity<FeatureFlag> createFlag(@RequestBody Map<String, Object> request) {
        String key = (String) request.get("key");
        String name = (String) request.get("name");
        String description = (String) request.get("description");
        boolean isEnabled = Boolean.TRUE.equals(request.get("isEnabled"));

        return ResponseEntity.ok(featureFlagService.createFlag(key, name, description, "global", isEnabled));
    }

    @GetMapping("/feature-flags")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "List feature flags")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Flags retrieved")
    })
    public ResponseEntity<List<FeatureFlag>> getFlags() {
        return ResponseEntity.ok(featureFlagService.getAllFlags());
    }

    @GetMapping("/feature-flags/evaluate")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Evaluate all flags")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Flags evaluated")
    })
    public ResponseEntity<Map<String, Boolean>> evaluateFlags(
            @RequestParam Long organizationId,
            @RequestParam Long userId) {
        return ResponseEntity.ok(featureFlagService.evaluateAllFlags(organizationId, userId));
    }

    @PutMapping("/feature-flags/{key}/toggle")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Toggle feature flag")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Flag toggled")
    })
    public ResponseEntity<FeatureFlag> toggleFlag(@PathVariable String key) {
        return ResponseEntity.ok(featureFlagService.toggleFlag(key));
    }

    // ============ Licenses ============

    @PostMapping("/licenses")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Create license")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "License created")
    })
    public ResponseEntity<License> createLicense(@RequestBody Map<String, Object> request) {
        Long organizationId = Long.valueOf(request.get("organizationId").toString());
        String licenseType = (String) request.get("licenseType");
        Integer maxSeats = request.get("maxSeats") != null ?
                Integer.valueOf(request.get("maxSeats").toString()) : null;
        int validityDays = request.containsKey("validityDays") ?
                Integer.parseInt(request.get("validityDays").toString()) : 365;

        @SuppressWarnings("unchecked")
        Map<String, Object> features = (Map<String, Object>) request.getOrDefault("features", Map.of());
        @SuppressWarnings("unchecked")
        Map<String, Object> limits = (Map<String, Object>) request.getOrDefault("limits", Map.of());

        return ResponseEntity.ok(licenseService.createLicense(
                organizationId, licenseType, features, limits, maxSeats, validityDays));
    }

    @GetMapping("/licenses/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get license")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "License retrieved")
    })
    public ResponseEntity<License> getLicense(@PathVariable Long organizationId) {
        return ResponseEntity.ok(licenseService.getLicenseByOrganization(organizationId));
    }

    @GetMapping("/licenses/{organizationId}/validate")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Validate license")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Validation result")
    })
    public ResponseEntity<Map<String, Boolean>> validateLicense(@PathVariable Long organizationId) {
        return ResponseEntity.ok(Map.of("valid", licenseService.validateLicense(organizationId)));
    }

    @GetMapping("/licenses/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get license statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats retrieved")
    })
    public ResponseEntity<Map<String, Object>> getLicenseStats() {
        return ResponseEntity.ok(licenseService.getLicenseStats());
    }

    // ============ Configuration ============

    @GetMapping("/config/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get tenant configuration")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Config retrieved")
    })
    public ResponseEntity<List<TenantConfig>> getConfig(@PathVariable Long organizationId) {
        return ResponseEntity.ok(configService.getNonSensitiveConfig(organizationId));
    }

    @PutMapping("/config/{organizationId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Set tenant configuration")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Config updated")
    })
    public ResponseEntity<TenantConfig> setConfig(
            @PathVariable Long organizationId,
            @RequestBody Map<String, Object> request) {
        String key = (String) request.get("key");
        @SuppressWarnings("unchecked")
        Map<String, Object> value = (Map<String, Object>) request.get("value");

        return ResponseEntity.ok(configService.setConfig(organizationId, key, value, getCurrentUserId()));
    }

    @GetMapping("/config/{organizationId}/export")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Export configuration")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Config exported")
    })
    public ResponseEntity<Map<String, Map<String, Object>>> exportConfig(@PathVariable Long organizationId) {
        return ResponseEntity.ok(configService.exportConfig(organizationId));
    }

    // ============ Quotas ============

    @GetMapping("/quotas/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get tenant quotas")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Quotas retrieved")
    })
    public ResponseEntity<List<TenantQuota>> getQuotas(@PathVariable Long organizationId) {
        return ResponseEntity.ok(quotaService.getAllQuotas(organizationId));
    }

    @PutMapping("/quotas/{organizationId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Set tenant quota")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Quota set")
    })
    public ResponseEntity<TenantQuota> setQuota(
            @PathVariable Long organizationId,
            @RequestBody Map<String, Object> request) {
        String quotaType = (String) request.get("quotaType");
        Long limit = Long.valueOf(request.get("limit").toString());
        String enforcement = (String) request.getOrDefault("enforcement", "hard");

        return ResponseEntity.ok(quotaService.setQuota(organizationId, quotaType, limit, enforcement));
    }

    @GetMapping("/quotas/{organizationId}/stats")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get quota statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats retrieved")
    })
    public ResponseEntity<Map<String, Object>> getQuotaStats(@PathVariable Long organizationId) {
        return ResponseEntity.ok(quotaService.getQuotaStats(organizationId));
    }

    // ============ Policies ============

    @GetMapping("/policies")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "List policies")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Policies retrieved")
    })
    public ResponseEntity<List<Policy>> getPolicies(@RequestParam(required = false) String type) {
        if (type != null) {
            return ResponseEntity.ok(policyService.getPoliciesByType(type));
        }
        return ResponseEntity.ok(policyService.getActivePolicies(getCurrentUserId()));
    }

    @PostMapping("/policies")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Create policy")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Policy created")
    })
    public ResponseEntity<Policy> createPolicy(@RequestBody Map<String, Object> request) {
        String policyType = (String) request.get("policyType");
        String name = (String) request.get("name");
        String description = (String) request.get("description");
        @SuppressWarnings("unchecked")
        Map<String, Object> rules = (Map<String, Object>) request.get("rules");
        int priority = request.containsKey("priority") ?
                Integer.parseInt(request.get("priority").toString()) : 0;

        return ResponseEntity.ok(policyService.createPolicy(
                getCurrentUserId(), policyType, name, description, rules, priority));
    }

    @GetMapping("/policies/check-password")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Check password policy")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Check result")
    })
    public ResponseEntity<Map<String, Boolean>> checkPasswordPolicy(
            @RequestParam Long organizationId,
            @RequestParam String password) {
        return ResponseEntity.ok(Map.of("valid", policyService.checkPasswordPolicy(organizationId, password)));
    }

    private Long getCurrentUserId() {
        return 1L; // Simplified - extract from JWT
    }
}
