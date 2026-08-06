package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.CoordinationService;
import fr.smartcampus.domain.entity.Coordination;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.CoordinationRequest;
import fr.smartcampus.shared.dto.response.CoordinationResponse;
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
@RequestMapping("/v1/coordinations")
@RequiredArgsConstructor
@Tag(name = "Coordinations", description = "Coordination management")
public class CoordinationController extends BaseApiController {

    private final CoordinationService coordinationService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all coordinations")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Coordinations retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<CoordinationResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Coordination> result = coordinationService.getAll(pageable);
        PaginatedResponse<CoordinationResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a coordination by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Coordination found"),
            @ApiResponse(responseCode = "404", description = "Coordination not found")
    })
    public ResponseEntity<CoordinationResponse> getById(@PathVariable Long id) {
        Coordination coordination = coordinationService.getById(id);
        return ResponseEntity.ok(toResponse(coordination));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Create a new coordination")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Coordination created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<CoordinationResponse> create(@Valid @RequestBody CoordinationRequest request) {
        Coordination coordination = Coordination.builder()
                .dateDebut(request.getDateDebut())
                .dateFin(request.getDateFin())
                .build();
        Coordination created = coordinationService.create(coordination);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Update a coordination")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Coordination updated successfully"),
            @ApiResponse(responseCode = "404", description = "Coordination not found")
    })
    public ResponseEntity<CoordinationResponse> update(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> request) {
        Coordination updated = Coordination.builder()
                .dateDebut((java.time.LocalDate) request.get("dateDebut"))
                .dateFin((java.time.LocalDate) request.get("dateFin"))
                .build();
        Coordination result = coordinationService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a coordination")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Coordination deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Coordination not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        coordinationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private CoordinationResponse toResponse(Coordination c) {
        return CoordinationResponse.builder()
                .id(c.getId())
                .dateDebut(c.getDateDebut())
                .dateFin(c.getDateFin())
                .moduleId(c.getModule() != null ? c.getModule().getId() : null)
                .moduleTitre(c.getModule() != null ? c.getModule().getTitre() : null)
                .enseignantId(c.getEnseignant() != null ? c.getEnseignant().getId() : null)
                .enseignantNom(c.getEnseignant() != null ? c.getEnseignant().getNom() : null)
                .enseignantPrenom(c.getEnseignant() != null ? c.getEnseignant().getPrenom() : null)
                .createdAt(c.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(c.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(c.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(c.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
