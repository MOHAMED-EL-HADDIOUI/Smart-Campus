package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.PeriodeEnseignementService;
import fr.smartcampus.domain.entity.AnneeUniversitaire;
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
@Tag(name = "PeriodesEnseignement", description = "Periode d'enseignement management")
public class PeriodeEnseignementController extends BaseApiController {

    private final PeriodeEnseignementService periodeEnseignementService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all periodes d'enseignement")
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

    @GetMapping("/by-annee/{anneeId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List periodes by annee universitaire")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Periodes retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Annee universitaire not found")
    })
    public ResponseEntity<PaginatedResponse<PeriodeEnseignementResponse>> getByAnnee(
            @PathVariable Long anneeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<PeriodeEnseignement> result = periodeEnseignementService.getByAnnee(anneeId, pageable);
        PaginatedResponse<PeriodeEnseignementResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Create a new periode d'enseignement")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Periode created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<PeriodeEnseignementResponse> create(@Valid @RequestBody PeriodeEnseignementRequest request) {
        AnneeUniversitaire annee = new AnneeUniversitaire();
        annee.setId(request.getAnneeUniversitaireId());
        PeriodeEnseignement periode = PeriodeEnseignement.builder()
                .libelle(request.getLibelle())
                .dateDebut(request.getDateDebut()).dateFin(request.getDateFin())
                .anneeUniversitaire(annee).build();
        PeriodeEnseignement created = periodeEnseignementService.create(periode);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Update a periode d'enseignement")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Periode updated successfully"),
            @ApiResponse(responseCode = "404", description = "Periode not found")
    })
    public ResponseEntity<PeriodeEnseignementResponse> update(@PathVariable Long id,
                                                               @Valid @RequestBody PeriodeEnseignementRequest request) {
        AnneeUniversitaire annee = new AnneeUniversitaire();
        annee.setId(request.getAnneeUniversitaireId());
        PeriodeEnseignement updated = PeriodeEnseignement.builder()
                .libelle(request.getLibelle())
                .dateDebut(request.getDateDebut()).dateFin(request.getDateFin())
                .anneeUniversitaire(annee).build();
        PeriodeEnseignement result = periodeEnseignementService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a periode d'enseignement")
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
                .id(p.getId()).libelle(p.getLibelle())
                .dateDebut(p.getDateDebut()).dateFin(p.getDateFin())
                .anneeUniversitaireId(p.getAnneeUniversitaire() != null ? p.getAnneeUniversitaire().getId() : null)
                .createdAt(p.getCreatedAt()).updatedAt(p.getUpdatedAt())
                .build();
    }
}

