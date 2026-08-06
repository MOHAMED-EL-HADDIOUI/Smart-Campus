package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.DepartementService;
import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.DepartementRequest;
import fr.smartcampus.shared.dto.response.DepartementResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/v1/departements")
@RequiredArgsConstructor
@Tag(name = "Departements", description = "Department management")
public class DepartementController extends BaseApiController {

    private final DepartementService departementService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all departements")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Departements retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<DepartementResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Departement> result = departementService.getAll(pageable);
        PaginatedResponse<DepartementResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a departement by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Departement found"),
            @ApiResponse(responseCode = "404", description = "Departement not found")
    })
    public ResponseEntity<DepartementResponse> getById(@PathVariable Long id) {
        Departement departement = departementService.getById(id);
        return ResponseEntity.ok(toResponse(departement));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new departement")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Departement created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<DepartementResponse> create(@Valid @RequestBody DepartementRequest request) {
        Departement departement = Departement.builder()
                .nom(request.getNom())
                .build();
        Departement created = departementService.create(departement);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a departement")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Departement updated successfully"),
            @ApiResponse(responseCode = "404", description = "Departement not found")
    })
    public ResponseEntity<DepartementResponse> update(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> request) {
        Departement updated = Departement.builder()
                .nom((String) request.get("nom"))
                .build();
        Departement result = departementService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a departement")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Departement deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Departement not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        departementService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private DepartementResponse toResponse(Departement d) {
        return DepartementResponse.builder()
                .id(d.getId())
                .nom(d.getNom())
                .createdAt(d.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(d.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(d.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(d.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
