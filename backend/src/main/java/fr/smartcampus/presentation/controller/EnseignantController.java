package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.EnseignantService;
import fr.smartcampus.domain.entity.Enseignant;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.CreateEnseignantPermanentRequest;
import fr.smartcampus.shared.dto.request.CreateEnseignantVacataireRequest;
import fr.smartcampus.shared.dto.response.EnseignantResponse;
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
@RequestMapping("/v1/enseignants")
@RequiredArgsConstructor
@Tag(name = "Enseignants", description = "Enseignant management")
public class EnseignantController extends BaseApiController {

    private final EnseignantService enseignantService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all enseignants")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Enseignants retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<EnseignantResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Enseignant> result = enseignantService.getAll(pageable);
        PaginatedResponse<EnseignantResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get an enseignant by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Enseignant found"),
            @ApiResponse(responseCode = "404", description = "Enseignant not found")
    })
    public ResponseEntity<EnseignantResponse> getById(@PathVariable Long id) {
        Enseignant enseignant = enseignantService.getById(id);
        return ResponseEntity.ok(toResponse(enseignant));
    }

    @GetMapping("/permanent")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all permanent enseignants")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Permanent enseignants retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<EnseignantResponse>> getPermanents(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Enseignant> result = enseignantService.getPermanents(pageable);
        PaginatedResponse<EnseignantResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/vacataire")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all vacataire enseignants")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Vacataire enseignants retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<EnseignantResponse>> getVacataires(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Enseignant> result = enseignantService.getVacataires(pageable);
        PaginatedResponse<EnseignantResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Search enseignants by name or email")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Search results retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<EnseignantResponse>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Enseignant> result = enseignantService.search(q, pageable);
        PaginatedResponse<EnseignantResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @PostMapping("/permanent")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Create a permanent enseignant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Enseignant created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<EnseignantResponse> createPermanent(
            @Valid @RequestBody CreateEnseignantPermanentRequest request) {
        Enseignant created = enseignantService.createPermanent(
                request.getNom(), request.getPrenom(), request.getEmail(), request.getGrade());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PostMapping("/vacataire")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Create a vacataire enseignant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Enseignant created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<EnseignantResponse> createVacataire(
            @Valid @RequestBody CreateEnseignantVacataireRequest request) {
        Enseignant created = enseignantService.createVacataire(
                request.getNom(), request.getPrenom(), request.getEmail(), request.getCodeCIN());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Update an enseignant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Enseignant updated successfully"),
            @ApiResponse(responseCode = "404", description = "Enseignant not found")
    })
    public ResponseEntity<EnseignantResponse> update(@PathVariable Long id,
                                                      @RequestBody Enseignant enseignant) {
        Enseignant result = enseignantService.update(id, enseignant);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an enseignant")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Enseignant deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Enseignant not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        enseignantService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private EnseignantResponse toResponse(Enseignant e) {
        return EnseignantResponse.builder()
                .id(e.getId()).nom(e.getNom()).prenom(e.getPrenom()).email(e.getEmail())
                .type(e.getClass().getSimpleName())
                .createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt())
                .build();
    }
}

