package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.mkt.InstallationService;
import fr.smartcampus.application.service.mkt.PluginService;
import fr.smartcampus.domain.entity.mkt.Plugin;
import fr.smartcampus.domain.entity.mkt.PluginInstallation;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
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

    private final PluginService pluginService;
    private final InstallationService installationService;

    // ============ Catalog ============

    @GetMapping("/plugins")
    @Operation(summary = "List published plugins")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugins retrieved")
    })
    public ResponseEntity<Page<Plugin>> getPlugins(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        return ResponseEntity.ok(pluginService.getPublishedPlugins(PageRequest.of(page, size)));
    }

    @GetMapping("/plugins/featured")
    @Operation(summary = "Get featured plugins")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Featured plugins retrieved")
    })
    public ResponseEntity<List<Plugin>> getFeaturedPlugins() {
        return ResponseEntity.ok(pluginService.getFeaturedPlugins());
    }

    @GetMapping("/plugins/popular")
    @Operation(summary = "Get popular plugins")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Popular plugins retrieved")
    })
    public ResponseEntity<List<Plugin>> getPopularPlugins() {
        return ResponseEntity.ok(pluginService.getPopularPlugins());
    }

    @GetMapping("/plugins/search")
    @Operation(summary = "Search plugins")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Search results")
    })
    public ResponseEntity<List<Plugin>> searchPlugins(@RequestParam String query) {
        return ResponseEntity.ok(pluginService.searchPlugins(query));
    }

    @GetMapping("/plugins/category/{category}")
    @Operation(summary = "Get plugins by category")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugins retrieved")
    })
    public ResponseEntity<List<Plugin>> getPluginsByCategory(@PathVariable String category) {
        return ResponseEntity.ok(pluginService.getPluginsByCategory(category));
    }

    @GetMapping("/plugins/{slug}")
    @Operation(summary = "Get plugin by slug")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugin found"),
            @ApiResponse(responseCode = "404", description = "Plugin not found")
    })
    public ResponseEntity<Plugin> getPlugin(@PathVariable String slug) {
        return ResponseEntity.ok(pluginService.getPluginBySlug(slug));
    }

    // ============ Publishing ============

    @PostMapping("/plugins")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @Operation(summary = "Create plugin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Plugin created")
    })
    public ResponseEntity<Plugin> createPlugin(@RequestBody Map<String, Object> request) {
        String name = (String) request.get("name");
        String description = (String) request.get("description");
        String category = (String) request.get("category");
        String version = (String) request.getOrDefault("version", "1.0.0");

        return ResponseEntity.ok(pluginService.createPlugin(name, description, category, version, getCurrentUserId()));
    }

    @PutMapping("/plugins/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @Operation(summary = "Update plugin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugin updated")
    })
    public ResponseEntity<Plugin> updatePlugin(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        return ResponseEntity.ok(pluginService.updatePlugin(id, request));
    }

    @PostMapping("/plugins/{id}/submit")
    @PreAuthorize("hasAnyRole('ADMIN', 'DEVELOPER')")
    @Operation(summary = "Submit plugin for review")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugin submitted")
    })
    public ResponseEntity<Plugin> submitForReview(@PathVariable Long id) {
        return ResponseEntity.ok(pluginService.submitForReview(id));
    }

    @PostMapping("/plugins/{id}/approve")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Approve plugin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugin approved")
    })
    public ResponseEntity<Plugin> approvePlugin(@PathVariable Long id) {
        return ResponseEntity.ok(pluginService.approvePlugin(id));
    }

    @PostMapping("/plugins/{id}/publish")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Publish plugin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugin published")
    })
    public ResponseEntity<Plugin> publishPlugin(@PathVariable Long id) {
        return ResponseEntity.ok(pluginService.publishPlugin(id));
    }

    // ============ Installation ============

    @PostMapping("/install/{pluginId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Install plugin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Plugin installed")
    })
    public ResponseEntity<PluginInstallation> installPlugin(@PathVariable Long pluginId) {
        Long organizationId = getCurrentOrganizationId();
        return ResponseEntity.ok(installationService.installPlugin(organizationId, pluginId));
    }

    @GetMapping("/installed")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List installed plugins")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Installed plugins retrieved")
    })
    public ResponseEntity<List<PluginInstallation>> getInstalledPlugins() {
        Long organizationId = getCurrentOrganizationId();
        return ResponseEntity.ok(installationService.getInstallations(organizationId));
    }

    @PostMapping("/uninstall/{pluginId}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Uninstall plugin")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Plugin uninstalled")
    })
    public ResponseEntity<Void> uninstallPlugin(@PathVariable Long pluginId) {
        Long organizationId = getCurrentOrganizationId();
        installationService.uninstallPlugin(organizationId, pluginId);
        return ResponseEntity.noContent().build();
    }

    // ============ Stats ============

    @GetMapping("/stats")
    @Operation(summary = "Get marketplace statistics")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Stats retrieved")
    })
    public ResponseEntity<Map<String, Object>> getMarketplaceStats() {
        return ResponseEntity.ok(pluginService.getMarketplaceStats());
    }

    private Long getCurrentUserId() {
        return 1L; // Simplified
    }

    private Long getCurrentOrganizationId() {
        return 1L; // Simplified
    }
}
