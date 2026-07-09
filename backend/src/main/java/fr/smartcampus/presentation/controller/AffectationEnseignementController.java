package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.AffectationEnseignementService;
import fr.smartcampus.domain.entity.AffectationEnseignement;
import fr.smartcampus.domain.entity.ActivitePedagogique;
import fr.smartcampus.domain.entity.AnneeUniversitaire;
import fr.smartcampus.domain.entity.Enseignant;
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
@Tag(name = "AffectationsEnseignement", description = "Affectation enseignement management")
public class AffectationEnseignementController extends BaseApiController {

    private final AffectationEnseignementService affectationEnseignementService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all affectations d'enseignement")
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
    @Operation(summary = "Get an affectation enseignement by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Affectation found"),
            @ApiResponse(responseCode = "404", description = "Affectation not found")
    })
    public ResponseEntity<AffectationEnseignementResponse> getById(@PathVariable Long id) {
        AffectationEnseignement affectation = affectationEnseignementService.getById(id);
        return ResponseEntity.ok(toResponse(affectation));
    }

    @GetMapping("/by-activite/{activiteId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List affectations by activite pedagogique")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Affectations retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Activite not found")
    })
    public ResponseEntity<PaginatedResponse<AffectationEnseignementResponse>> getByActivite(
            @PathVariable Long activiteId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<AffectationEnseignement> result = affectationEnseignementService.getByActivite(activiteId, pageable);
        PaginatedResponse<AffectationEnseignementResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-enseignant/{enseignantId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List affectations by enseignant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Affectations retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Enseignant not found")
    })
    public ResponseEntity<PaginatedResponse<AffectationEnseignementResponse>> getByEnseignant(
            @PathVariable Long enseignantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<AffectationEnseignement> result = affectationEnseignementService.getByEnseignant(enseignantId, pageable);
        PaginatedResponse<AffectationEnseignementResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-annee/{anneeId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List affectations by annee universitaire")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Affectations retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Annee not found")
    })
    public ResponseEntity<PaginatedResponse<AffectationEnseignementResponse>> getByAnnee(
            @PathVariable Long anneeId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<AffectationEnseignement> result = affectationEnseignementService.getByAnnee(anneeId, pageable);
        PaginatedResponse<AffectationEnseignementResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Create a new affectation enseignement")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Affectation created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<AffectationEnseignementResponse> create(
            @Valid @RequestBody AffectationEnseignementRequest request) {
        ActivitePedagogique activite = new ActivitePedagogique();
        activite.setId(request.getActivitePedagogiqueId());
        Enseignant enseignant = new Enseignant();
        enseignant.setId(request.getEnseignantId());
        AnneeUniversitaire annee = new AnneeUniversitaire();
        annee.setId(request.getAnneeUniversitaireId());
        AffectationEnseignement affectation = AffectationEnseignement.builder()
                .dateDebut(request.getDateDebut()).dateFin(request.getDateFin())
                .activitePedagogique(activite).enseignant(enseignant).anneeUniversitaire(annee).build();
        AffectationEnseignement created = affectationEnseignementService.create(affectation);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Update an affectation enseignement")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Affectation updated successfully"),
            @ApiResponse(responseCode = "404", description = "Affectation not found")
    })
    public ResponseEntity<AffectationEnseignementResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody AffectationEnseignementRequest request) {
        ActivitePedagogique activite = new ActivitePedagogique();
        activite.setId(request.getActivitePedagogiqueId());
        Enseignant enseignant = new Enseignant();
        enseignant.setId(request.getEnseignantId());
        AnneeUniversitaire annee = new AnneeUniversitaire();
        annee.setId(request.getAnneeUniversitaireId());
        AffectationEnseignement updated = AffectationEnseignement.builder()
                .dateDebut(request.getDateDebut()).dateFin(request.getDateFin())
                .activitePedagogique(activite).enseignant(enseignant).anneeUniversitaire(annee).build();
        AffectationEnseignement result = affectationEnseignementService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an affectation enseignement")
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
                .dateDebut(a.getDateDebut()).dateFin(a.getDateFin())
                .activitePedagogiqueId(a.getActivitePedagogique() != null ? a.getActivitePedagogique().getId() : null)
                .enseignantId(a.getEnseignant() != null ? a.getEnseignant().getId() : null)
                .enseignantNom(a.getEnseignant() != null ? a.getEnseignant().getNom() : null)
                .enseignantPrenom(a.getEnseignant() != null ? a.getEnseignant().getPrenom() : null)
                .anneeUniversitaireId(a.getAnneeUniversitaire() != null ? a.getAnneeUniversitaire().getId() : null)
                .createdAt(a.getCreatedAt()).updatedAt(a.getUpdatedAt())
                .build();
    }
}

