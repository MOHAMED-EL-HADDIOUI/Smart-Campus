package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ReunionAnnuelleService;
import fr.smartcampus.domain.entity.AnneeUniversitaire;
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

@RestController
@RequestMapping("/v1/reunions")
@RequiredArgsConstructor
@Tag(name = "ReunionsAnnuelles", description = "Reunion annuelle management")
public class ReunionAnnuelleController extends BaseApiController {

    private final ReunionAnnuelleService reunionAnnuelleService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all reunions annuelles")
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
    @Operation(summary = "Get a reunion annuelle by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reunion found"),
            @ApiResponse(responseCode = "404", description = "Reunion not found")
    })
    public ResponseEntity<ReunionAnnuelleResponse> getById(@PathVariable Long id) {
        ReunionAnnuelle reunion = reunionAnnuelleService.getById(id);
        return ResponseEntity.ok(toResponse(reunion));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Create a new reunion annuelle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Reunion created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ReunionAnnuelleResponse> create(@Valid @RequestBody ReunionAnnuelleRequest request) {
        AnneeUniversitaire annee = new AnneeUniversitaire();
        annee.setId(request.getAnneeUniversitaireId());
        ReunionAnnuelle reunion = ReunionAnnuelle.builder()
                .dateReunion(request.getDateReunion()).lieu(request.getLieu())
                .anneeUniversitaire(annee).build();
        ReunionAnnuelle created = reunionAnnuelleService.create(reunion, request.getEnseignantIds());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Update a reunion annuelle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Reunion updated successfully"),
            @ApiResponse(responseCode = "404", description = "Reunion not found")
    })
    public ResponseEntity<ReunionAnnuelleResponse> update(@PathVariable Long id,
                                                           @Valid @RequestBody ReunionAnnuelleRequest request) {
        AnneeUniversitaire annee = new AnneeUniversitaire();
        annee.setId(request.getAnneeUniversitaireId());
        ReunionAnnuelle updated = ReunionAnnuelle.builder()
                .dateReunion(request.getDateReunion()).lieu(request.getLieu())
                .anneeUniversitaire(annee).build();
        ReunionAnnuelle result = reunionAnnuelleService.update(id, updated, request.getEnseignantIds());
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a reunion annuelle")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Reunion deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Reunion not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        reunionAnnuelleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/participants/{enseignantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Add a participant to a reunion")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Participant added successfully"),
            @ApiResponse(responseCode = "404", description = "Reunion or enseignant not found")
    })
    public ResponseEntity<ReunionAnnuelleResponse> addParticipant(@PathVariable Long id,
                                                                   @PathVariable Long enseignantId) {
        ReunionAnnuelle reunion = reunionAnnuelleService.addParticipant(id, enseignantId);
        return ResponseEntity.ok(toResponse(reunion));
    }

    @DeleteMapping("/{id}/participants/{enseignantId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Remove a participant from a reunion")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Participant removed successfully"),
            @ApiResponse(responseCode = "404", description = "Reunion or enseignant not found")
    })
    public ResponseEntity<Void> removeParticipant(@PathVariable Long id,
                                                   @PathVariable Long enseignantId) {
        reunionAnnuelleService.removeParticipant(id, enseignantId);
        return ResponseEntity.noContent().build();
    }

    private ReunionAnnuelleResponse toResponse(ReunionAnnuelle r) {
        return ReunionAnnuelleResponse.builder()
                .id(r.getId()).dateReunion(r.getDateReunion()).lieu(r.getLieu())
                .anneeUniversitaireId(r.getAnneeUniversitaire() != null ? r.getAnneeUniversitaire().getId() : null)
                .enseignantIds(r.getEnseignants() != null
                        ? r.getEnseignants().stream().map(e -> e.getId()).toList()
                        : java.util.List.of())
                .createdAt(r.getCreatedAt()).updatedAt(r.getUpdatedAt())
                .build();
    }
}

