package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ComplianceReportService;
import fr.smartcampus.application.service.ComplianceService;
import fr.smartcampus.domain.entity.ComplianceAssessment;
import fr.smartcampus.domain.entity.ComplianceControl;
import fr.smartcampus.domain.entity.ComplianceStandard;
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
@RequestMapping("/v1/compliance")
@RequiredArgsConstructor
@Tag(name = "Compliance Platform", description = "Compliance standards, assessments, and reporting")
public class ComplianceController extends BaseApiController {

    private final ComplianceService complianceService;
    private final ComplianceReportService complianceReportService;

    // Standards endpoints

    @GetMapping("/standards")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "List all compliance standards")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Standards retrieved successfully"),
            @ApiResponse(responseCode = "403", description = "Access denied")
    })
    public ResponseEntity<List<ComplianceStandard>> getStandards() {
        return ResponseEntity.ok(complianceService.getAllStandards());
    }

    @GetMapping("/standards/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get compliance standard by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Standard retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Standard not found")
    })
    public ResponseEntity<ComplianceStandard> getStandard(@PathVariable Long id) {
        return ResponseEntity.ok(complianceService.getStandardById(id));
    }

    @GetMapping("/standards/category/{category}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get standards by category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Standards retrieved successfully")
    })
    public ResponseEntity<List<ComplianceStandard>> getStandardsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(complianceService.getStandardsByCategory(category));
    }

    // Assessment endpoints

    @PostMapping("/assess/{standardId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Create a compliance assessment")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Assessment created successfully"),
            @ApiResponse(responseCode = "404", description = "Standard not found")
    })
    public ResponseEntity<ComplianceAssessment> createAssessment(
            @PathVariable Long standardId,
            @RequestParam Long tenantId,
            @RequestParam(defaultValue = "system") String assessedBy) {
        ComplianceAssessment assessment = complianceService.assessCompliance(standardId, tenantId, assessedBy);
        return ResponseEntity.ok(assessment);
    }

    @GetMapping("/assessments/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get assessment by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Assessment retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Assessment not found")
    })
    public ResponseEntity<Map<String, Object>> getAssessment(@PathVariable Long id) {
        return ResponseEntity.ok(complianceService.generateReport(id));
    }

    // Report endpoints

    @GetMapping("/report/{assessmentId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get compliance report for assessment")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Report generated successfully"),
            @ApiResponse(responseCode = "404", description = "Assessment not found")
    })
    public ResponseEntity<Map<String, Object>> getReport(@PathVariable Long assessmentId) {
        return ResponseEntity.ok(complianceService.generateReport(assessmentId));
    }

    @GetMapping("/reports/tenant/{tenantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get comprehensive compliance report for tenant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Report generated successfully")
    })
    public ResponseEntity<Map<String, Object>> getComprehensiveReport(@PathVariable Long tenantId) {
        return ResponseEntity.ok(complianceReportService.generateComprehensiveReport(tenantId));
    }

    @GetMapping("/reports/{standardName}/tenant/{tenantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get specific standard compliance report")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Report generated successfully")
    })
    public ResponseEntity<Map<String, Object>> getStandardReport(
            @PathVariable String standardName,
            @PathVariable Long tenantId) {
        Map<String, Object> report = switch (standardName.toUpperCase()) {
            case "GDPR" -> complianceReportService.generateGDPRReport(tenantId);
            case "FERPA" -> complianceReportService.generateFERPAReport(tenantId);
            case "SOC2", "SOC 2" -> complianceReportService.generateSOC2Report(tenantId);
            case "ISO27001", "ISO 27001" -> complianceReportService.generateISO27001Report(tenantId);
            case "HIPAA" -> complianceReportService.generateHIPAAReport(tenantId);
            case "NIST", "NIST CSF" -> complianceReportService.generateNISTReport(tenantId);
            default -> Map.of("error", "Unknown standard: " + standardName);
        };
        return ResponseEntity.ok(report);
    }

    // Controls endpoints

    @GetMapping("/controls")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "List all controls for tenant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Controls retrieved successfully")
    })
    public ResponseEntity<List<ComplianceControl>> getControls(@RequestParam Long tenantId) {
        return ResponseEntity.ok(complianceService.getControlsByTenant(tenantId));
    }

    @GetMapping("/controls/standard/{standardId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get controls by standard")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Controls retrieved successfully")
    })
    public ResponseEntity<List<ComplianceControl>> getControlsByStandard(@PathVariable Long standardId) {
        return ResponseEntity.ok(complianceService.trackControlsByStandard(standardId));
    }

    @GetMapping("/controls/{controlId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get control by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Control retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Control not found")
    })
    public ResponseEntity<ComplianceControl> getControl(@PathVariable Long controlId) {
        return ResponseEntity.ok(complianceService.trackControl(controlId));
    }

    // Alert endpoint

    @GetMapping("/alerts/{tenantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Check for non-compliance alerts")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Alert status retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> checkAlerts(@PathVariable Long tenantId) {
        return ResponseEntity.ok(complianceService.alertOnNonCompliance(tenantId));
    }

    // Dashboard endpoint

    @GetMapping("/dashboard/{tenantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get compliance dashboard")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Dashboard retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getDashboard(@PathVariable Long tenantId) {
        return ResponseEntity.ok(complianceService.getComplianceDashboard(tenantId));
    }
}
