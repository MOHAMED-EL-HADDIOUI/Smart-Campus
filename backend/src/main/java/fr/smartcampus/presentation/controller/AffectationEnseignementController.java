package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.AffectationEnseignementService;
import fr.smartcampus.domain.entity.AffectationEnseignement;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.AffectationEnseignementRequest;
import fr.smartcampus.shared.dto.response.AffectationEnseignementResponse;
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
@RequestMapping("/v1/affectations-enseignement")
@RequiredArgsConstructor
@Tag(name = "Affectations Enseignement", description = "Teaching assignment management")
public class AffectationEnseignementController extends BaseApiController {

    private final AffectationEnseignementService affectationEnseignementService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all affectations")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Affectations retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<AffectationEnseignementResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<AffectationEnseignement> result = affectationEnseignementService.getAll(pageable);
        PaginatedResponse<AffectationEnseignementResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get an affectation by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Affectation found"),
            @ApiResponse(responseCode = "404", description = "Affectation not found")
    })
    public ResponseEntity<AffectationEnseignementResponse> getById(@PathVariable Long id) {
        AffectationEnseignement affectation = affectationEnseignementService.getById(id);
        return ResponseEntity.ok(toResponse(affectation));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Create a new affectation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Affectation created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<AffectationEnseignementResponse> create(@Valid @RequestBody AffectationEnseignementRequest request) {
        AffectationEnseignement affectation = AffectationEnseignement.builder()
                .dateDebut(request.getDateDebut())
                .dateFin(request.getDateFin())
                .build();
        AffectationEnseignement created = affectationEnseignementService.create(affectation);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Update an affectation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Affectation updated successfully"),
            @ApiResponse(responseCode = "404", description = "Affectation not found")
    })
    public ResponseEntity<AffectationEnseignementResponse> update(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> request) {
        AffectationEnseignement updated = AffectationEnseignement.builder()
                .dateDebut((java.time.LocalDate) request.get("dateDebut"))
                .dateFin((java.time.LocalDate) request.get("dateFin"))
                .build();
        AffectationEnseignement result = affectationEnseignementService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an affectation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Affectation deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Affectation not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        affectationEnseignementService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private AffectationEnseignementResponse toResponse(AffectationEnseignement a) {
        return AffectationEnseignementResponse.builder()
                .id(a.getId())
                .dateDebut(a.getDateDebut())
                .dateFin(a.getDateFin())
                .activitePedagogiqueId(a.getActivitePedagogique() != null ? a.getActivitePedagogique().getId() : null)
                .enseignantId(a.getEnseignant() != null ? a.getEnseignant().getId() : null)
                .enseignantNom(a.getEnseignant() != null ? a.getEnseignant().getNom() : null)
                .enseignantPrenom(a.getEnseignant() != null ? a.getEnseignant().getPrenom() : null)
                .anneeUniversitaireId(a.getAnneeUniversitaire() != null ? a.getAnneeUniversitaire().getId() : null)
                .createdAt(a.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(a.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(a.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(a.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
