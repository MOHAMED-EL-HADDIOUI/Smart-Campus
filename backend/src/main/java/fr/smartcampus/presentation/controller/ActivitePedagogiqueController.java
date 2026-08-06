package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ActivitePedagogiqueService;
import fr.smartcampus.domain.entity.ActivitePedagogique;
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
@Tag(name = "Activites Pedagogiques", description = "Teaching activity management")
public class ActivitePedagogiqueController extends BaseApiController {

    private final ActivitePedagogiqueService activitePedagogiqueService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all activities")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activities retrieved successfully")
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
    @Operation(summary = "Get an activity by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activity found"),
            @ApiResponse(responseCode = "404", description = "Activity not found")
    })
    public ResponseEntity<ActivitePedagogiqueResponse> getById(@PathVariable Long id) {
        ActivitePedagogique activite = activitePedagogiqueService.getById(id);
        return ResponseEntity.ok(toResponse(activite));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR', 'TEACHER')")
    @Operation(summary = "Create a new activity")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Activity created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ActivitePedagogiqueResponse> create(@Valid @RequestBody ActivitePedagogiqueRequest request) {
        ActivitePedagogique activite = ActivitePedagogique.builder()
                .type(request.getType())
                .volumeHoraire(request.getVolumeHoraire())
                .build();
        ActivitePedagogique created = activitePedagogiqueService.create(activite);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR', 'TEACHER')")
    @Operation(summary = "Update an activity")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Activity updated successfully"),
            @ApiResponse(responseCode = "404", description = "Activity not found")
    })
    public ResponseEntity<ActivitePedagogiqueResponse> update(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> request) {
        ActivitePedagogique updated = ActivitePedagogique.builder()
                .type(request.get("type") != null ? fr.smartcampus.shared.enums.TypeActivite.valueOf((String) request.get("type")) : null)
                .volumeHoraire((Integer) request.get("volumeHoraire"))
                .build();
        ActivitePedagogique result = activitePedagogiqueService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an activity")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Activity deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Activity not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        activitePedagogiqueService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ActivitePedagogiqueResponse toResponse(ActivitePedagogique a) {
        return ActivitePedagogiqueResponse.builder()
                .id(a.getId())
                .type(a.getType())
                .volumeHoraire(a.getVolumeHoraire())
                .elementDeModuleId(a.getElementDeModule() != null ? a.getElementDeModule().getId() : null)
                .createdAt(a.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(a.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(a.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(a.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
