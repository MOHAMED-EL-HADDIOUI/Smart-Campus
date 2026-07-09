package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.MetricsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/v1/health")
@RequiredArgsConstructor
@Tag(name = "Health", description = "Application health and metrics")
public class HealthCheckController extends BaseApiController {

    private final MetricsService metricsService;

    @GetMapping
    @Operation(summary = "Basic health check")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Application is healthy")
    })
    public ResponseEntity<Map<String, String>> healthCheck() {
        return ResponseEntity.ok(Map.of(
                "status", "UP",
                "application", "SmartCampus Backend",
                "version", "2.0.0"
        ));
    }

    @GetMapping("/detailed")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Detailed health check with database and cache status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Detailed health information"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<Map<String, Object>> detailedHealth() {
        return ResponseEntity.ok(metricsService.getSystemHealth());
    }

    @GetMapping("/metrics")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Application metrics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Metrics retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<Map<String, Object>> metrics() {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("requestCount", metricsService.getRequestCount());
        metrics.put("averageResponseTimeMs", metricsService.getAverageResponseTime());
        metrics.put("errorRatePercent", metricsService.getErrorRate());
        metrics.put("activeUsers", metricsService.getActiveUsers());
        return ResponseEntity.ok(metrics);
    }
}
