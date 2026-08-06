package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.AffectationDeptService;
import fr.smartcampus.domain.entity.AffectationDept;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.AffectationDeptRequest;
import fr.smartcampus.shared.dto.response.AffectationDeptResponse;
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
@RequestMapping("/v1/affectations-dept")
@RequiredArgsConstructor
@Tag(name = "Affectations Dept", description = "Department assignment management")
public class AffectationDeptController extends BaseApiController {

    private final AffectationDeptService affectationDeptService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all affectations")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Affectations retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<AffectationDeptResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<AffectationDept> result = affectationDeptService.getAll(pageable);
        PaginatedResponse<AffectationDeptResponse> response = new PaginatedResponse<>(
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
    public ResponseEntity<AffectationDeptResponse> getById(@PathVariable Long id) {
        AffectationDept affectation = affectationDeptService.getById(id);
        return ResponseEntity.ok(toResponse(affectation));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Create a new affectation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Affectation created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<AffectationDeptResponse> create(@Valid @RequestBody AffectationDeptRequest request) {
        AffectationDept affectation = AffectationDept.builder()
                .dateDebut(request.getDateDebut())
                .dateFin(request.getDateFin())
                .build();
        AffectationDept created = affectationDeptService.create(affectation);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Update an affectation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Affectation updated successfully"),
            @ApiResponse(responseCode = "404", description = "Affectation not found")
    })
    public ResponseEntity<AffectationDeptResponse> update(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> request) {
        AffectationDept updated = AffectationDept.builder()
                .dateDebut((java.time.LocalDate) request.get("dateDebut"))
                .dateFin((java.time.LocalDate) request.get("dateFin"))
                .build();
        AffectationDept result = affectationDeptService.update(id, updated);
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
        affectationDeptService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private AffectationDeptResponse toResponse(AffectationDept a) {
        return AffectationDeptResponse.builder()
                .id(a.getId())
                .dateDebut(a.getDateDebut())
                .dateFin(a.getDateFin())
                .enseignantPermanentId(a.getEnseignantPermanent() != null ? a.getEnseignantPermanent().getId() : null)
                .enseignantNom(a.getEnseignantPermanent() != null ? a.getEnseignantPermanent().getNom() : null)
                .enseignantPrenom(a.getEnseignantPermanent() != null ? a.getEnseignantPermanent().getPrenom() : null)
                .departementId(a.getDepartement() != null ? a.getDepartement().getId() : null)
                .departementNom(a.getDepartement() != null ? a.getDepartement().getNom() : null)
                .createdAt(a.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(a.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(a.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(a.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
