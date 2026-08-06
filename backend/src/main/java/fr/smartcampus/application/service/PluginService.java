package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Plugin;
import fr.smartcampus.infrastructure.persistence.repository.PluginRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.PluginStatus;
import fr.smartcampus.shared.enums.PluginType;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class PluginService {

    private final PluginRepository pluginRepository;

    public Plugin create(Plugin plugin) {
        if (pluginRepository.existsByName(plugin.getName())) {
            throw new BadRequestException("Un plugin avec le nom '" + plugin.getName() + "' existe déjà");
        }
        if (plugin.getStatus() == null) {
            plugin.setStatus(PluginStatus.PENDING);
        }
        if (plugin.getInstallCount() == null) {
            plugin.setInstallCount(0L);
        }
        if (plugin.getRating() == null) {
            plugin.setRating(0.0);
        }
        return pluginRepository.save(plugin);
    }

    @Transactional(readOnly = true)
    public Plugin getById(Long id) {
        return pluginRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plugin", id));
    }

    @Transactional(readOnly = true)
    public Plugin getByName(String name) {
        return pluginRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Plugin", "name", name));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Plugin> getAll(Pageable pageable) {
        Page<Plugin> page = pluginRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Plugin> getByStatus(PluginStatus status, Pageable pageable) {
        Page<Plugin> page = pluginRepository.findByStatus(status, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Plugin> getByType(PluginType type, Pageable pageable) {
        Page<Plugin> page = pluginRepository.findByType(type, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Plugin> getByStatusAndType(PluginStatus status, PluginType type, Pageable pageable) {
        Page<Plugin> page = pluginRepository.findByStatusAndType(status, type, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Plugin> search(String query, Pageable pageable) {
        Page<Plugin> page = pluginRepository.searchByQuery(query, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Plugin> searchActive(String query, Pageable pageable) {
        Page<Plugin> page = pluginRepository.searchActiveByName(query, pageable);
        return PaginatedResponse.of(page);
    }

    public Plugin update(Long id, Plugin updated) {
        Plugin plugin = getById(id);
        if (updated.getName() != null && !updated.getName().equals(plugin.getName())) {
            if (pluginRepository.existsByName(updated.getName())) {
                throw new BadRequestException("Un plugin avec le nom '" + updated.getName() + "' existe déjà");
            }
            plugin.setName(updated.getName());
        }
        if (updated.getVersionNumber() != null) {
            plugin.setVersionNumber(updated.getVersionNumber());
        }
        if (updated.getDescription() != null) {
            plugin.setDescription(updated.getDescription());
        }
        if (updated.getAuthor() != null) {
            plugin.setAuthor(updated.getAuthor());
        }
        if (updated.getType() != null) {
            plugin.setType(updated.getType());
        }
        if (updated.getConfig() != null) {
            plugin.setConfig(updated.getConfig());
        }
        if (updated.getPermissions() != null) {
            plugin.setPermissions(updated.getPermissions());
        }
        if (updated.getManifest() != null) {
            plugin.setManifest(updated.getManifest());
        }
        if (updated.getDownloadUrl() != null) {
            plugin.setDownloadUrl(updated.getDownloadUrl());
        }
        return pluginRepository.save(plugin);
    }

    public Plugin updateStatus(Long id, PluginStatus status) {
        Plugin plugin = getById(id);
        plugin.setStatus(status);
        return pluginRepository.save(plugin);
    }

    public Plugin updateRating(Long id, Double rating) {
        Plugin plugin = getById(id);
        plugin.setRating(rating);
        return pluginRepository.save(plugin);
    }

    public Plugin incrementInstallCount(Long id) {
        Plugin plugin = getById(id);
        plugin.setInstallCount(plugin.getInstallCount() + 1);
        return pluginRepository.save(plugin);
    }

    public void delete(Long id) {
        Plugin plugin = getById(id);
        plugin.softDelete();
        pluginRepository.save(plugin);
    }

    public void restore(Long id) {
        Plugin plugin = pluginRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Plugin", id));
        plugin.restore();
        pluginRepository.save(plugin);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getPluginStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalPlugins", pluginRepository.count());
        stats.put("activePlugins", pluginRepository.countByStatus(PluginStatus.ACTIVE));
        stats.put("inactivePlugins", pluginRepository.countByStatus(PluginStatus.INACTIVE));
        stats.put("pendingPlugins", pluginRepository.countByStatus(PluginStatus.PENDING));
        stats.put("rejectedPlugins", pluginRepository.countByStatus(PluginStatus.REJECTED));
        stats.put("extensionPlugins", pluginRepository.countByType(PluginType.EXTENSION));
        stats.put("themePlugins", pluginRepository.countByType(PluginType.THEME));
        stats.put("workflowPlugins", pluginRepository.countByType(PluginType.WORKFLOW));
        stats.put("widgetPlugins", pluginRepository.countByType(PluginType.WIDGET));
        stats.put("integrationPlugins", pluginRepository.countByType(PluginType.INTEGRATION));
        return stats;
    }
}
