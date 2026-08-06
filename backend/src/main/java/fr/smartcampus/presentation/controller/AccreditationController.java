package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.AccreditationService;
import fr.smartcampus.domain.entity.Accreditation;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.AccreditationRequest;
import fr.smartcampus.shared.dto.response.AccreditationResponse;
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
@RequestMapping("/v1/accreditations")
@RequiredArgsConstructor
@Tag(name = "Accreditations", description = "Accreditation management")
public class AccreditationController extends BaseApiController {

    private final AccreditationService accreditationService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all accreditations")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Accreditations retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<AccreditationResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Accreditation> result = accreditationService.getAll(pageable);
        PaginatedResponse<AccreditationResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get an accreditation by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Accreditation found"),
            @ApiResponse(responseCode = "404", description = "Accreditation not found")
    })
    public ResponseEntity<AccreditationResponse> getById(@PathVariable Long id) {
        Accreditation accreditation = accreditationService.getById(id);
        return ResponseEntity.ok(toResponse(accreditation));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Create a new accreditation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Accreditation created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<AccreditationResponse> create(@Valid @RequestBody AccreditationRequest request) {
        Accreditation accreditation = Accreditation.builder()
                .dateDebut(request.getDateDebut())
                .dateFin(request.getDateFin())
                .build();
        Accreditation created = accreditationService.create(accreditation);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Update an accreditation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Accreditation updated successfully"),
            @ApiResponse(responseCode = "404", description = "Accreditation not found")
    })
    public ResponseEntity<AccreditationResponse> update(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> request) {
        Accreditation updated = Accreditation.builder()
                .dateDebut((java.time.LocalDate) request.get("dateDebut"))
                .dateFin((java.time.LocalDate) request.get("dateFin"))
                .build();
        Accreditation result = accreditationService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an accreditation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Accreditation deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Accreditation not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        accreditationService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private AccreditationResponse toResponse(Accreditation a) {
        return AccreditationResponse.builder()
                .id(a.getId())
                .dateDebut(a.getDateDebut())
                .dateFin(a.getDateFin())
                .filiereId(a.getFiliere() != null ? a.getFiliere().getId() : null)
                .filiereTitre(a.getFiliere() != null ? a.getFiliere().getTitre() : null)
                .createdAt(a.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(a.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(a.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(a.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
