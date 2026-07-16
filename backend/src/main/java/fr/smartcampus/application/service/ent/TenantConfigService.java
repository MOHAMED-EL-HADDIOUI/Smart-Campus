package fr.smartcampus.application.service.ent;

import fr.smartcampus.domain.entity.ent.TenantConfig;
import fr.smartcampus.infrastructure.persistence.repository.ent.TenantConfigRepository;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Slf4j
@Transactional
public class TenantConfigService {

    private final TenantConfigRepository configRepository;

    public TenantConfig setConfig(Long organizationId, String key, Map<String, Object> value, Long userId) {
        TenantConfig config = configRepository.findByOrganizationIdAndConfigKey(organizationId, key)
                .orElse(TenantConfig.builder()
                        .organizationId(organizationId)
                        .configKey(key)
                        .configValue(value)
                        .createdBy(userId)
                        .build());

        config.setConfigValue(value);
        config.incrementVersion();

        return configRepository.save(config);
    }

    @Transactional(readOnly = true)
    public TenantConfig getConfig(Long organizationId, String key) {
        return configRepository.findByOrganizationIdAndConfigKey(organizationId, key)
                .orElseThrow(() -> new ResourceNotFoundException("Config", "key", key));
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getConfigValue(Long organizationId, String key) {
        TenantConfig config = getConfig(organizationId, key);
        return config.getConfigValue();
    }

    @Transactional(readOnly = true)
    public List<TenantConfig> getAllConfig(Long organizationId) {
        return configRepository.findByOrganizationId(organizationId);
    }

    @Transactional(readOnly = true)
    public List<TenantConfig> getNonSensitiveConfig(Long organizationId) {
        return configRepository.findNonSensitiveByOrganization(organizationId);
    }

    public void deleteConfig(Long organizationId, String key) {
        TenantConfig config = getConfig(organizationId, key);
        configRepository.delete(config);
        log.info("Config {} deleted for organization {}", key, organizationId);
    }

    public void importConfig(Long organizationId, Map<String, Map<String, Object>> configs, Long userId) {
        for (Map.Entry<String, Map<String, Object>> entry : configs.entrySet()) {
            setConfig(organizationId, entry.getKey(), entry.getValue(), userId);
        }
        log.info("Imported {} config entries for organization {}", configs.size(), organizationId);
    }

    @Transactional(readOnly = true)
    public Map<String, Map<String, Object>> exportConfig(Long organizationId) {
        List<TenantConfig> configs = configRepository.findByOrganizationId(organizationId);
        Map<String, Map<String, Object>> exported = new java.util.HashMap<>();

        for (TenantConfig config : configs) {
            exported.put(config.getConfigKey(), config.getConfigValue());
        }

        return exported;
    }
}
