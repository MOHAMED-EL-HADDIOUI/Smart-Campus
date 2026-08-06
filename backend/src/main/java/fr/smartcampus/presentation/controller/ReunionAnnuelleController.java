package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ReunionAnnuelleService;
import fr.smartcampus.domain.entity.ReunionAnnuelle;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.ReunionAnnuelleRequest;
import fr.smartcampus.shared.dto.response.ReunionAnnuelleResponse;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/reunions")
@RequiredArgsConstructor
@Tag(name = "Reunions Annuelles", description = "Annual meeting management")
public class ReunionAnnuelleController extends BaseApiController {

    private final ReunionAnnuelleService reunionAnnuelleService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all reunions")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reunions retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<ReunionAnnuelleResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<ReunionAnnuelle> result = reunionAnnuelleService.getAll(pageable);
        PaginatedResponse<ReunionAnnuelleResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a reunion by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reunion found"),
            @ApiResponse(responseCode = "404", description = "Reunion not found")
    })
    public ResponseEntity<ReunionAnnuelleResponse> getById(@PathVariable Long id) {
        ReunionAnnuelle reunion = reunionAnnuelleService.getById(id);
        return ResponseEntity.ok(toResponse(reunion));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Create a new reunion")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Reunion created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ReunionAnnuelleResponse> create(@Valid @RequestBody ReunionAnnuelleRequest request) {
        ReunionAnnuelle reunion = ReunionAnnuelle.builder()
                .dateReunion(request.getDateReunion())
                .lieu(request.getLieu())
                .build();
        ReunionAnnuelle created = reunionAnnuelleService.create(reunion, request.getEnseignantIds() != null ? request.getEnseignantIds() : List.of());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Update a reunion")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reunion updated successfully"),
            @ApiResponse(responseCode = "404", description = "Reunion not found")
    })
    @SuppressWarnings("unchecked")
    public ResponseEntity<ReunionAnnuelleResponse> update(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        ReunionAnnuelle updated = ReunionAnnuelle.builder()
                .dateReunion(request.get("dateReunion") != null ? java.time.LocalDate.parse(request.get("dateReunion").toString()) : null)
                .lieu((String) request.get("lieu"))
                .build();
        List<Long> enseignantIds = request.containsKey("enseignantIds")
                ? (List<Long>) request.get("enseignantIds") : java.util.Collections.emptyList();
        ReunionAnnuelle result = reunionAnnuelleService.update(id, updated, enseignantIds);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a reunion")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Reunion deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Reunion not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reunionAnnuelleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ReunionAnnuelleResponse toResponse(ReunionAnnuelle r) {
        return ReunionAnnuelleResponse.builder()
                .id(r.getId())
                .dateReunion(r.getDateReunion())
                .lieu(r.getLieu())
                .anneeUniversitaireId(r.getAnneeUniversitaire() != null ? r.getAnneeUniversitaire().getId() : null)
                .enseignantIds(r.getEnseignants() != null
                        ? r.getEnseignants().stream().map(e -> e.getId()).toList()
                        : java.util.List.of())
                .createdAt(r.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(r.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(r.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(r.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
