package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AuditLog;
import fr.smartcampus.infrastructure.persistence.repository.AuditLogRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

@Service
@RequiredArgsConstructor
@Transactional
public class AuditLogService {

    private final AuditLogRepository auditLogRepository;

    public AuditLog log(String action, String entityName, Long entityId,
                        String oldValues, String newValues,
                        String performedBy, String ipAddress) {
        AuditLog auditLog = AuditLog.builder()
                .action(action)
                .entityName(entityName)
                .entityId(entityId)
                .oldValues(oldValues)
                .newValues(newValues)
                .performedBy(performedBy)
                .ipAddress(ipAddress)
                .build();
        return auditLogRepository.save(auditLog);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AuditLog> getAll(Pageable pageable) {
        Page<AuditLog> page = auditLogRepository.findAll(pageable);
        return toPaginatedResponse(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AuditLog> getByEntityName(String entityName, Pageable pageable) {
        Page<AuditLog> page = auditLogRepository.findByEntityName(entityName, pageable);
        return toPaginatedResponse(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AuditLog> getByPerformedBy(String performedBy, Pageable pageable) {
        Page<AuditLog> page = auditLogRepository.findByPerformedBy(performedBy, pageable);
        return toPaginatedResponse(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<AuditLog> getByDateRange(LocalDateTime start, LocalDateTime end, Pageable pageable) {
        Page<AuditLog> page = auditLogRepository.findByTimestampBetween(start, end, pageable);
        return toPaginatedResponse(page);
    }

    private PaginatedResponse<AuditLog> toPaginatedResponse(Page<AuditLog> page) {
        return PaginatedResponse.of(page);
    }
}
