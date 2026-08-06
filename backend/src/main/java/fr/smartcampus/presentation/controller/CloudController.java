package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.DisasterRecoveryService;
import fr.smartcampus.application.service.RegionService;
import fr.smartcampus.domain.entity.Region;
import fr.smartcampus.infrastructure.cloud.CloudProvider;
import fr.smartcampus.infrastructure.deployment.DeploymentStrategy;
import fr.smartcampus.shared.dto.request.CloudDeployRequest;
import fr.smartcampus.shared.dto.request.RegionRequest;
import fr.smartcampus.shared.dto.response.CloudStatusResponse;
import fr.smartcampus.shared.dto.response.RegionResponse;
import fr.smartcampus.shared.enums.CloudBackupStrategy;
import fr.smartcampus.shared.enums.CloudProviderType;
import fr.smartcampus.shared.enums.DeploymentType;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/v1/cloud")
@RequiredArgsConstructor
@Tag(name = "Cloud Platform", description = "Multi-cloud management, regions, and deployments")
public class CloudController extends BaseApiController {

    private final List<CloudProvider> cloudProviders;
    private final List<DeploymentStrategy> deploymentStrategies;
    private final RegionService regionService;
    private final DisasterRecoveryService disasterRecoveryService;

    // Cloud Providers

    @GetMapping("/providers")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "List all cloud providers")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Providers retrieved successfully")
    })
    public ResponseEntity<List<Map<String, Object>>> getProviders() {
        List<Map<String, Object>> providers = cloudProviders.stream()
                .map(p -> {
                    Map<String, Object> info = new HashMap<>();
                    info.put("name", p.getProviderType().name());
                    info.put("type", p.getProviderType().name());
                    info.put("status", "AVAILABLE");
                    return info;
                })
                .collect(Collectors.toList());
        return ResponseEntity.ok(providers);
    }

    // Regions

    @GetMapping("/regions")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List all cloud regions")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Regions retrieved successfully")
    })
    public ResponseEntity<Page<RegionResponse>> getRegions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size) {
        Page<Region> regions = regionService.getAll(createPageable(page, size, "id", "asc"));
        Page<RegionResponse> response = regions.map(this::toResponse);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/regions/{id}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get a region by ID")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Region found"),
            @ApiResponse(responseCode = "404", description = "Region not found")
    })
    public ResponseEntity<RegionResponse> getRegionById(@PathVariable Long id) {
        Region region = regionService.getById(id);
        return ResponseEntity.ok(toResponse(region));
    }

    @GetMapping("/regions/provider/{provider}")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List regions by cloud provider")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Regions retrieved successfully")
    })
    public ResponseEntity<List<RegionResponse>> getRegionsByProvider(@PathVariable String provider) {
        CloudProviderType providerType = CloudProviderType.valueOf(provider.toUpperCase());
        List<Region> regions = regionService.getByProvider(providerType);
        return ResponseEntity.ok(regions.stream().map(this::toResponse).toList());
    }

    @GetMapping("/regions/active")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "List active regions")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Active regions retrieved successfully")
    })
    public ResponseEntity<List<RegionResponse>> getActiveRegions() {
        List<Region> regions = regionService.getActiveRegions();
        return ResponseEntity.ok(regions.stream().map(this::toResponse).toList());
    }

    @GetMapping("/regions/primary")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get primary region")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Primary region found"),
            @ApiResponse(responseCode = "404", description = "No primary region set")
    })
    public ResponseEntity<RegionResponse> getPrimaryRegion() {
        Region region = regionService.getPrimaryRegion();
        return ResponseEntity.ok(toResponse(region));
    }

    @PostMapping("/regions")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create a new region")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "201", description = "Region created successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid input")
    })
    public ResponseEntity<RegionResponse> createRegion(@Valid @RequestBody RegionRequest request) {
        Region region = Region.builder()
                .name(request.getName())
                .provider(CloudProviderType.valueOf(request.getProvider().toUpperCase()))
                .endpoint(request.getEndpoint())
                .status(fr.smartcampus.shared.enums.RegionStatus.valueOf(
                        request.getStatus() != null ? request.getStatus().toUpperCase() : "ACTIVE"))
                .isPrimary(request.getIsPrimary() != null ? request.getIsPrimary() : false)
                .location(request.getLocation())
                .avgLatencyMs(request.getAvgLatencyMs())
                .capacityPercentage(request.getCapacityPercentage() != null ? request.getCapacityPercentage() : 0.0)
                .build();
        Region created = regionService.create(region);
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(created));
    }

    @PutMapping("/regions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update a region")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Region updated successfully"),
            @ApiResponse(responseCode = "404", description = "Region not found")
    })
    public ResponseEntity<RegionResponse> updateRegion(@PathVariable Long id,
                                                        @Valid @RequestBody RegionRequest request) {
        Region updated = Region.builder()
                .name(request.getName())
                .endpoint(request.getEndpoint())
                .status(fr.smartcampus.shared.enums.RegionStatus.valueOf(
                        request.getStatus() != null ? request.getStatus().toUpperCase() : "ACTIVE"))
                .isPrimary(request.getIsPrimary() != null ? request.getIsPrimary() : false)
                .location(request.getLocation())
                .avgLatencyMs(request.getAvgLatencyMs())
                .capacityPercentage(request.getCapacityPercentage() != null ? request.getCapacityPercentage() : 0.0)
                .build();
        Region result = regionService.update(id, updated);
        return ResponseEntity.ok(toResponse(result));
    }

    @DeleteMapping("/regions/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete a region")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "204", description = "Region deleted successfully"),
            @ApiResponse(responseCode = "404", description = "Region not found")
    })
    public ResponseEntity<Void> deleteRegion(@PathVariable Long id) {
        regionService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/regions/{fromId}/failover/{toId}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Failover from one region to another")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Failover completed successfully"),
            @ApiResponse(responseCode = "400", description = "Failover not possible")
    })
    public ResponseEntity<RegionResponse> failover(@PathVariable Long fromId, @PathVariable Long toId) {
        Region result = regionService.failover(fromId, toId);
        return ResponseEntity.ok(toResponse(result));
    }

    @GetMapping("/regions/{id}/replication")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get replication status for a region")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Replication status retrieved"),
            @ApiResponse(responseCode = "404", description = "Region not found")
    })
    public ResponseEntity<Map<String, Object>> getReplicationStatus(@PathVariable Long id) {
        Map<String, Object> status = regionService.getReplicationStatus(id);
        return ResponseEntity.ok(status);
    }

    // Deploy

    @PostMapping("/deploy")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Deploy a service using a deployment strategy")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Deployment completed successfully"),
            @ApiResponse(responseCode = "400", description = "Invalid deployment request")
    })
    public ResponseEntity<Map<String, Object>> deploy(@Valid @RequestBody CloudDeployRequest request) {
        DeploymentType deployType = request.getDeploymentType() != null
                ? DeploymentType.valueOf(request.getDeploymentType().toUpperCase())
                : DeploymentType.ROLLING_UPDATE;

        DeploymentStrategy strategy = deploymentStrategies.stream()
                .filter(s -> s.getClass().getSimpleName().toLowerCase().contains(deployType.name().toLowerCase().replace("_", "")))
                .findFirst()
                .orElse(deploymentStrategies.get(deploymentStrategies.size() - 1));

        Map<String, Object> config = request.getConfig() != null ? request.getConfig() : Map.of();
        var status = strategy.deploy(request.getServiceName(), request.getVersion(), config);

        Map<String, Object> result = new HashMap<>();
        result.put("serviceName", request.getServiceName());
        result.put("version", request.getVersion());
        result.put("provider", request.getProvider());
        result.put("deploymentType", deployType.name());
        result.put("status", status);
        result.put("timestamp", LocalDateTime.now());

        return ResponseEntity.ok(result);
    }

    // Status

    @GetMapping("/status")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get overall cloud platform status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Status retrieved successfully")
    })
    public ResponseEntity<Map<String, Object>> getStatus() {
        Map<String, Object> status = new HashMap<>();
        status.put("platform", "SmartCampus Cloud v4.0");
        status.put("providers", cloudProviders.stream()
                .map(p -> p.getProviderType().name())
                .collect(Collectors.toList()));
        status.put("activeRegions", regionService.getActiveRegions().size());
        status.put("totalRegions", regionService.getAll(
                org.springframework.data.domain.PageRequest.of(0, 100)).getTotalElements());
        status.put("drStatus", disasterRecoveryService.getDrStatus());
        status.put("timestamp", LocalDateTime.now());
        return ResponseEntity.ok(status);
    }

    // DR Endpoints

    @PostMapping("/dr/backup")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Execute disaster recovery backup")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Backup completed successfully")
    })
    public ResponseEntity<Map<String, Object>> executeBackup(
            @RequestParam String serviceName,
            @RequestParam(defaultValue = "FULL") String strategy) {
        CloudBackupStrategy backupStrategy = CloudBackupStrategy.valueOf(strategy.toUpperCase());
        Map<String, Object> result = disasterRecoveryService.executeBackupStrategy(serviceName, backupStrategy);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/dr/restore")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Execute disaster recovery restore")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Restore completed successfully")
    })
    public ResponseEntity<Map<String, Object>> executeRestore(
            @RequestParam String serviceName,
            @RequestParam String backupId,
            @RequestParam Long targetRegionId) {
        Map<String, Object> result = disasterRecoveryService.executeRestoreStrategy(serviceName, backupId, targetRegionId);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/dr/failover")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Execute disaster recovery failover")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Failover completed successfully")
    })
    public ResponseEntity<Map<String, Object>> executeFailover(@RequestParam String serviceName) {
        Map<String, Object> result = disasterRecoveryService.executeFailoverStrategy(serviceName);
        return ResponseEntity.ok(result);
    }

    @PostMapping("/dr/test")
    @PreAuthorize("hasAnyRole('ADMIN', 'SUPER_ADMIN')")
    @Operation(summary = "Run disaster recovery test")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "DR test completed")
    })
    public ResponseEntity<Map<String, Object>> runDrTest(@RequestParam String serviceName) {
        Map<String, Object> result = disasterRecoveryService.executeTestingStrategy(serviceName);
        return ResponseEntity.ok(result);
    }

    @GetMapping("/dr/status")
    @PreAuthorize("isAuthenticated()")
    @Operation(summary = "Get disaster recovery status")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "DR status retrieved")
    })
    public ResponseEntity<Map<String, Object>> getDrStatus() {
        Map<String, Object> status = disasterRecoveryService.getDrStatus();
        return ResponseEntity.ok(status);
    }

    private RegionResponse toResponse(Region r) {
        return RegionResponse.builder()
                .id(r.getId())
                .name(r.getName())
                .provider(r.getProvider().name())
                .endpoint(r.getEndpoint())
                .status(r.getStatus().name())
                .isPrimary(r.isPrimary())
                .location(r.getLocation())
                .avgLatencyMs(r.getAvgLatencyMs())
                .capacityPercentage(r.getCapacityPercentage())
                .createdAt(r.getCreatedAt() != null ? java.time.LocalDateTime.ofInstant(r.getCreatedAt(), java.time.ZoneId.systemDefault()) : null)
                .updatedAt(r.getUpdatedAt() != null ? java.time.LocalDateTime.ofInstant(r.getUpdatedAt(), java.time.ZoneId.systemDefault()) : null)
                .build();
    }
}
