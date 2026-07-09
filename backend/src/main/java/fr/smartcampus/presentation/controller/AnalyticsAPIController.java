package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.DataCatalogService;
import fr.smartcampus.infrastructure.datawarehouse.DataWarehouseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/analytics/api")
@RequiredArgsConstructor
@Tag(name = "Analytics API", description = "Data platform analytics endpoints")
public class AnalyticsAPIController extends BaseApiController {

    private final DataWarehouseService dataWarehouseService;
    private final DataCatalogService dataCatalogService;

    @GetMapping("/metrics")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get custom metrics across the platform")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Metrics retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getMetrics(
            @RequestParam(required = false) String category,
            @RequestParam(required = false) String period) {
        Map<String, Object> metrics = new HashMap<>();
        metrics.put("catalog", dataCatalogService.getCatalogStats());
        metrics.put("warehouse", dataWarehouseService.getDataWarehouseStats());
        metrics.put("quality", dataWarehouseService.getDataQualityChecks());
        if (category != null) {
            metrics.put("category", category);
        }
        if (period != null) {
            metrics.put("period", period);
        }
        return ResponseEntity.ok(metrics);
    }

    @GetMapping("/reports")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Generate custom reports from the data platform")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Report generated successfully")
    })
    public ResponseEntity<Map<String, Object>> getReports(
            @RequestParam String reportType,
            @RequestParam(required = false) Map<String, String> filters) {
        Map<String, Object> report = new HashMap<>();
        report.put("reportType", reportType);
        report.put("generatedAt", java.time.LocalDateTime.now());
        report.put("filters", filters != null ? filters : Map.of());

        switch (reportType) {
            case "data_assets" -> report.put("data", dataCatalogService.getCatalogStats());
            case "warehouse_status" -> report.put("data", dataWarehouseService.getDataWarehouseStats());
            case "quality_checks" -> report.put("data", dataWarehouseService.getDataQualityChecks());
            case "transformations" -> report.put("data", dataWarehouseService.getTransformations());
            default -> report.put("message", "Unknown report type: " + reportType);
        }
        return ResponseEntity.ok(report);
    }

    @PostMapping("/queries")
    @PreAuthorize("hasAnyRole('ADMIN', 'DATA_ENGINEER')")
    @Operation(summary = "Execute ad-hoc analytical queries")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Query executed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid query")
    })
    public ResponseEntity<Map<String, Object>> executeQuery(@RequestBody Map<String, Object> queryRequest) {
        String queryType = (String) queryRequest.getOrDefault("type", "METRICS");
        Map<String, Object> result = new HashMap<>();
        result.put("queryType", queryType);
        result.put("executedAt", java.time.LocalDateTime.now());

        switch (queryType) {
            case "METRICS" -> result.put("data", dataCatalogService.getCatalogStats());
            case "WAREHOUSE" -> result.put("data", dataWarehouseService.getDataWarehouseStats());
            case "QUALITY" -> result.put("data", dataWarehouseService.getDataQualityChecks());
            case "TRANSFORMATIONS" -> result.put("data", dataWarehouseService.getTransformations());
            default -> result.put("error", "Unsupported query type: " + queryType);
        }
        return ResponseEntity.ok(result);
    }

    @GetMapping("/dashboards")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get dashboard data aggregating platform metrics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dashboard data retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getDashboardData(
            @RequestParam(required = false, defaultValue = "overview") String dashboard) {
        Map<String, Object> dashboardData = new HashMap<>();
        dashboardData.put("dashboard", dashboard);
        dashboardData.put("generatedAt", java.time.LocalDateTime.now());

        Map<String, Object> sections = new HashMap<>();
        sections.put("catalogOverview", dataCatalogService.getCatalogStats());
        sections.put("warehouseHealth", dataWarehouseService.getDataWarehouseStats());
        sections.put("dataQuality", dataWarehouseService.getDataQualityChecks());
        sections.put("recentAssets", dataCatalogService.getRecentlyUpdated());
        dashboardData.put("sections", sections);

        return ResponseEntity.ok(dashboardData);
    }
}
