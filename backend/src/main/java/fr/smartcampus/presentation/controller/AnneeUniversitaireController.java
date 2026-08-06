package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.AnneeUniversitaireService;
import fr.smartcampus.domain.entity.AnneeUniversitaire;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.AnneeUniversitaireRequest;
import fr.smartcampus.shared.dto.response.AnneeUniversitaireResponse;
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
@RequestMapping("/v1/annees")
@RequiredArgsConstructor
@Tag(name = "Annees Universitaires", description = "Academic year management")
public class AnneeUniversitaireController extends BaseApiController {

    private final AnneeUniversitaireService anneeUniversitaireService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all academic years")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Academic years retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<AnneeUniversitaireResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<AnneeUniversitaire> result = anneeUniversitaireService.getAll(pageable);
        PaginatedResponse<AnneeUniversitaireResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get an academic year by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Academic year found"),
            @ApiResponse(responseCode = "404", description = "Academic year not found")
    })
    public ResponseEntity<AnneeUniversitaireResponse> getById(@PathVariable Long id) {
        AnneeUniversitaire annee = anneeUniversitaireService.getById(id);
        return ResponseEntity.ok(toResponse(annee));
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new academic year")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Academic year created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<AnneeUniversitaireResponse> create(@Valid @RequestBody AnneeUniversitaireRequest request) {
        AnneeUniversitaire annee = AnneeUniversitaire.builder()
                .libelle(request.getLibelle())
                .dateDebut(request.getDateDebut())
                .dateFin(request.getDateFin())
                .build();
        AnneeUniversitaire created = anneeUniversitaireService.create(annee);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update an academic year")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Academic year updated successfully"),
            @ApiResponse(responseCode = "404", description = "Academic year not found")
    })
    public ResponseEntity<AnneeUniversitaireResponse> update(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> request) {
        AnneeUniversitaire updated = AnneeUniversitaire.builder()
                .libelle((String) request.get("libelle"))
                .dateDebut((java.time.LocalDate) request.get("dateDebut"))
                .dateFin((java.time.LocalDate) request.get("dateFin"))
                .build();
        AnneeUniversitaire result = anneeUniversitaireService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an academic year")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Academic year deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Academic year not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        anneeUniversitaireService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private AnneeUniversitaireResponse toResponse(AnneeUniversitaire a) {
        return AnneeUniversitaireResponse.builder()
                .id(a.getId())
                .libelle(a.getLibelle())
                .dateDebut(a.getDateDebut())
                .dateFin(a.getDateFin())
                .createdAt(a.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(a.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(a.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(a.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
