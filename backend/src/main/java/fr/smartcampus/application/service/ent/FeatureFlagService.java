package fr.smartcampus.application.service.ent;

import fr.smartcampus.domain.entity.ent.FeatureFlag;
import fr.smartcampus.infrastructure.persistence.repository.ent.FeatureFlagRepository;
import fr.smartcampus.shared.exception.BadRequestException;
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
public class FeatureFlagService {

    private final FeatureFlagRepository flagRepository;

    public FeatureFlag createFlag(String key, String name, String description,
                                   String flagType, boolean isEnabled) {
        if (flagRepository.existsByKey(key)) {
            throw new BadRequestException("Feature flag with key '" + key + "' already exists");
        }

        FeatureFlag flag = FeatureFlag.builder()
                .key(key)
                .name(name)
                .description(description)
                .flagType(flagType)
                .isEnabled(isEnabled)
                .build();

        FeatureFlag saved = flagRepository.save(flag);
        log.info("Feature flag created: {} ({})", name, key);
        return saved;
    }

    @Transactional(readOnly = true)
    public FeatureFlag getFlag(String key) {
        return flagRepository.findByKey(key)
                .orElseThrow(() -> new ResourceNotFoundException("FeatureFlag", "key", key));
    }

    @Transactional(readOnly = true)
    public List<FeatureFlag> getAllFlags() {
        return flagRepository.findAll();
    }

    @Transactional(readOnly = true)
    public List<FeatureFlag> getEnabledFlags() {
        return flagRepository.findAllEnabled();
    }

    public FeatureFlag toggleFlag(String key) {
        FeatureFlag flag = getFlag(key);
        flag.setEnabled(!flag.isEnabled());
        return flagRepository.save(flag);
    }

    public FeatureFlag updateFlag(String key, Map<String, Object> updates) {
        FeatureFlag flag = getFlag(key);

        if (updates.containsKey("isEnabled")) {
            flag.setEnabled((Boolean) updates.get("isEnabled"));
        }
        if (updates.containsKey("percentageRollout")) {
            flag.setPercentageRollout((Integer) updates.get("percentageRollout"));
        }
        if (updates.containsKey("description")) {
            flag.setDescription((String) updates.get("description"));
        }

        return flagRepository.save(flag);
    }

    @Transactional(readOnly = true)
    public boolean evaluateFlag(String key, Long tenantId, Long userId) {
        FeatureFlag flag = flagRepository.findByKey(key).orElse(null);
        if (flag == null) return false;

        // Global flag
        if ("global".equals(flag.getFlagType())) {
            return flag.isActive();
        }

        // Tenant flag
        if ("tenant".equals(flag.getFlagType()) && tenantId != null) {
            if (flag.getTenantId() != null && flag.getTenantId().equals(tenantId)) {
                return flag.isActive();
            }
            return false;
        }

        // User flag
        if ("user".equals(flag.getFlagType()) && userId != null) {
            return flag.evaluateForUser(userId);
        }

        return false;
    }

    @Transactional(readOnly = true)
    public Map<String, Boolean> evaluateAllFlags(Long tenantId, Long userId) {
        List<FeatureFlag> flags = flagRepository.findAllEnabled();
        Map<String, Boolean> results = new java.util.HashMap<>();

        for (FeatureFlag flag : flags) {
            boolean enabled = evaluateFlag(flag.getKey(), tenantId, userId);
            results.put(flag.getKey(), enabled);
        }

        return results;
    }

    public void deleteFlag(String key) {
        FeatureFlag flag = getFlag(key);
        flagRepository.delete(flag);
        log.info("Feature flag deleted: {}", key);
    }
}
