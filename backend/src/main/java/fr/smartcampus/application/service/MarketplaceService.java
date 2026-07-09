package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Plugin;
import fr.smartcampus.domain.entity.PluginInstallation;
import fr.smartcampus.infrastructure.persistence.repository.PluginRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.PluginStatus;
import fr.smartcampus.shared.enums.PluginType;
import fr.smartcampus.shared.exception.BadRequestException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class MarketplaceService {

    private final PluginRepository pluginRepository;
    private final PluginInstallationService pluginInstallationService;
    private final PluginVersionService pluginVersionService;

    @Transactional(readOnly = true)
    public PaginatedResponse<Plugin> searchPlugins(String query, String type, String status,
                                                    String sortBy, String sortDir,
                                                    int page, int size) {
        Sort sort = sortDir != null && sortDir.equalsIgnoreCase("desc")
                ? Sort.by(sortBy != null ? sortBy : "rating").descending()
                : Sort.by(sortBy != null ? sortBy : "rating").ascending();
        Pageable pageable = PageRequest.of(page, size, sort);

        PluginType pluginType = null;
        PluginStatus pluginStatus = null;

        if (type != null && !type.isEmpty()) {
            try {
                pluginType = PluginType.valueOf(type.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Type de plugin invalide: " + type);
            }
        }

        if (status != null && !status.isEmpty()) {
            try {
                pluginStatus = PluginStatus.valueOf(status.toUpperCase());
            } catch (IllegalArgumentException e) {
                throw new BadRequestException("Statut de plugin invalide: " + status);
            }
        }

        Page<Plugin> result;
        if (query != null && !query.isEmpty()) {
            result = pluginRepository.searchActiveByName(query, pageable);
        } else if (pluginStatus != null && pluginType != null) {
            result = pluginRepository.findByStatusAndType(pluginStatus, pluginType, pageable);
        } else if (pluginStatus != null) {
            result = pluginRepository.findByStatus(pluginStatus, pageable);
        } else if (pluginType != null) {
            result = pluginRepository.findByType(pluginType, pageable);
        } else {
            result = pluginRepository.findByStatus(PluginStatus.ACTIVE, pageable);
        }

        return PaginatedResponse.of(result);
    }

    @Transactional(readOnly = true)
    public Plugin getPluginDetails(Long pluginId) {
        return pluginRepository.findById(pluginId)
                .orElseThrow(() -> new fr.smartcampus.shared.exception.ResourceNotFoundException("Plugin", pluginId));
    }

    public PluginInstallation installPlugin(Long pluginId, Long tenantId) {
        Plugin plugin = pluginRepository.findById(pluginId)
                .orElseThrow(() -> new fr.smartcampus.shared.exception.ResourceNotFoundException("Plugin", pluginId));
        if (plugin.getStatus() != PluginStatus.ACTIVE) {
            throw new BadRequestException("Ce plugin n'est pas disponible pour l'installation");
        }

        PluginInstallation installation = PluginInstallation.builder()
                .pluginId(pluginId)
                .tenantId(tenantId)
                .enabled(true)
                .build();
        return pluginInstallationService.install(installation);
    }

    public void uninstallPlugin(Long pluginId, Long tenantId) {
        PluginInstallation installation = pluginInstallationService
                .getByPluginIdAndTenantId(pluginId, tenantId);
        pluginInstallationService.uninstall(installation.getId());
    }

    public Plugin ratePlugin(Long pluginId, Double rating, Long tenantId) {
        Plugin plugin = pluginRepository.findById(pluginId)
                .orElseThrow(() -> new fr.smartcampus.shared.exception.ResourceNotFoundException("Plugin", pluginId));

        pluginInstallationService.getByPluginIdAndTenantId(pluginId, tenantId);

        Double currentRating = plugin.getRating();
        Long installCount = plugin.getInstallCount();

        if (currentRating == null || currentRating == 0.0) {
            plugin.setRating(rating);
        } else {
            double newRating = ((currentRating * installCount) + rating) / (installCount + 1);
            plugin.setRating(Math.round(newRating * 100.0) / 100.0);
        }

        return pluginRepository.save(plugin);
    }

    @Transactional(readOnly = true)
    public List<Plugin> getFeaturedPlugins(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by("rating").descending());
        return pluginRepository.findByStatus(PluginStatus.ACTIVE, pageable).getContent();
    }

    @Transactional(readOnly = true)
    public List<Plugin> getPopularPlugins(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by("installCount").descending());
        return pluginRepository.findByStatus(PluginStatus.ACTIVE, pageable).getContent();
    }

    @Transactional(readOnly = true)
    public List<Plugin> getNewPlugins(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by("createdAt").descending());
        return pluginRepository.findByStatus(PluginStatus.ACTIVE, pageable).getContent();
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getMarketplaceStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalPlugins", pluginRepository.count());
        stats.put("activePlugins", pluginRepository.countByStatus(PluginStatus.ACTIVE));
        stats.put("totalInstallations", pluginInstallationService.getInstallationStats().get("totalInstallations"));
        return stats;
    }
}
