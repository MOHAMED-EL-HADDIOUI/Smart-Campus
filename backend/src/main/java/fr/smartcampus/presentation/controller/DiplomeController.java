package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.DiplomeService;
import fr.smartcampus.domain.entity.Diplome;
import fr.smartcampus.domain.entity.EnseignantVacataire;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.DiplomeRequest;
import fr.smartcampus.shared.dto.response.DiplomeResponse;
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
@RequestMapping("/v1/diplomes")
@RequiredArgsConstructor
@Tag(name = "Diplomes", description = "Diplome management")
public class DiplomeController extends BaseApiController {

    private final DiplomeService diplomeService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all diplomes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Diplomes retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<DiplomeResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Diplome> result = diplomeService.getAll(pageable);
        PaginatedResponse<DiplomeResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a diplome by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Diplome found"),
            @ApiResponse(responseCode = "404", description = "Diplome not found")
    })
    public ResponseEntity<DiplomeResponse> getById(@PathVariable Long id) {
        Diplome diplome = diplomeService.getById(id);
        return ResponseEntity.ok(toResponse(diplome));
    }

    @GetMapping("/by-enseignant/{enseignantId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List diplomes by enseignant vacataire")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Diplomes retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Enseignant not found")
    })
    public ResponseEntity<PaginatedResponse<DiplomeResponse>> getByEnseignant(
            @PathVariable Long enseignantId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Diplome> result = diplomeService.getByEnseignant(enseignantId, pageable);
        PaginatedResponse<DiplomeResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Create a new diplome")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Diplome created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<DiplomeResponse> create(@Valid @RequestBody DiplomeRequest request) {
        EnseignantVacataire vacataire = new EnseignantVacataire();
        vacataire.setId(request.getEnseignantVacataireId());
        Diplome diplome = Diplome.builder()
                .anneeObtention(request.getAnneeObtention()).type(request.getType())
                .enseignantVacataire(vacataire).build();
        Diplome created = diplomeService.create(diplome);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Update a diplome")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Diplome updated successfully"),
            @ApiResponse(responseCode = "404", description = "Diplome not found")
    })
    public ResponseEntity<DiplomeResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody DiplomeRequest request) {
        EnseignantVacataire vacataire = new EnseignantVacataire();
        vacataire.setId(request.getEnseignantVacataireId());
        Diplome updated = Diplome.builder()
                .anneeObtention(request.getAnneeObtention()).type(request.getType())
                .enseignantVacataire(vacataire).build();
        Diplome result = diplomeService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a diplome")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Diplome deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Diplome not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        diplomeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private DiplomeResponse toResponse(Diplome d) {
        return DiplomeResponse.builder()
                .id(d.getId()).anneeObtention(d.getAnneeObtention()).type(d.getType())
                .enseignantVacataireId(d.getEnseignantVacataire() != null ? d.getEnseignantVacataire().getId() : null)
                .createdAt(d.getCreatedAt()).updatedAt(d.getUpdatedAt())
                .build();
    }
}

