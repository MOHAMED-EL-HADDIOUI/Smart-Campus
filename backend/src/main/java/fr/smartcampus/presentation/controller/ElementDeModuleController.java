package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.ElementDeModuleService;
import fr.smartcampus.domain.entity.ElementDeModule;
import fr.smartcampus.domain.entity.Module;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.ElementDeModuleRequest;
import fr.smartcampus.shared.dto.response.ElementDeModuleResponse;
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
@RequestMapping("/v1/elements")
@RequiredArgsConstructor
@Tag(name = "ElementsDeModule", description = "Element de module management")
public class ElementDeModuleController extends BaseApiController {

    private final ElementDeModuleService elementDeModuleService;

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all elements de module")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Elements retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<ElementDeModuleResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<ElementDeModule> result = elementDeModuleService.getAll(pageable);
        PaginatedResponse<ElementDeModuleResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get an element de module by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Element found"),
            @ApiResponse(responseCode = "404", description = "Element not found")
    })
    public ResponseEntity<ElementDeModuleResponse> getById(@PathVariable Long id) {
        ElementDeModule element = elementDeModuleService.getById(id);
        return ResponseEntity.ok(toResponse(element));
    }

    @GetMapping("/by-module/{moduleId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List elements by module")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Elements retrieved successfully"),
            @ApiResponse(responseCode = "404", description = "Module not found")
    })
    public ResponseEntity<PaginatedResponse<ElementDeModuleResponse>> getByModule(
            @PathVariable Long moduleId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<ElementDeModule> result = elementDeModuleService.getByModule(moduleId, pageable);
        PaginatedResponse<ElementDeModuleResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Create a new element de module")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Element created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<ElementDeModuleResponse> create(@Valid @RequestBody ElementDeModuleRequest request) {
        Module module = new Module();
        module.setId(request.getModuleId());
        ElementDeModule element = ElementDeModule.builder()
                .titre(request.getTitre()).module(module).build();
        ElementDeModule created = elementDeModuleService.create(element);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'COORDINATOR')")
    @Operation(summary = "Update an element de module")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Element updated successfully"),
            @ApiResponse(responseCode = "404", description = "Element not found")
    })
    public ResponseEntity<ElementDeModuleResponse> update(@PathVariable Long id,
                                                           @Valid @RequestBody ElementDeModuleRequest request) {
        Module module = new Module();
        module.setId(request.getModuleId());
        ElementDeModule updated = ElementDeModule.builder()
                .titre(request.getTitre()).module(module).build();
        ElementDeModule result = elementDeModuleService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete an element de module")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Element deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Element not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        elementDeModuleService.delete(id);
        return ResponseEntity.noContent().build();
    }

    private ElementDeModuleResponse toResponse(ElementDeModule e) {
        return ElementDeModuleResponse.builder()
                .id(e.getId())
                .titre(e.getTitre())
                .moduleId(e.getModule() != null ? e.getModule().getId() : null)
                .createdAt(e.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(e.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(e.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(e.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
