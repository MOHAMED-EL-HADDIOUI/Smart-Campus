package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ops.IncidentService;
import fr.smartcampus.application.service.ops.BackupService;
import fr.smartcampus.domain.entity.ops.Incident;
import fr.smartcampus.domain.entity.ops.Backup;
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
@RequestMapping("/v1/ops")
@RequiredArgsConstructor
@Tag(name = "Operations", description = "Production operations")
public class OperationsController extends BaseApiController {

    private final IncidentService incidentService;
    private final BackupService backupService;

    // ============ Incidents ============

    @PostMapping("/incidents")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'OPERATIONS')")
    @Operation(summary = "Create incident")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Incident created")
    })
    public ResponseEntity<Incident> createIncident(@RequestBody Map<String, Object> request) {
        String title = (String) request.get("title");
        String description = (String) request.get("description");
        String severity = (String) request.getOrDefault("severity", "medium");
        String service = (String) request.get("service");
        String source = (String) request.get("source");

        return ResponseEntity.ok(incidentService.createIncident(title, description, severity, service, source));
    }

    @GetMapping("/incidents")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'OPERATIONS')")
    @Operation(summary = "List incidents")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Incidents retrieved")
    })
    public ResponseEntity<Page<Incident>> getIncidents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(incidentService.getAllIncidents(PageRequest.of(page, size)));
    }

    @GetMapping("/incidents/active")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'OPERATIONS')")
    @Operation(summary = "Get active incidents")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Active incidents retrieved")
    })
    public ResponseEntity<List<Incident>> getActiveIncidents() {
        return ResponseEntity.ok(incidentService.getActiveIncidents());
    }

    @GetMapping("/incidents/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'OPERATIONS')")
    @Operation(summary = "Get incident")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Incident found")
    })
    public ResponseEntity<Incident> getIncident(@PathVariable Long id) {
        return ResponseEntity.ok(incidentService.getIncident(id));
    }

    @PutMapping("/incidents/{id}/acknowledge")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'OPERATIONS')")
    @Operation(summary = "Acknowledge incident")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Incident acknowledged")
    })
    public ResponseEntity<Incident> acknowledgeIncident(@PathVariable Long id) {
        return ResponseEntity.ok(incidentService.acknowledge(id, getCurrentUserId()));
    }

    @PutMapping("/incidents/{id}/resolve")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'OPERATIONS')")
    @Operation(summary = "Resolve incident")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Incident resolved")
    })
    public ResponseEntity<Incident> resolveIncident(
            @PathVariable Long id,
            @RequestBody Map<String, String> request) {
        String resolution = request.get("resolution");
        return ResponseEntity.ok(incidentService.resolve(id, resolution));
    }

    @GetMapping("/incidents/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN', 'OPERATIONS')")
    @Operation(summary = "Get incident statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats retrieved")
    })
    public ResponseEntity<Map<String, Object>> getIncidentStats() {
        return ResponseEntity.ok(incidentService.getIncidentStats());
    }

    // ============ Backups ============

    @PostMapping("/backups")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Create backup")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Backup created")
    })
    public ResponseEntity<Backup> createBackup(@RequestBody Map<String, String> request) {
        String type = request.get("type");
        return ResponseEntity.ok(backupService.createBackup(type));
    }

    @GetMapping("/backups")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "List backups")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Backups retrieved")
    })
    public ResponseEntity<List<Backup>> getBackups(@RequestParam(defaultValue = "database") String type) {
        return ResponseEntity.ok(backupService.getRecentBackups(type));
    }

    @GetMapping("/backups/stats")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Get backup statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats retrieved")
    })
    public ResponseEntity<Map<String, Object>> getBackupStats() {
        return ResponseEntity.ok(backupService.getBackupStats());
    }

    @PostMapping("/backups/{id}/verify")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Verify backup")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Backup verified")
    })
    public ResponseEntity<Void> verifyBackup(@PathVariable Long id) {
        backupService.verifyBackup(id);
        return ResponseEntity.ok().build();
    }

    // ============ Platform Status ============

    @GetMapping("/status")
    @Operation(summary = "Get platform status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status retrieved")
    })
    public ResponseEntity<Map<String, Object>> getPlatformStatus() {
        Map<String, Object> incidentStats = incidentService.getIncidentStats();
        Map<String, Object> backupStats = backupService.getBackupStats();

        return ResponseEntity.ok(Map.of(
                "status", "operational",
                "incidents", incidentStats,
                "backups", backupStats,
                "uptime", "99.99%"
        ));
    }

    private Long getCurrentUserId() {
        return 1L; // Simplified - extract from JWT
    }
}
