package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Plugin;
import fr.smartcampus.domain.entity.PluginInstallation;
import fr.smartcampus.infrastructure.persistence.repository.PluginInstallationRepository;
import fr.smartcampus.infrastructure.persistence.repository.PluginRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

@Service
@RequiredArgsConstructor
@Transactional
public class PluginInstallationService {

    private final PluginInstallationRepository pluginInstallationRepository;
    private final PluginRepository pluginRepository;

    public PluginInstallation install(PluginInstallation installation) {
        Plugin plugin = pluginRepository.findById(installation.getPluginId())
                .orElseThrow(() -> new ResourceNotFoundException("Plugin", installation.getPluginId()));

        if (plugin.getStatus().toString().equals("REJECTED")) {
            throw new BadRequestException("Cannot install a rejected plugin");
        }

        if (pluginInstallationRepository.existsByPluginIdAndTenantId(
                installation.getPluginId(), installation.getTenantId())) {
            throw new BadRequestException("Ce plugin est déjà installé pour ce tenant");
        }

        if (installation.getInstalledAt() == null) {
            installation.setInstalledAt(LocalDateTime.now());
        }
        if (!installation.isEnabled()) {
            installation.setEnabled(true);
        }

        plugin.setInstallCount(plugin.getInstallCount() + 1);
        pluginRepository.save(plugin);

        return pluginInstallationRepository.save(installation);
    }

    @Transactional(readOnly = true)
    public PluginInstallation getById(Long id) {
        return pluginInstallationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PluginInstallation", id));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<PluginInstallation> getAll(Pageable pageable) {
        Page<PluginInstallation> page = pluginInstallationRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<PluginInstallation> getByTenantId(Long tenantId, Pageable pageable) {
        Page<PluginInstallation> page = pluginInstallationRepository.findByTenantId(tenantId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public List<PluginInstallation> getByTenantId(Long tenantId) {
        return pluginInstallationRepository.findByTenantId(tenantId);
    }

    @Transactional(readOnly = true)
    public PluginInstallation getByPluginIdAndTenantId(Long pluginId, Long tenantId) {
        return pluginInstallationRepository.findByPluginIdAndTenantId(pluginId, tenantId)
                .orElseThrow(() -> new ResourceNotFoundException("PluginInstallation",
                        "pluginId=" + pluginId + ", tenantId=" + tenantId));
    }

    @Transactional(readOnly = true)
    public List<PluginInstallation> getActiveInstallations(Long tenantId) {
        return pluginInstallationRepository.findActiveInstallationsByTenantId(tenantId);
    }

    public PluginInstallation toggleEnabled(Long id) {
        PluginInstallation installation = getById(id);
        installation.setEnabled(!installation.isEnabled());
        return pluginInstallationRepository.save(installation);
    }

    public PluginInstallation updateConfig(Long id, String config) {
        PluginInstallation installation = getById(id);
        installation.setConfig(config);
        return pluginInstallationRepository.save(installation);
    }

    public void uninstall(Long id) {
        PluginInstallation installation = getById(id);
        installation.softDelete();
        pluginInstallationRepository.save(installation);
    }

    public void restore(Long id) {
        PluginInstallation installation = pluginInstallationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PluginInstallation", id));
        installation.restore();
        pluginInstallationRepository.save(installation);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getInstallationStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalInstallations", pluginInstallationRepository.count());
        return stats;
    }
}
