package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.EtapeService;
import fr.smartcampus.domain.entity.Accreditation;
import fr.smartcampus.domain.entity.Etape;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.EtapeRequest;
import fr.smartcampus.shared.dto.response.EtapeResponse;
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
@RequestMapping("/v1/etapes")
@RequiredArgsConstructor
@Tag(name = "Etapes", description = "Etape management")
public class EtapeController extends BaseApiController {

    private final EtapeService etapeService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all etapes")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Etapes retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<EtapeResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Etape> result = etapeService.getAll(pageable);
        PaginatedResponse<EtapeResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get an etape by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Etape found"),
            @ApiResponse(responseCode = "404", description = "Etape not found")
    })
    public ResponseEntity<EtapeResponse> getById(@PathVariable Long id) {
        Etape etape = etapeService.getById(id);
        return ResponseEntity.ok(toResponse(etape));
    }

    @GetMapping("/by-accreditation/{accreditationId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List etapes by accreditation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Etapes retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Accreditation not found")
    })
    public ResponseEntity<PaginatedResponse<EtapeResponse>> getByAccreditation(
            @PathVariable Long accreditationId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Etape> result = etapeService.getByAccreditation(accreditationId, pageable);
        PaginatedResponse<EtapeResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Create a new etape")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Etape created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<EtapeResponse> create(@Valid @RequestBody EtapeRequest request) {
        Accreditation accreditation = new Accreditation();
        accreditation.setId(request.getAccreditationId());
        Etape etape = Etape.builder()
                .intitule(request.getIntitule()).abreviation(request.getAbreviation())
                .accreditation(accreditation).build();
        Etape created = etapeService.create(etape);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    @Operation(summary = "Update an etape")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Etape updated successfully"),
            @ApiResponse(responseCode = "404", description = "Etape not found")
    })
    public ResponseEntity<EtapeResponse> update(@PathVariable Long id,
                                                 @Valid @RequestBody EtapeRequest request) {
        Accreditation accreditation = new Accreditation();
        accreditation.setId(request.getAccreditationId());
        Etape updated = Etape.builder()
                .intitule(request.getIntitule()).abreviation(request.getAbreviation())
                .accreditation(accreditation).build();
        Etape result = etapeService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an etape")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Etape deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Etape not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        etapeService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private EtapeResponse toResponse(Etape e) {
        return EtapeResponse.builder()
                .id(e.getId()).intitule(e.getIntitule()).abreviation(e.getAbreviation())
                .accreditationId(e.getAccreditation() != null ? e.getAccreditation().getId() : null)
                .createdAt(e.getCreatedAt()).updatedAt(e.getUpdatedAt())
                .build();
    }
}

