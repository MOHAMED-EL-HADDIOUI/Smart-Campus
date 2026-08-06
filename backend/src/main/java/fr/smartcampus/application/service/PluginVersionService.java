package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.PluginVersion;
import fr.smartcampus.infrastructure.persistence.repository.PluginRepository;
import fr.smartcampus.infrastructure.persistence.repository.PluginVersionRepository;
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

@Service
@RequiredArgsConstructor
@Transactional
public class PluginVersionService {

    private final PluginVersionRepository pluginVersionRepository;
    private final PluginRepository pluginRepository;

    public PluginVersion create(PluginVersion pluginVersion) {
        pluginRepository.findById(pluginVersion.getPluginId())
                .orElseThrow(() -> new ResourceNotFoundException("Plugin", pluginVersion.getPluginId()));

        if (pluginVersionRepository.existsByPluginIdAndVersionNumber(
                pluginVersion.getPluginId(), pluginVersion.getVersionNumber())) {
            throw new BadRequestException("La version " + pluginVersion.getVersionNumber() + " existe déjà pour ce plugin");
        }

        if (pluginVersion.getPublishedAt() == null) {
            pluginVersion.setPublishedAt(java.time.Instant.now());
        }
        return pluginVersionRepository.save(pluginVersion);
    }

    @Transactional(readOnly = true)
    public PluginVersion getById(Long id) {
        return pluginVersionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PluginVersion", id));
    }

    @Transactional(readOnly = true)
    public List<PluginVersion> getByPluginId(Long pluginId) {
        pluginRepository.findById(pluginId)
                .orElseThrow(() -> new ResourceNotFoundException("Plugin", pluginId));
        return pluginVersionRepository.findByPluginIdOrderByPublishedAtDesc(pluginId);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<PluginVersion> getByPluginIdPaged(Long pluginId, Pageable pageable) {
        pluginRepository.findById(pluginId)
                .orElseThrow(() -> new ResourceNotFoundException("Plugin", pluginId));
        Page<PluginVersion> page = pluginVersionRepository.findByPluginId(pluginId, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PluginVersion getByPluginIdAndVersion(Long pluginId, String version) {
        return pluginVersionRepository.findByPluginIdAndVersionNumber(pluginId, version)
                .orElseThrow(() -> new ResourceNotFoundException("PluginVersion", "version", version));
    }

    @Transactional(readOnly = true)
    public PluginVersion getLatestVersion(Long pluginId) {
        List<PluginVersion> versions = pluginVersionRepository.findByPluginIdOrderByPublishedAtDesc(pluginId);
        if (versions.isEmpty()) {
            throw new ResourceNotFoundException("PluginVersion", "pluginId", pluginId);
        }
        return versions.get(0);
    }

    public PluginVersion update(Long id, PluginVersion updated) {
        PluginVersion pluginVersion = getById(id);
        if (updated.getChangelog() != null) {
            pluginVersion.setChangelog(updated.getChangelog());
        }
        if (updated.getDownloadUrl() != null) {
            pluginVersion.setDownloadUrl(updated.getDownloadUrl());
        }
        return pluginVersionRepository.save(pluginVersion);
    }

    public void delete(Long id) {
        PluginVersion pluginVersion = getById(id);
        pluginVersion.softDelete();
        pluginVersionRepository.save(pluginVersion);
    }

    public void restore(Long id) {
        PluginVersion pluginVersion = pluginVersionRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("PluginVersion", id));
        pluginVersion.restore();
        pluginVersionRepository.save(pluginVersion);
    }
}
