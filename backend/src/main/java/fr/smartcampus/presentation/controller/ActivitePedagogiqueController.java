package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ActivitePedagogiqueService;
import fr.smartcampus.domain.entity.ActivitePedagogique;
import fr.smartcampus.domain.entity.ElementDeModule;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.ActivitePedagogiqueRequest;
import fr.smartcampus.shared.dto.response.ActivitePedagogiqueResponse;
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
@RequestMapping("/v1/activites")
@RequiredArgsConstructor
@Tag(name = "ActivitesPedagogiques", description = "Activite pedagogique management")
public class ActivitePedagogiqueController extends BaseApiController {

    private final ActivitePedagogiqueService activitePedagogiqueService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all activites pedagogiques")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activites retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<ActivitePedagogiqueResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<ActivitePedagogique> result = activitePedagogiqueService.getAll(pageable);
        PaginatedResponse<ActivitePedagogiqueResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get an activite pedagogique by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activite found"),
            @ApiResponse(responseCode = "404", description = "Activite not found")
    })
    public ResponseEntity<ActivitePedagogiqueResponse> getById(@PathVariable Long id) {
        ActivitePedagogique activite = activitePedagogiqueService.getById(id);
        return ResponseEntity.ok(toResponse(activite));
    }

    @GetMapping("/by-element/{elementId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List activites by element de module")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activites retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Element not found")
    })
    public ResponseEntity<PaginatedResponse<ActivitePedagogiqueResponse>> getByElement(
            @PathVariable Long elementId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<ActivitePedagogique> result = activitePedagogiqueService.getByElement(elementId, pageable);
        PaginatedResponse<ActivitePedagogiqueResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Create a new activite pedagogique")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Activite created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ActivitePedagogiqueResponse> create(@Valid @RequestBody ActivitePedagogiqueRequest request) {
        ElementDeModule element = new ElementDeModule();
        element.setId(request.getElementDeModuleId());
        ActivitePedagogique activite = ActivitePedagogique.builder()
                .type(request.getType()).volumeHoraire(request.getVolumeHoraire())
                .elementDeModule(element).build();
        ActivitePedagogique created = activitePedagogiqueService.create(activite);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Update an activite pedagogique")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activite updated successfully"),
            @ApiResponse(responseCode = "404", description = "Activite not found")
    })
    public ResponseEntity<ActivitePedagogiqueResponse> update(@PathVariable Long id,
                                                               @Valid @RequestBody ActivitePedagogiqueRequest request) {
        ElementDeModule element = new ElementDeModule();
        element.setId(request.getElementDeModuleId());
        ActivitePedagogique updated = ActivitePedagogique.builder()
                .type(request.getType()).volumeHoraire(request.getVolumeHoraire())
                .elementDeModule(element).build();
        ActivitePedagogique result = activitePedagogiqueService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an activite pedagogique")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Activite deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Activite not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        activitePedagogiqueService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ActivitePedagogiqueResponse toResponse(ActivitePedagogique a) {
        return ActivitePedagogiqueResponse.builder()
                .id(a.getId()).type(a.getType()).volumeHoraire(a.getVolumeHoraire())
                .elementDeModuleId(a.getElementDeModule() != null ? a.getElementDeModule().getId() : null)
                .createdAt(a.getCreatedAt()).updatedAt(a.getUpdatedAt())
                .build();
    }
}

