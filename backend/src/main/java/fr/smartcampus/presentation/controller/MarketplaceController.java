package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.MarketplaceService;
import fr.smartcampus.domain.entity.Plugin;
import fr.smartcampus.domain.entity.PluginInstallation;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.PluginReviewRequest;
import fr.smartcampus.shared.dto.response.PluginResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/v1/marketplace")
@RequiredArgsConstructor
@Tag(name = "Marketplace", description = "Plugin marketplace")
public class MarketplaceController extends BaseApiController {

    private final MarketplaceService marketplaceService;

    @GetMapping("/search")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Search plugins in marketplace")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Search results retrieved successfully")
    })
    public ResponseEntity<PaginatedResponse<PluginResponse>> searchPlugins(
            @RequestParam(required = false) String q,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String status,
            @RequestParam(defaultValue = "rating") String sortBy,
            @RequestParam(defaultValue = "desc") String sortDir,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        PaginatedResponse<Plugin> result = marketplaceService.searchPlugins(
                q, type, status, sortBy, sortDir, page, size);
        PaginatedResponse<PluginResponse> response = new PaginatedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getPage(), result.getSize(), result.getTotalElements(), result.getTotalPages());
        return ResponseEntity.ok(response);
    }

    @GetMapping("/plugins/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get plugin details from marketplace")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugin details retrieved"),
            @ApiResponse(responseCode = "404", description = "Plugin not found")
    })
    public ResponseEntity<PluginResponse> getPluginDetails(@PathVariable Long id) {
        Plugin plugin = marketplaceService.getPluginDetails(id);
        return ResponseEntity.ok(toResponse(plugin));
    }

    @PostMapping("/plugins/{pluginId}/install")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Install a plugin from marketplace")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Plugin installed successfully"),
            @ApiResponse(responseCode = "400", description = "Plugin cannot be installed")
    })
    public ResponseEntity<Map<String, Object>> installPlugin(
            @PathVariable Long pluginId,
            @RequestBody Map<String, Long> body) {
        Long tenantId = body.get("tenantId");
        if (tenantId == null) {
            return ResponseEntity.badRequest().build();
        }
        PluginInstallation installation = marketplaceService.installPlugin(pluginId, tenantId);
        return ResponseEntity.status(HttpStatus.CREATED).body(Map.of(
                "installationId", installation.getId(),
                "pluginId", installation.getPluginId(),
                "tenantId", installation.getTenantId(),
                "message", "Plugin installed successfully"
        ));
    }

    @DeleteMapping("/plugins/{pluginId}/uninstall")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Uninstall a plugin from marketplace")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Plugin uninstalled successfully"),
            @ApiResponse(responseCode = "404", description = "Installation not found")
    })
    public ResponseEntity<Void> uninstallPlugin(
            @PathVariable Long pluginId,
            @RequestParam Long tenantId) {
        marketplaceService.uninstallPlugin(pluginId, tenantId);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/plugins/{pluginId}/rate")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Rate a plugin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugin rated successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid rating")
    })
    public ResponseEntity<PluginResponse> ratePlugin(
            @PathVariable Long pluginId,
            @Valid @RequestBody PluginReviewRequest request) {
        Plugin rated = marketplaceService.ratePlugin(
                pluginId, request.getRating().doubleValue(), request.getTenantId());
        return ResponseEntity.ok(toResponse(rated));
    }

    @GetMapping("/featured")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get featured plugins")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Featured plugins retrieved")
    })
    public ResponseEntity<List<PluginResponse>> getFeaturedPlugins(
            @RequestParam(defaultValue = "10") int limit) {
        List<Plugin> plugins = marketplaceService.getFeaturedPlugins(limit);
        return ResponseEntity.ok(plugins.stream().map(this::toResponse).toList());
    }

    @GetMapping("/popular")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get popular plugins")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Popular plugins retrieved")
    })
    public ResponseEntity<List<PluginResponse>> getPopularPlugins(
            @RequestParam(defaultValue = "10") int limit) {
        List<Plugin> plugins = marketplaceService.getPopularPlugins(limit);
        return ResponseEntity.ok(plugins.stream().map(this::toResponse).toList());
    }

    @GetMapping("/new")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get new plugins")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "New plugins retrieved")
    })
    public ResponseEntity<List<PluginResponse>> getNewPlugins(
            @RequestParam(defaultValue = "10") int limit) {
        List<Plugin> plugins = marketplaceService.getNewPlugins(limit);
        return ResponseEntity.ok(plugins.stream().map(this::toResponse).toList());
    }

    @GetMapping("/stats")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get marketplace statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Statistics retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getMarketplaceStats() {
        return ResponseEntity.ok(marketplaceService.getMarketplaceStats());
    }

    private PluginResponse toResponse(Plugin p) {
        return PluginResponse.builder()
                .id(p.getId())
                .name(p.getName())
                .version(p.getVersion())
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
                .createdAt(p.getCreatedAt())
                .updatedAt(p.getUpdatedAt())
                .build();
    }
}
