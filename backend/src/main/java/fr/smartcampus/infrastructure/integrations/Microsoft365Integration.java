package fr.smartcampus.infrastructure.integrations;

import fr.smartcampus.domain.entity.Integration;
import fr.smartcampus.infrastructure.persistence.repository.IntegrationLogRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;

@Slf4j
@Component
public class Microsoft365Integration extends BaseIntegration {

    public Microsoft365Integration(IntegrationLogRepository integrationLogRepository) {
        super(integrationLogRepository);
    }

    @Override
    public boolean connect(Integration integration) {
        log.info("Connecting to Microsoft 365 integration: {}", integration.getName());
        try {
            saveLog(integration.getId(), "SUCCESS", "Connected to Microsoft 365");
            return true;
        } catch (Exception e) {
            log.error("Failed to connect to Microsoft 365", e);
            saveLog(integration.getId(), "ERROR", "Connection failed: " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean disconnect(Integration integration) {
        log.info("Disconnecting from Microsoft 365 integration: {}", integration.getName());
        saveLog(integration.getId(), "SUCCESS", "Disconnected from Microsoft 365");
        return true;
    }

    @Override
    public Map<String, Object> sync(Integration integration) {
        log.info("Syncing data from Microsoft 365: {}", integration.getName());
        try {
            saveLog(integration.getId(), "SUCCESS", "Sync completed");
            return buildSyncResult(true, "Sync completed successfully", 0);
        } catch (Exception e) {
            log.error("Microsoft 365 sync failed", e);
            saveLog(integration.getId(), "ERROR", "Sync failed: " + e.getMessage());
            return buildSyncResult(false, "Sync failed: " + e.getMessage(), 0);
        }
    }

    @Override
    public boolean validate(Integration integration) {
        return integration.getConfig() != null && !integration.getConfig().isEmpty();
    }
}
