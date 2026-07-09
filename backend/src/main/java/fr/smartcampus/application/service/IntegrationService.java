package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Integration;
import fr.smartcampus.domain.entity.IntegrationLog;
import fr.smartcampus.infrastructure.integrations.BaseIntegration;
import fr.smartcampus.infrastructure.integrations.GoogleWorkspaceIntegration;
import fr.smartcampus.infrastructure.integrations.LDAPIntegration;
import fr.smartcampus.infrastructure.integrations.Microsoft365Integration;
import fr.smartcampus.infrastructure.integrations.MoodleIntegration;
import fr.smartcampus.infrastructure.integrations.StripeIntegration;
import fr.smartcampus.infrastructure.persistence.repository.IntegrationLogRepository;
import fr.smartcampus.infrastructure.persistence.repository.IntegrationRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.enums.IntegrationStatus;
import fr.smartcampus.shared.enums.IntegrationType;
import fr.smartcampus.shared.exception.BadRequestException;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional
public class IntegrationService {

    private final IntegrationRepository integrationRepository;
    private final IntegrationLogRepository integrationLogRepository;
    private final Microsoft365Integration microsoft365Integration;
    private final GoogleWorkspaceIntegration googleWorkspaceIntegration;
    private final MoodleIntegration moodleIntegration;
    private final LDAPIntegration ldapIntegration;
    private final StripeIntegration stripeIntegration;

    public Integration create(Integration integration) {
        if (integrationRepository.existsByName(integration.getName())) {
            throw new BadRequestException("An integration with name '" + integration.getName() + "' already exists");
        }
        if (integration.getStatus() == null) {
            integration.setStatus(IntegrationStatus.PENDING);
        }
        return integrationRepository.save(integration);
    }

    @Transactional(readOnly = true)
    public Integration getById(Long id) {
        return integrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Integration", id));
    }

    @Transactional(readOnly = true)
    public Integration getByName(String name) {
        return integrationRepository.findByName(name)
                .orElseThrow(() -> new ResourceNotFoundException("Integration", "name", name));
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Integration> getAll(Pageable pageable) {
        Page<Integration> page = integrationRepository.findAll(pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Integration> getByStatus(IntegrationStatus status, Pageable pageable) {
        Page<Integration> page = integrationRepository.findByStatus(status, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Integration> getByType(IntegrationType type, Pageable pageable) {
        Page<Integration> page = integrationRepository.findByType(type, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<Integration> search(String query, Pageable pageable) {
        Page<Integration> page = integrationRepository.searchByQuery(query, pageable);
        return PaginatedResponse.of(page);
    }

    public Integration update(Long id, Integration updated) {
        Integration integration = getById(id);
        if (updated.getName() != null && !updated.getName().equals(integration.getName())) {
            if (integrationRepository.existsByName(updated.getName())) {
                throw new BadRequestException("An integration with name '" + updated.getName() + "' already exists");
            }
            integration.setName(updated.getName());
        }
        if (updated.getType() != null) {
            integration.setType(updated.getType());
        }
        if (updated.getStatus() != null) {
            integration.setStatus(updated.getStatus());
        }
        if (updated.getConfig() != null) {
            integration.setConfig(updated.getConfig());
        }
        if (updated.getSyncFrequency() != null) {
            integration.setSyncFrequency(updated.getSyncFrequency());
        }
        return integrationRepository.save(integration);
    }

    public void delete(Long id) {
        Integration integration = getById(id);
        integration.softDelete();
        integrationRepository.save(integration);
    }

    public void restore(Long id) {
        Integration integration = integrationRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Integration", id));
        integration.restore();
        integrationRepository.save(integration);
    }

    public Map<String, Object> syncData(Long id) {
        Integration integration = getById(id);
        BaseIntegration handler = getIntegrationHandler(integration.getType());
        if (handler == null) {
            throw new BadRequestException("No handler available for integration type: " + integration.getType());
        }

        integration.setStatus(IntegrationStatus.SYNCING);
        integrationRepository.save(integration);

        try {
            Map<String, Object> result = handler.sync(integration);
            integration.setLastSyncAt(LocalDateTime.now());
            integration.setStatus(IntegrationStatus.ACTIVE);
            integrationRepository.save(integration);
            return result;
        } catch (Exception e) {
            integration.setStatus(IntegrationStatus.ERROR);
            integrationRepository.save(integration);
            throw new BadRequestException("Sync failed: " + e.getMessage());
        }
    }

    public Map<String, Object> testConnection(Long id) {
        Integration integration = getById(id);
        BaseIntegration handler = getIntegrationHandler(integration.getType());
        if (handler == null) {
            throw new BadRequestException("No handler available for integration type: " + integration.getType());
        }

        boolean connected = handler.connect(integration);
        Map<String, Object> result = new HashMap<>();
        result.put("success", connected);
        result.put("integrationId", integration.getId());
        result.put("integrationType", integration.getType().name());
        result.put("timestamp", LocalDateTime.now().toString());

        if (connected) {
            handler.disconnect(integration);
        }

        return result;
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<IntegrationLog> getIntegrationLogs(Long integrationId, Pageable pageable) {
        getById(integrationId);
        Page<IntegrationLog> page = integrationLogRepository.findByIntegrationIdOrderByTimestampDesc(integrationId, pageable);
        return PaginatedResponse.of(page);
    }

    public void handleWebhooks(String integrationType, Map<String, Object> payload) {
        log.info("Handling webhook for integration type: {}", integrationType);
        IntegrationType type = IntegrationType.valueOf(integrationType);
        BaseIntegration handler = getIntegrationHandler(type);
        if (handler == null) {
            throw new BadRequestException("No handler available for integration type: " + integrationType);
        }
        log.info("Webhook processed for integration type: {}", integrationType);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> getIntegrationStats() {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalIntegrations", integrationRepository.count());
        stats.put("activeIntegrations", integrationRepository.countByStatus(IntegrationStatus.ACTIVE));
        stats.put("inactiveIntegrations", integrationRepository.countByStatus(IntegrationStatus.INACTIVE));
        stats.put("errorIntegrations", integrationRepository.countByStatus(IntegrationStatus.ERROR));
        stats.put("pendingIntegrations", integrationRepository.countByStatus(IntegrationStatus.PENDING));
        return stats;
    }

    private BaseIntegration getIntegrationHandler(IntegrationType type) {
        return switch (type) {
            case MICROSOFT_365, TEAMS -> microsoft365Integration;
            case GOOGLE_WORKSPACE -> googleWorkspaceIntegration;
            case MOODLE, CANVAS, BLACKBOARD -> moodleIntegration;
            case LDAP, ACTIVE_DIRECTORY, KEYCLOAK -> ldapIntegration;
            case STRIPE, PAYPAL -> stripeIntegration;
            default -> null;
        };
    }
}
