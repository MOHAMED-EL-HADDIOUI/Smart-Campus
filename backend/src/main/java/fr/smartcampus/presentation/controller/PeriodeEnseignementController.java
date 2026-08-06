package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.PeriodeEnseignementService;
import fr.smartcampus.domain.entity.PeriodeEnseignement;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.PeriodeEnseignementRequest;
import fr.smartcampus.shared.dto.response.PeriodeEnseignementResponse;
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
@RequestMapping("/v1/periodes")
@RequiredArgsConstructor
@Tag(name = "Periodes Enseignement", description = "Teaching period management")
public class PeriodeEnseignementController extends BaseApiController {

    private final PeriodeEnseignementService periodeEnseignementService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all periodes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Periodes retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<PeriodeEnseignementResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<PeriodeEnseignement> result = periodeEnseignementService.getAll(pageable);
        PaginatedResponse<PeriodeEnseignementResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a periode by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Periode found"),
            @ApiResponse(responseCode = "404", description = "Periode not found")
    })
    public ResponseEntity<PeriodeEnseignementResponse> getById(@PathVariable Long id) {
        PeriodeEnseignement periode = periodeEnseignementService.getById(id);
        return ResponseEntity.ok(toResponse(periode));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Create a new periode")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Periode created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<PeriodeEnseignementResponse> create(@Valid @RequestBody PeriodeEnseignementRequest request) {
        PeriodeEnseignement periode = PeriodeEnseignement.builder()
                .libelle(request.getLibelle())
                .dateDebut(request.getDateDebut())
                .dateFin(request.getDateFin())
                .build();
        PeriodeEnseignement created = periodeEnseignementService.create(periode);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Update a periode")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Periode updated successfully"),
            @ApiResponse(responseCode = "404", description = "Periode not found")
    })
    public ResponseEntity<PeriodeEnseignementResponse> update(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> request) {
        PeriodeEnseignement updated = PeriodeEnseignement.builder()
                .libelle((String) request.get("libelle"))
                .dateDebut((java.time.LocalDate) request.get("dateDebut"))
                .dateFin((java.time.LocalDate) request.get("dateFin"))
                .build();
        PeriodeEnseignement result = periodeEnseignementService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a periode")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Periode deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Periode not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        periodeEnseignementService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private PeriodeEnseignementResponse toResponse(PeriodeEnseignement p) {
        return PeriodeEnseignementResponse.builder()
                .id(p.getId())
                .libelle(p.getLibelle())
                .dateDebut(p.getDateDebut())
                .dateFin(p.getDateFin())
                .anneeUniversitaireId(p.getAnneeUniversitaire() != null ? p.getAnneeUniversitaire().getId() : null)
                .createdAt(p.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(p.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(p.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(p.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
