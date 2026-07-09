package fr.smartcampus.infrastructure.integrations;

import fr.smartcampus.domain.entity.Integration;
import fr.smartcampus.domain.entity.IntegrationLog;
import fr.smartcampus.infrastructure.persistence.repository.IntegrationLogRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.time.LocalDateTime;
import java.util.Map;

@Slf4j
@RequiredArgsConstructor
public abstract class BaseIntegration {

    protected final IntegrationLogRepository integrationLogRepository;

    public abstract boolean connect(Integration integration);

    public abstract boolean disconnect(Integration integration);

    public abstract Map<String, Object> sync(Integration integration);

    public abstract boolean validate(Integration integration);

    protected void saveLog(Long integrationId, String status, String message) {
        IntegrationLog integrationLog = IntegrationLog.builder()
                .integrationId(integrationId)
                .status(status)
                .message(message)
                .timestamp(LocalDateTime.now())
                .build();
        integrationLogRepository.save(integrationLog);
    }

    protected Map<String, Object> buildSyncResult(boolean success, String message, int recordsProcessed) {
        return Map.of(
                "success", success,
                "message", message,
                "recordsProcessed", recordsProcessed,
                "timestamp", LocalDateTime.now().toString()
        );
    }
}
