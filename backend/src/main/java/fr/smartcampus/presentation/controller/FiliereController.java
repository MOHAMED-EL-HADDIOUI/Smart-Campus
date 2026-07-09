package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.FiliereService;
import fr.smartcampus.domain.entity.Departement;
import fr.smartcampus.domain.entity.Filiere;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.FiliereRequest;
import fr.smartcampus.shared.dto.response.FiliereResponse;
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
@RequestMapping("/v1/filieres")
@RequiredArgsConstructor
@Tag(name = "Filieres", description = "Filiere management")
public class FiliereController extends BaseApiController {

    private final FiliereService filiereService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all filieres")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Filieres retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<FiliereResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Filiere> result = filiereService.getAll(pageable);
        PaginatedResponse<FiliereResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a filiere by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Filiere found"),
            @ApiResponse(responseCode = "404", description = "Filiere not found")
    })
    public ResponseEntity<FiliereResponse> getById(@PathVariable Long id) {
        Filiere filiere = filiereService.getById(id);
        return ResponseEntity.ok(toResponse(filiere));
    }

    @GetMapping("/by-departement/{departementId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List filieres by departement")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Filieres retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Departement not found")
    })
    public ResponseEntity<PaginatedResponse<FiliereResponse>> getByDepartement(
            @PathVariable Long departementId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Filiere> result = filiereService.getByDepartement(departementId, pageable);
        PaginatedResponse<FiliereResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Create a new filiere")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Filiere created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<FiliereResponse> create(@Valid @RequestBody FiliereRequest request) {
        Departement departement = new Departement();
        departement.setId(request.getDepartementId());
        Filiere filiere = Filiere.builder().titre(request.getTitre()).departement(departement).build();
        Filiere created = filiereService.create(filiere);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Update a filiere")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Filiere updated successfully"),
            @ApiResponse(responseCode = "404", description = "Filiere not found")
    })
    public ResponseEntity<FiliereResponse> update(@PathVariable Long id,
                                                   @Valid @RequestBody FiliereRequest request) {
        Departement departement = new Departement();
        departement.setId(request.getDepartementId());
        Filiere updated = Filiere.builder().titre(request.getTitre()).departement(departement).build();
        Filiere result = filiereService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a filiere")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Filiere deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Filiere not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        filiereService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private FiliereResponse toResponse(Filiere f) {
        return FiliereResponse.builder()
                .id(f.getId()).titre(f.getTitre())
                .departementId(f.getDepartement() != null ? f.getDepartement().getId() : null)
                .departementNom(f.getDepartement() != null ? f.getDepartement().getNom() : null)
                .createdAt(f.getCreatedAt()).updatedAt(f.getUpdatedAt())
                .build();
    }
}

