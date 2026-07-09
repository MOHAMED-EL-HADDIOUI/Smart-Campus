package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ErrorBudgetService;
import fr.smartcampus.application.service.IncidentService;
import fr.smartcampus.application.service.ObservabilityService;
import fr.smartcampus.domain.entity.Incident;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/operations")
@RequiredArgsConstructor
@Tag(name = "Operations Dashboard", description = "Enterprise observability and operational dashboard")
public class OperationalDashboardController extends BaseApiController {

    private final ObservabilityService observabilityService;
    private final IncidentService incidentService;
    private final ErrorBudgetService errorBudgetService;

    @GetMapping("/health")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get system health overview")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Health data retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<Map<String, Object>> getHealth() {
        Map<String, Object> health = new java.util.HashMap<>();
        health.put("status", "UP");
        health.put("metrics", observabilityService.collectMetrics());
        health.put("timestamp", java.time.LocalDateTime.now());
        return ResponseEntity.ok(health);
    }

    @GetMapping("/metrics")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get collected observability metrics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Metrics retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<Map<String, Object>> getMetrics() {
        return ResponseEntity.ok(observabilityService.collectMetrics());
    }

    @GetMapping("/incidents")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get active incidents")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Incidents retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<Map<String, Object>> getIncidents() {
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("activeIncidents", incidentService.getActiveIncidents());
        result.put("stats", incidentService.getIncidentStats());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/slo-status")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get SLO status and error budget overview")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "SLO status retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<Map<String, Object>> getSloStatus() {
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("budgetOverview", errorBudgetService.getBudgetOverview());
        result.put("alerts", errorBudgetService.alertOnBudgetExhaustion(20.0));
        result.put("insights", observabilityService.aggregateInsights());
        return ResponseEntity.ok(result);
    }

    @GetMapping("/traces")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get distributed traces data")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Traces retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<Map<String, Object>> getTraces() {
        return ResponseEntity.ok(observabilityService.collectTraces());
    }

    @GetMapping("/logs")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get log aggregation data")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logs retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<Map<String, Object>> getLogs() {
        return ResponseEntity.ok(observabilityService.collectLogs());
    }

    @GetMapping("/insights")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get aggregated observability insights")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Insights retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<Map<String, Object>> getInsights() {
        return ResponseEntity.ok(observabilityService.aggregateInsights());
    }
}
