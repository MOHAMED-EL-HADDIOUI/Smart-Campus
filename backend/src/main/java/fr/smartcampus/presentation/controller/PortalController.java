package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.OrganizationService;
import fr.smartcampus.application.service.OrganizationMemberService;
import fr.smartcampus.application.service.billing.BillingService;
import fr.smartcampus.application.service.InvitationService;
import fr.smartcampus.application.service.MfaService;
import fr.smartcampus.application.service.ApiKeyService;
import fr.smartcampus.domain.entity.Organization;
import fr.smartcampus.domain.entity.OrganizationMember;
import fr.smartcampus.domain.entity.billing.BillingSubscription;
import fr.smartcampus.domain.entity.billing.BillingInvoice;
import fr.smartcampus.domain.entity.ApiKey;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/portal")
@RequiredArgsConstructor
@Tag(name = "Customer Portal", description = "Customer portal operations")
public class PortalController extends BaseApiController {

    private final OrganizationService organizationService;
    private final OrganizationMemberService memberService;
    private final BillingService billingService;
    private final InvitationService invitationService;
    private final MfaService mfaService;
    private final ApiKeyService apiKeyService;

    @GetMapping("/dashboard/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get dashboard data")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dashboard data retrieved")
    })
    public ResponseEntity<Map<String, Object>> getDashboard(@PathVariable Long organizationId) {
        Organization org = organizationService.getById(organizationId);
        BillingSubscription subscription = billingService.getActiveSubscription(organizationId).orElse(null);
        long memberCount = organizationService.getMemberCount(organizationId);

        Map<String, Object> organization = new LinkedHashMap<>();
        organization.put("id", org.getId());
        organization.put("name", org.getName());
        organization.put("slug", org.getSlug());
        organization.put("logoUrl", org.getLogoUrl() != null ? org.getLogoUrl() : "");
        organization.put("subscriptionStatus", org.getSubscriptionStatus());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("organization", organization);
        response.put("subscription", subscription != null ? Map.of(
                "planId", subscription.getPlanId(),
                "status", subscription.getStatus(),
                "billingCycle", subscription.getBillingCycle(),
                "currentPeriodEnd", subscription.getCurrentPeriodEnd()
        ) : null);
        response.put("stats", Map.of(
                "activeUsers", memberCount,
                "storageUsed", 0L,
                "storageLimit", 100L,
                "aiTokensUsed", 0L,
                "aiTokensLimit", 100000L,
                "apiCalls", 0L,
                "apiLimit", 10000L
        ));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/organization/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get organization details")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Organization retrieved")
    })
    public ResponseEntity<Organization> getOrganization(@PathVariable Long organizationId) {
        return ResponseEntity.ok(organizationService.getById(organizationId));
    }

    @PutMapping("/organization/{organizationId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    @Operation(summary = "Update organization")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Organization updated")
    })
    public ResponseEntity<Organization> updateOrganization(
            @PathVariable Long organizationId,
            @RequestBody Organization updates) {
        return ResponseEntity.ok(organizationService.update(organizationId, updates));
    }

    @GetMapping("/members/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List organization members")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Members retrieved")
    })
    public ResponseEntity<List<OrganizationMember>> getMembers(@PathVariable Long organizationId) {
        return ResponseEntity.ok(memberService.getMembers(organizationId));
    }

    @PostMapping("/members/{organizationId}/invite")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    @Operation(summary = "Invite member")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Invitation sent")
    })
    public ResponseEntity<Map<String, String>> inviteMember(
            @PathVariable Long organizationId,
            @RequestBody Map<String, String> request) {
        String email = request.get("email");
        String role = request.getOrDefault("role", "MEMBER");
        
        invitationService.invite(organizationId, email, role, getCurrentUserId());
        return ResponseEntity.ok(Map.of("message", "Invitation sent"));
    }

    @DeleteMapping("/members/{organizationId}/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    @Operation(summary = "Remove member")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Member removed")
    })
    public ResponseEntity<Map<String, String>> removeMember(
            @PathVariable Long organizationId,
            @PathVariable Long userId) {
        memberService.removeMember(organizationId, userId);
        return ResponseEntity.ok(Map.of("message", "Member removed"));
    }

    @PutMapping("/members/{organizationId}/{userId}/role")
    @PreAuthorize("hasRole('OWNER')")
    @Operation(summary = "Update member role")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Role updated")
    })
    public ResponseEntity<OrganizationMember> updateMemberRole(
            @PathVariable Long organizationId,
            @PathVariable Long userId,
            @RequestBody Map<String, String> request) {
        String role = request.get("role");
        return ResponseEntity.ok(memberService.updateRole(organizationId, userId, role));
    }

    @GetMapping("/billing/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get billing information")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Billing info retrieved")
    })
    public ResponseEntity<Map<String, Object>> getBilling(@PathVariable Long organizationId) {
        BillingSubscription subscription = billingService.getActiveSubscription(organizationId).orElse(null);
        List<BillingInvoice> invoices = billingService.getInvoices(organizationId);
        Map<String, Long> usage = billingService.getUsage(organizationId);

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("subscription", subscription != null ? Map.of(
                "planId", subscription.getPlanId(),
                "status", subscription.getStatus(),
                "billingCycle", subscription.getBillingCycle(),
                "currentPeriodEnd", subscription.getCurrentPeriodEnd()
        ) : null);
        response.put("invoices", invoices.stream().limit(10).toList());
        response.put("usage", usage);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/api-keys/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List API keys")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "API keys retrieved")
    })
    public ResponseEntity<List<ApiKey>> getApiKeys(@PathVariable Long organizationId) {
        return ResponseEntity.ok(apiKeyService.getApiKeys(organizationId));
    }

    @PostMapping("/api-keys/{organizationId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    @Operation(summary = "Create API key")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "API key created")
    })
    public ResponseEntity<Map<String, Object>> createApiKey(
            @PathVariable Long organizationId,
            @RequestBody Map<String, Object> request) {
        String name = (String) request.get("name");
        @SuppressWarnings("unchecked")
        List<String> scopes = (List<String>) request.getOrDefault("scopes", List.of("read"));

        ApiKeyService.ApiKeyResult result = apiKeyService.createApiKey(
                organizationId, name, scopes, getCurrentUserId());

        return ResponseEntity.ok(Map.of(
                "apiKey", result.apiKey(),
                "rawKey", result.rawKey()
        ));
    }

    @DeleteMapping("/api-keys/{organizationId}/{keyId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'OWNER')")
    @Operation(summary = "Revoke API key")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "API key revoked")
    })
    public ResponseEntity<Map<String, String>> revokeApiKey(
            @PathVariable Long organizationId,
            @PathVariable Long keyId) {
        apiKeyService.revokeApiKey(keyId, organizationId);
        return ResponseEntity.ok(Map.of("message", "API key revoked"));
    }

    @GetMapping("/mfa/{userId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get MFA status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "MFA status retrieved")
    })
    public ResponseEntity<Map<String, Object>> getMfaStatus(@PathVariable Long userId) {
        boolean enabled = mfaService.isMfaEnabled(userId);
        return ResponseEntity.ok(Map.of("mfaEnabled", enabled));
    }

    private Long getCurrentUserId() {
        // Extract from JWT - simplified
        return 1L;
    }
}
