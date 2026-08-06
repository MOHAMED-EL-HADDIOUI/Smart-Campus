package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.PluginInstallationService;
import fr.smartcampus.application.service.PluginService;
import fr.smartcampus.application.service.PluginSandboxService;
import fr.smartcampus.application.service.PluginValidatorService;
import fr.smartcampus.application.service.PluginVersionService;
import fr.smartcampus.domain.entity.Plugin;
import fr.smartcampus.domain.entity.PluginInstallation;
import fr.smartcampus.domain.entity.PluginVersion;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.PluginInstallationRequest;
import fr.smartcampus.shared.dto.request.PluginRequest;
import fr.smartcampus.shared.dto.request.PluginVersionRequest;
import fr.smartcampus.shared.dto.response.PluginInstallationResponse;
import fr.smartcampus.shared.dto.response.PluginResponse;
import fr.smartcampus.shared.dto.response.PluginVersionResponse;
import fr.smartcampus.shared.enums.PluginStatus;
import fr.smartcampus.shared.enums.PluginType;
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

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/plugins")
@RequiredArgsConstructor
@Tag(name = "Plugins", description = "Plugin management")
public class PluginController extends BaseApiController {

    private final PluginService pluginService;
    private final PluginVersionService pluginVersionService;
    private final PluginInstallationService pluginInstallationService;
    private final PluginSandboxService pluginSandboxService;
    private final PluginValidatorService pluginValidatorService;

    // Plugin CRUD

    @GetMapping
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all plugins")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugins retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<PluginResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Plugin> result = pluginService.getAll(pageable);
        PaginatedResponse<PluginResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a plugin by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugin found"),
            @ApiResponse(responseCode = "404", description = "Plugin not found")
    })
    public ResponseEntity<PluginResponse> getById(@PathVariable Long id) {
        Plugin plugin = pluginService.getById(id);
        return ResponseEntity.ok(toResponse(plugin));
    }

    @GetMapping("/by-name/{name}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a plugin by name")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugin found"),
            @ApiResponse(responseCode = "404", description = "Plugin not found")
    })
    public ResponseEntity<PluginResponse> getByName(@PathVariable String name) {
        Plugin plugin = pluginService.getByName(name);
        return ResponseEntity.ok(toResponse(plugin));
    }

    @GetMapping("/by-status/{status}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List plugins by status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugins retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<PluginResponse>> getByStatus(
            @PathVariable PluginStatus status,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Plugin> result = pluginService.getByStatus(status, pageable);
        PaginatedResponse<PluginResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/by-type/{type}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List plugins by type")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugins retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<PluginResponse>> getByType(
            @PathVariable PluginType type,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Plugin> result = pluginService.getByType(type, pageable);
        PaginatedResponse<PluginResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Search plugins")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Search results retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<PluginResponse>> search(
            @RequestParam String q,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<Plugin> result = pluginService.search(q, pageable);
        PaginatedResponse<PluginResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/stats")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get plugin statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getStats() {
        return ResponseEntity.ok(pluginService.getPluginStats());
    }

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @Operation(summary = "Create a new plugin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Plugin created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<PluginResponse> create(@Valid @RequestBody PluginRequest request) {
        Plugin plugin = Plugin.builder()
                .name(request.getName())
                .versionNumber(request.getVersion())
                .description(request.getDescription())
                .author(request.getAuthor())
                .type(PluginType.valueOf(request.getType()))
                .config(request.getConfig())
                .permissions(request.getPermissions())
                .manifest(request.getManifest())
                .downloadUrl(request.getDownloadUrl())
                .build();
        Plugin created = pluginService.create(plugin);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @Operation(summary = "Update a plugin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugin updated successfully"),
            @ApiResponse(responseCode = "404", description = "Plugin not found")
    })
    public ResponseEntity<PluginResponse> update(@PathVariable Long id,
                                                  @Valid @RequestBody PluginRequest request) {
        Plugin updated = Plugin.builder()
                .name(request.getName())
                .versionNumber(request.getVersion())
                .description(request.getDescription())
                .author(request.getAuthor())
                .type(request.getType() != null ? PluginType.valueOf(request.getType()) : null)
                .config(request.getConfig())
                .permissions(request.getPermissions())
                .manifest(request.getManifest())
                .downloadUrl(request.getDownloadUrl())
                .build();
        Plugin result = pluginService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @PutMapping("/{id}/status")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update plugin status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status updated successfully"),
            @ApiResponse(responseCode = "404", description = "Plugin not found")
    })
    public ResponseEntity<PluginResponse> updateStatus(@PathVariable Long id,
                                                        @RequestBody Map<String, String> body) {
        PluginStatus status = PluginStatus.valueOf(body.get("status"));
        Plugin updated = pluginService.updateStatus(id, status);
        return ResponseEntity.ok(toResponse(updated));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a plugin (soft delete)")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Plugin deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Plugin not found")
    })
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        pluginService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PutMapping("/{id}/restore")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Restore a soft-deleted plugin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugin restored successfully"),
            @ApiResponse(responseCode = "404", description = "Plugin not found")
    })
    public ResponseEntity<PluginResponse> restore(@PathVariable Long id) {
        pluginService.restore(id);
        Plugin plugin = pluginService.getById(id);
        return ResponseEntity.ok(toResponse(plugin));
    }

    // Plugin Versions

    @GetMapping("/{pluginId}/versions")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List plugin versions")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Versions retrieved successfully")
    })
    public ResponseEntity<List<PluginVersionResponse>> getVersions(@PathVariable Long pluginId) {
        List<PluginVersion> versions = pluginVersionService.getByPluginId(pluginId);
        return ResponseEntity.ok(versions.stream().map(this::toVersionResponse).toList());
    }

    @GetMapping("/{pluginId}/versions/latest")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get latest plugin version")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Version found"),
            @ApiResponse(responseCode = "404", description = "No versions found")
    })
    public ResponseEntity<PluginVersionResponse> getLatestVersion(@PathVariable Long pluginId) {
        PluginVersion version = pluginVersionService.getLatestVersion(pluginId);
        return ResponseEntity.ok(toVersionResponse(version));
    }

    @PostMapping("/{pluginId}/versions")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @Operation(summary = "Create a new plugin version")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Version created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<PluginVersionResponse> createVersion(
            @PathVariable Long pluginId,
            @Valid @RequestBody PluginVersionRequest request) {
        PluginVersion version = PluginVersion.builder()
                .pluginId(pluginId)
                .versionNumber(request.getVersion())
                .changelog(request.getChangelog())
                .downloadUrl(request.getDownloadUrl())
                .build();
        PluginVersion created = pluginVersionService.create(version);
        return ResponseEntity.status(HttpStatus.CREATED).body(toVersionResponse(created));
    }

    // Plugin Installations

    @GetMapping("/{pluginId}/installations")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "List plugin installations")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Installations retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<PluginInstallationResponse>> getInstallations(
            @PathVariable Long pluginId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        Pageable pageable = createPageable(page, size, sortBy, sortDir);
        PaginatedResponse<PluginInstallation> result = pluginInstallationService.getAll(pageable);
        PaginatedResponse<PluginInstallationResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toInstallationResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    // Plugin Sandbox & Validation

    @GetMapping("/{id}/validate")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Validate plugin permissions")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Validation completed")
    })
    public ResponseEntity<Map<String, Object>> validatePermissions(@PathVariable Long id) {
        return ResponseEntity.ok(pluginSandboxService.validatePluginPermissions(id));
    }

    @GetMapping("/{id}/validate-manifest")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Validate plugin manifest")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Validation completed")
    })
    public ResponseEntity<Map<String, Object>> validateManifest(@PathVariable Long id) {
        return ResponseEntity.ok(pluginValidatorService.validateManifest(id));
    }

    @GetMapping("/{id}/validate-full")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Full plugin validation")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Validation completed")
    })
    public ResponseEntity<Map<String, Object>> validateFull(@PathVariable Long id) {
        return ResponseEntity.ok(pluginValidatorService.validatePluginFull(id));
    }

    @GetMapping("/{id}/resource-limits")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Get plugin resource limits")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Resource limits retrieved")
    })
    public ResponseEntity<Map<String, Object>> getResourceLimits(@PathVariable Long id) {
        return ResponseEntity.ok(pluginSandboxService.getPluginResourceLimits(id));
    }

    @PutMapping("/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Approve a plugin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugin approved"),
            @ApiResponse(responseCode = "400", description = "Plugin validation failed")
    })
    public ResponseEntity<PluginResponse> approvePlugin(@PathVariable Long id) {
        Plugin approved = pluginValidatorService.approvePlugin(id);
        return ResponseEntity.ok(toResponse(approved));
    }

    @PutMapping("/{id}/reject")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Reject a plugin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugin rejected"),
            @ApiResponse(responseCode = "404", description = "Plugin not found")
    })
    public ResponseEntity<PluginResponse> rejectPlugin(@PathVariable Long id,
                                                        @RequestBody Map<String, String> body) {
        Plugin rejected = pluginValidatorService.rejectPlugin(id, body.get("reason"));
        return ResponseEntity.ok(toResponse(rejected));
    }

    // Conversion methods

    private PluginResponse toResponse(Plugin p) {
        return PluginResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .version(p.getVersionNumber())
                .description(p.getDescription())
                .author(p.getAuthor())
                .type(p.getType() != null ? p.getType().name() : null)
                .status(p.getStatus() != null ? p.getStatus().name() : null)
                .config(p.getConfig())
                .permissions(p.getPermissions())
                .manifest(p.getManifest())
                .downloadUrl(p.getDownloadUrl())
                .installCount(p.getInstallCount())
                .rating(p.getRating())
                .createdAt(p.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(p.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(p.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(p.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }

    private PluginVersionResponse toVersionResponse(PluginVersion v) {
        return PluginVersionResponse.builder()
                .id(v.getId())
                .pluginId(v.getPluginId())
                .version(v.getVersionNumber())
                .changelog(v.getChangelog())
                .downloadUrl(v.getDownloadUrl())
                .publishedAt(v.getPublishedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(v.getPublishedAt(), java.time.ZoneId.systemDefault()) : null)
                .createdAt(v.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(v.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(v.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(v.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }

    private PluginInstallationResponse toInstallationResponse(PluginInstallation i) {
        return PluginInstallationResponse.builder()
                .id(i.getId())
                .pluginId(i.getPluginId())
                .tenantId(i.getTenantId())
                .installedAt(i.getInstalledAt())
                .enabled(i.isEnabled())
                .config(i.getConfig())
                .createdAt(i.getCreatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(i.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(i.getUpdatedAt() != null ? 
                    java.time.LocalDateTime.ofInstant(i.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
