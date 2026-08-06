package fr.smartcampus.application.service.mkt;

import fr.smartcampus.domain.entity.mkt.Plugin;
import fr.smartcampus.domain.entity.mkt.PluginInstallation;
import fr.smartcampus.infrastructure.persistence.repository.mkt.MktPluginInstallationRepository;
import fr.smartcampus.infrastructure.persistence.repository.mkt.MktPluginRepository;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class InstallationService {

    private final MktPluginInstallationRepository installationRepository;
    private final MktPluginRepository pluginRepository;

    public PluginInstallation installPlugin(Long organizationId, Long pluginId) {
        // Check if already installed
        PluginInstallation existing = installationRepository
                .findByOrganizationIdAndPluginId(organizationId, pluginId).orElse(null);
        if (existing != null && existing.isActive()) {
            throw new BadRequestException("Plugin already installed");
        }

        // Get plugin
        Plugin plugin = pluginRepository.findById(pluginId)
                .orElseThrow(() -> new ResourceNotFoundException("Plugin", pluginId));

        if (!plugin.isPublished()) {
            throw new BadRequestException("Plugin is not available for installation");
        }

        // Create installation
        PluginInstallation installation = PluginInstallation.builder()
                .organizationId(organizationId)
                .pluginId(pluginId)
                .status(PluginInstallation.STATUS_PENDING)
                .build();

        PluginInstallation saved = installationRepository.save(installation);

        // Simulate installation
        try {
            saved.install();
            installationRepository.save(saved);
            plugin.incrementInstalls();
            pluginRepository.save(plugin);
            log.info("Plugin {} installed for organization {}", plugin.getSlug(), organizationId);
        } catch (Exception e) {
            saved.setStatus(PluginInstallation.STATUS_ERROR);
            installationRepository.save(saved);
            throw new BadRequestException("Installation failed: " + e.getMessage());
        }

        return saved;
    }

    @Transactional(readOnly = true)
    public PluginInstallation getInstallation(Long id) {
        return installationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Installation", id));
    }

    @Transactional(readOnly = true)
    public PluginInstallation getInstallationByOrgAndPlugin(Long organizationId, Long pluginId) {
        return installationRepository.findByOrganizationIdAndPluginId(organizationId, pluginId)
                .orElseThrow(() -> new ResourceNotFoundException("Installation"));
    }

    @Transactional(readOnly = true)
    public List<PluginInstallation> getInstallations(Long organizationId) {
        return installationRepository.findByOrganizationId(organizationId);
    }

    @Transactional(readOnly = true)
    public List<PluginInstallation> getActiveInstallations(Long organizationId) {
        return installationRepository.findActiveByOrganization(organizationId);
    }

    public PluginInstallation updatePlugin(Long organizationId, Long pluginId) {
        PluginInstallation installation = getInstallationByOrgAndPlugin(organizationId, pluginId);
        installation.update();
        installationRepository.save(installation);
        log.info("Plugin {} update initiated for organization {}", pluginId, organizationId);
        return installation;
    }

    public void uninstallPlugin(Long organizationId, Long pluginId) {
        PluginInstallation installation = getInstallationByOrgAndPlugin(organizationId, pluginId);
        installation.uninstall();
        installationRepository.save(installation);
        log.info("Plugin {} uninstalled from organization {}", pluginId, organizationId);
    }

    public PluginInstallation updateConfig(Long organizationId, Long pluginId, Map<String, Object> config) {
        PluginInstallation installation = getInstallationByOrgAndPlugin(organizationId, pluginId);
        installation.setConfig(config);
        return installationRepository.save(installation);
    }

    @Transactional(readOnly = true)
    public long getActiveInstallationCount(Long organizationId) {
        return installationRepository.countActiveByOrganization(organizationId);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getInstallationStats(Long organizationId) {
        long active = installationRepository.countActiveByOrganization(organizationId);
        long total = installationRepository.findByOrganizationId(organizationId).size();

        return Map.of(
                "active", active,
                "total", total
        );
    }
}
