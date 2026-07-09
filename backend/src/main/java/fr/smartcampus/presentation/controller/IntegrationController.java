package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.IntegrationService;
import fr.smartcampus.domain.entity.Integration;
import fr.smartcampus.domain.entity.IntegrationLog;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.IntegrationStatus;
import fr.smartcampus.shared.enums.IntegrationType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/v1/integrations")
@RequiredArgsConstructor
@Tag(name = "Integrations", description = "Integration hub management")
public class IntegrationController extends BaseApiController {

    private final IntegrationService integrationService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all integrations")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Integrations retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<Integration>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        return ResponseEntity.ok(integrationService.getAll(pageable));
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get an integration by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Integration found"),
            @ApiResponse(responseCode = "404", description = "Integration not found")
    })
    public ResponseEntity<Integration> getById(@PathVariable Long id) {
        return ResponseEntity.ok(integrationService.getById(id));
    }

    @GetMapping("/status/{status}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get integrations by status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Integrations retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<Integration>> getByStatus(
            @PathVariable IntegrationStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        return ResponseEntity.ok(integrationService.getByStatus(status, pageable));
    }

    @GetMapping("/type/{type}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get integrations by type")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Integrations retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<Integration>> getByType(
            @PathVariable IntegrationType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        return ResponseEntity.ok(integrationService.getByType(type, pageable));
    }

    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Search integrations by keyword")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Integrations retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<Integration>> search(
            @RequestParam String query,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        return ResponseEntity.ok(integrationService.search(query, pageable));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new integration")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Integration created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<Integration> create(@RequestBody Integration integration) {
        Integration created = integrationService.create(integration);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update an integration")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Integration updated successfully"),
            @ApiResponse(responseCode = "404", description = "Integration not found")
    })
    public ResponseEntity<Integration> update(@PathVariable Long id, @RequestBody Integration integration) {
        return ResponseEntity.ok(integrationService.update(id, integration));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an integration")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Integration deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Integration not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        integrationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/sync")
    @PreAuthorize("hasAnyRole('ADMIN', 'INTEGRATION_MANAGER')")
    @Operation(summary = "Sync data from an integration")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Sync completed successfully"),
            @ApiResponse(responseCode = "400", description = "Sync failed"),
            @ApiResponse(responseCode = "404", description = "Integration not found")
    })
    public ResponseEntity<Map<String, Object>> sync(@PathVariable Long id) {
        return ResponseEntity.ok(integrationService.syncData(id));
    }

    @GetMapping("/{id}/logs")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get integration logs")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Logs retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Integration not found")
    })
    public ResponseEntity<PaginatedResponse<IntegrationLog>> getLogs(
            @PathVariable Long id,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "timestamp") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        return ResponseEntity.ok(integrationService.getIntegrationLogs(id, pageable));
    }

    @PostMapping("/{id}/test")
    @PreAuthorize("hasAnyRole('ADMIN', 'INTEGRATION_MANAGER')")
    @Operation(summary = "Test connection to an integration")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Connection test completed"),
            @ApiResponse(responseCode = "404", description = "Integration not found")
    })
    public ResponseEntity<Map<String, Object>> testConnection(@PathVariable Long id) {
        return ResponseEntity.ok(integrationService.testConnection(id));
    }

    @GetMapping("/stats")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get integration statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(integrationService.getIntegrationStats());
    }
}
