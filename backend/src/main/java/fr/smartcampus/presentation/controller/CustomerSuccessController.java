package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.cs.*;
import fr.smartcampus.domain.entity.cs.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/customer-success")
@RequiredArgsConstructor
@Tag(name = "Customer Success", description = "Customer success operations")
public class CustomerSuccessController extends BaseApiController {

    private final OnboardingService onboardingService;
    private final HealthScoreService healthScoreService;
    private final TicketService ticketService;
    private final KnowledgeBaseService knowledgeBaseService;

    // ============ Onboarding ============

    @PostMapping("/onboarding/{organizationId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Start onboarding")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Onboarding started")
    })
    public ResponseEntity<CustomerOnboarding> startOnboarding(@PathVariable Long organizationId) {
        return ResponseEntity.ok(onboardingService.createOnboarding(organizationId));
    }

    @GetMapping("/onboarding/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get onboarding status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Onboarding retrieved")
    })
    public ResponseEntity<CustomerOnboarding> getOnboarding(@PathVariable Long organizationId) {
        return ResponseEntity.ok(onboardingService.getOnboarding(organizationId));
    }

    @PutMapping("/onboarding/{organizationId}/step")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Update onboarding step")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Step updated")
    })
    public ResponseEntity<CustomerOnboarding> updateStep(
            @PathVariable Long organizationId,
            @RequestBody Map<String, Object> request) {
        String stepName = (String) request.get("stepName");
        boolean completed = Boolean.TRUE.equals(request.get("completed"));
        return ResponseEntity.ok(onboardingService.updateStep(organizationId, stepName, completed));
    }

    @GetMapping("/onboarding/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get onboarding statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats retrieved")
    })
    public ResponseEntity<Map<String, Object>> getOnboardingStats() {
        return ResponseEntity.ok(onboardingService.getOnboardingStats());
    }

    // ============ Health Scores ============

    @GetMapping("/health/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get customer health score")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Health score retrieved")
    })
    public ResponseEntity<CustomerHealthScore> getHealthScore(@PathVariable Long organizationId) {
        return ResponseEntity.ok(healthScoreService.getHealthScore(organizationId));
    }

    @PostMapping("/health/{organizationId}/calculate")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Calculate health score")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Health score calculated")
    })
    public ResponseEntity<CustomerHealthScore> calculateHealthScore(
            @PathVariable Long organizationId,
            @RequestBody Map<String, Object> signals) {
        return ResponseEntity.ok(healthScoreService.calculateHealthScore(organizationId, signals));
    }

    @GetMapping("/health/at-risk")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get at-risk customers")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "At-risk customers retrieved")
    })
    public ResponseEntity<List<CustomerHealthScore>> getAtRiskCustomers() {
        return ResponseEntity.ok(healthScoreService.getAtRiskCustomers());
    }

    @GetMapping("/health/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get health statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats retrieved")
    })
    public ResponseEntity<Map<String, Object>> getHealthStats() {
        return ResponseEntity.ok(healthScoreService.getHealthStats());
    }

    // ============ Tickets ============

    @PostMapping("/tickets/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Create support ticket")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Ticket created")
    })
    public ResponseEntity<CustomerTicket> createTicket(
            @PathVariable Long organizationId,
            @RequestBody Map<String, Object> request) {
        String subject = (String) request.get("subject");
        String description = (String) request.get("description");
        String category = (String) request.get("category");
        String priority = (String) request.get("priority");

        return ResponseEntity.ok(ticketService.createTicket(
                organizationId, subject, description, category, priority, getCurrentUserId()));
    }

    @GetMapping("/tickets/{organizationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List tickets")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Tickets retrieved")
    })
    public ResponseEntity<Page<CustomerTicket>> getTickets(
            @PathVariable Long organizationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(ticketService.getTicketsByOrganization(organizationId, PageRequest.of(page, size)));
    }

    @GetMapping("/tickets/{organizationId}/stats")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get ticket statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats retrieved")
    })
    public ResponseEntity<Map<String, Object>> getTicketStats(@PathVariable Long organizationId) {
        return ResponseEntity.ok(ticketService.getTicketStats(organizationId));
    }

    @PutMapping("/tickets/{ticketId}/status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'SUPPORT')")
    @Operation(summary = "Update ticket status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status updated")
    })
    public ResponseEntity<CustomerTicket> updateTicketStatus(
            @PathVariable Long ticketId,
            @RequestBody Map<String, String> request) {
        String status = request.get("status");
        return ResponseEntity.ok(ticketService.updateStatus(ticketId, status));
    }

    @PutMapping("/tickets/{ticketId}/assign")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Assign ticket")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Ticket assigned")
    })
    public ResponseEntity<CustomerTicket> assignTicket(
            @PathVariable Long ticketId,
            @RequestBody Map<String, Long> request) {
        Long userId = request.get("userId");
        return ResponseEntity.ok(ticketService.assignTicket(ticketId, userId));
    }

    // ============ Knowledge Base ============

    @GetMapping("/knowledge")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List knowledge articles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Articles retrieved")
    })
    public ResponseEntity<Page<KnowledgeArticle>> getArticles(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(knowledgeBaseService.getPublishedArticles(PageRequest.of(page, size)));
    }

    @GetMapping("/knowledge/search")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Search knowledge base")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Search results")
    })
    public ResponseEntity<List<KnowledgeArticle>> searchArticles(@RequestParam String query) {
        return ResponseEntity.ok(knowledgeBaseService.searchArticles(query));
    }

    @GetMapping("/knowledge/popular")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get popular articles")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Popular articles retrieved")
    })
    public ResponseEntity<List<KnowledgeArticle>> getPopularArticles() {
        return ResponseEntity.ok(knowledgeBaseService.getPopularArticles());
    }

    @GetMapping("/knowledge/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get knowledge base statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats retrieved")
    })
    public ResponseEntity<Map<String, Object>> getKnowledgeBaseStats() {
        return ResponseEntity.ok(knowledgeBaseService.getKnowledgeBaseStats());
    }

    private Long getCurrentUserId() {
        return 1L; // Simplified - extract from JWT
    }
}
