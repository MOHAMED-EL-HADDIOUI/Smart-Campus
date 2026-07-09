package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.BulkService;
import fr.smartcampus.shared.dto.request.BulkRequest;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/bulk")
@RequiredArgsConstructor
@Tag(name = "Bulk Operations", description = "Bulk delete and update operations")
public class BulkController {

    private final BulkService bulkService;

    @DeleteMapping("/{entityName}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Bulk delete entities by IDs", description = "Soft-deletes multiple entities of the given type")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Entities deleted successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid entity name or IDs")
    })
    public ResponseEntity<Void> bulkDelete(
            @PathVariable String entityName,
            @Valid @RequestBody BulkRequest request) {
        bulkService.deleteEntities(entityName, request.getIds());
        return ResponseEntity.ok().build();
    }

    @PutMapping("/{entityName}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Bulk update entities by IDs", description = "Updates multiple entities of the given type with provided fields")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Entities updated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid entity name, IDs, or update fields")
    })
    public ResponseEntity<Void> bulkUpdate(
            @PathVariable String entityName,
            @Valid @RequestBody BulkRequest request) {
        if (request.getUpdates() == null || request.getUpdates().isEmpty()) {
            throw new IllegalArgumentException("Updates map must not be empty");
        }
        bulkService.updateEntities(entityName, request.getIds(), request.getUpdates());
        return ResponseEntity.ok().build();
    }
}
