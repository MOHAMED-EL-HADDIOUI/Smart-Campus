package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.OrganizationService;
import fr.smartcampus.application.service.OrganizationMemberService;
import fr.smartcampus.domain.entity.Organization;
import fr.smartcampus.domain.entity.OrganizationMember;
import fr.smartcampus.presentation.dto.organization.CreateOrganizationRequest;
import fr.smartcampus.presentation.dto.organization.OrganizationResponse;
import fr.smartcampus.presentation.dto.organization.UpdateOrganizationRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/organizations")
@RequiredArgsConstructor
@Tag(name = "Organizations", description = "Organization management")
public class OrganizationController extends BaseApiController {

    private final OrganizationService organizationService;
    private final OrganizationMemberService memberService;

    @PostMapping
    @Operation(summary = "Create a new organization")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Organization created"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<OrganizationResponse> create(
            @Valid @RequestBody CreateOrganizationRequest request,
            Authentication authentication) {
        
        Long userId = getCurrentUserId(authentication);
        
        Organization organization = Organization.builder()
                .name(request.getName())
                .slug(request.getSlug() != null ? request.getSlug() : 
                      organizationService.generateSlug(request.getName()))
                .domain(request.getDomain())
                .build();

        Organization created = organizationService.create(organization, userId);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Get organization by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Organization found"),
            @ApiResponse(responseCode = "404", description = "Organization not found")
    })
    public ResponseEntity<OrganizationResponse> getById(@PathVariable Long id) {
        Organization organization = organizationService.getById(id);
        return ResponseEntity.ok(toResponse(organization));
    }

    @GetMapping("/by-slug/{slug}")
    @Operation(summary = "Get organization by slug")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Organization found"),
            @ApiResponse(responseCode = "404", description = "Organization not found")
    })
    public ResponseEntity<OrganizationResponse> getBySlug(@PathVariable String slug) {
        Organization organization = organizationService.getBySlug(slug);
        return ResponseEntity.ok(toResponse(organization));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List all organizations")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Organizations retrieved")
    })
    public ResponseEntity<List<OrganizationResponse>> getAll() {
        List<Organization> organizations = organizationService.getAll(
                org.springframework.data.domain.PageRequest.of(0, 100)
        ).getContent();
        return ResponseEntity.ok(organizations.stream().map(this::toResponse).toList());
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update organization")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Organization updated"),
            @ApiResponse(responseCode = "404", description = "Organization not found")
    })
    public ResponseEntity<OrganizationResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateOrganizationRequest request) {
        
        Organization updated = Organization.builder()
                .name(request.getName())
                .domain(request.getDomain())
                .logoUrl(request.getLogoUrl())
                .primaryColor(request.getPrimaryColor())
                .build();

        Organization result = organizationService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Deactivate organization")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Organization deactivated"),
            @ApiResponse(responseCode = "404", description = "Organization not found")
    })
    public ResponseEntity<Void> deactivate(@PathVariable Long id) {
        organizationService.deactivate(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/{id}/members")
    @Operation(summary = "List organization members")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Members retrieved")
    })
    public ResponseEntity<List<OrganizationMember>> getMembers(@PathVariable Long id) {
        List<OrganizationMember> members = memberService.getMembers(id);
        return ResponseEntity.ok(members);
    }

    @GetMapping("/{id}/members/count")
    @Operation(summary = "Get member count")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Count retrieved")
    })
    public ResponseEntity<Map<String, Long>> getMemberCount(@PathVariable Long id) {
        long count = organizationService.getMemberCount(id);
        return ResponseEntity.ok(Map.of("count", count));
    }

    private OrganizationResponse toResponse(Organization org) {
        return OrganizationResponse.builder()
                .id(org.getId())
                .name(org.getName())
                .slug(org.getSlug())
                .domain(org.getDomain())
                .logoUrl(org.getLogoUrl())
                .primaryColor(org.getPrimaryColor())
                .isActive(org.isActive())
                .subscriptionStatus(org.getSubscriptionStatus())
                .trialEndsAt(org.getTrialEndsAt() != null ? 
                    java.time.LocalDateTime.ofInstant(org.getTrialEndsAt(), java.time.ZoneId.systemDefault()) : null)
                .createdAt(org.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(org.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(org.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(org.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }

    private Long getCurrentUserId(Authentication authentication) {
        if (authentication == null || !authentication.isAuthenticated()) {
            throw new org.springframework.security.access.AccessDeniedException("Authentication required");
        }
        Object principal = authentication.getPrincipal();
        if (principal instanceof fr.smartcampus.infrastructure.security.UserPrincipal userPrincipal) {
            return userPrincipal.getId();
        }
        throw new org.springframework.security.access.AccessDeniedException("Unable to extract user ID from authentication");
    }
}
