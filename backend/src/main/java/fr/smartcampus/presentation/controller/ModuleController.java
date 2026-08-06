package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ModuleService;
import fr.smartcampus.domain.entity.Module;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.ModuleRequest;
import fr.smartcampus.shared.dto.response.ModuleResponse;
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
@RequestMapping("/v1/modules")
@RequiredArgsConstructor
@Tag(name = "Modules", description = "Module management")
public class ModuleController extends BaseApiController {

    private final ModuleService moduleService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all modules")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Modules retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<ModuleResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Module> result = moduleService.getAll(pageable);
        PaginatedResponse<ModuleResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a module by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Module found"),
            @ApiResponse(responseCode = "404", description = "Module not found")
    })
    public ResponseEntity<ModuleResponse> getById(@PathVariable Long id) {
        Module module = moduleService.getById(id);
        return ResponseEntity.ok(toResponse(module));
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Create a new module")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Module created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ModuleResponse> create(@Valid @RequestBody ModuleRequest request) {
        Module module = Module.builder()
                .titre(request.getTitre())
                .description(request.getDescription())
                .build();
        Module created = moduleService.create(module);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Update a module")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Module updated successfully"),
            @ApiResponse(responseCode = "404", description = "Module not found")
    })
    public ResponseEntity<ModuleResponse> update(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> request) {
        Module updated = Module.builder()
                .titre((String) request.get("titre"))
                .description((String) request.get("description"))
                .build();
        Module result = moduleService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a module")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Module deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Module not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        moduleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ModuleResponse toResponse(Module m) {
        return ModuleResponse.builder()
                .id(m.getId())
                .titre(m.getTitre())
                .description(m.getDescription())
                .accreditationId(m.getAccreditation() != null ? m.getAccreditation().getId() : null)
                .createdAt(m.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(m.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(m.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(m.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
