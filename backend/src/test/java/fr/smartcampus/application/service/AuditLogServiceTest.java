package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.AuditLog;
import fr.smartcampus.infrastructure.persistence.repository.AuditLogRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("AuditLogService Tests")
class AuditLogServiceTest {

    @Mock
    private AuditLogRepository auditLogRepository;

    @InjectMocks
    private AuditLogService auditLogService;

    @Test
    @DisplayName("Should log audit entry and return saved entity")
    void log_shouldReturnSavedAuditLog() {
        AuditLog saved = AuditLog.builder()
                .id(1L)
                .action("CREATE")
                .entityName("Departement")
                .entityId(1L)
                .oldValues(null)
                .newValues("{\"nom\":\"Info\"}")
                .performedBy("admin")
                .ipAddress("127.0.0.1")
                .build();

        when(auditLogRepository.save(any(AuditLog.class))).thenReturn(saved);

        AuditLog result = auditLogService.log(
                "CREATE", "Departement", 1L, null, "{\"nom\":\"Info\"}", "admin", "127.0.0.1");

        assertThat(result).isNotNull();
        assertThat(result.getId()).isEqualTo(1L);
        assertThat(result.getAction()).isEqualTo("CREATE");
        assertThat(result.getEntityName()).isEqualTo("Departement");
        verify(auditLogRepository).save(any(AuditLog.class));
    }

    @Test
    @DisplayName("Should return all audit logs as paginated result")
    void getAll_shouldReturnPaginatedResult() {
        AuditLog a1 = AuditLog.builder().id(1L).action("CREATE").build();
        AuditLog a2 = AuditLog.builder().id(2L).action("UPDATE").build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<AuditLog> page = new PageImpl<>(List.of(a1, a2), pageable, 2);

        when(auditLogRepository.findAll(pageable)).thenReturn(page);

        PaginatedResponse<AuditLog> result = auditLogService.getAll(pageable);

        assertThat(result.getContent()).hasSize(2);
        assertThat(result.getTotalElements()).isEqualTo(2);
    }

    @Test
    @DisplayName("Should return audit logs filtered by entity name")
    void getByEntityName_shouldReturnFilteredLogs() {
        AuditLog a1 = AuditLog.builder().id(1L).entityName("Departement").build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<AuditLog> page = new PageImpl<>(List.of(a1), pageable, 1);

        when(auditLogRepository.findByEntityName("Departement", pageable)).thenReturn(page);

        PaginatedResponse<AuditLog> result = auditLogService.getByEntityName("Departement", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getEntityName()).isEqualTo("Departement");
    }

    @Test
    @DisplayName("Should return audit logs filtered by performed by")
    void getByPerformedBy_shouldReturnFilteredLogs() {
        AuditLog a1 = AuditLog.builder().id(1L).performedBy("admin").build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<AuditLog> page = new PageImpl<>(List.of(a1), pageable, 1);

        when(auditLogRepository.findByPerformedBy("admin", pageable)).thenReturn(page);

        PaginatedResponse<AuditLog> result = auditLogService.getByPerformedBy("admin", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getPerformedBy()).isEqualTo("admin");
    }

    @Test
    @DisplayName("Should return audit logs filtered by date range")
    void getByDateRange_shouldReturnFilteredLogs() {
        LocalDateTime start = LocalDateTime.of(2024, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2024, 12, 31, 23, 59);
        AuditLog a1 = AuditLog.builder().id(1L).timestamp(LocalDateTime.of(2024, 6, 15, 10, 0)).build();
        Pageable pageable = PageRequest.of(0, 10);
        Page<AuditLog> page = new PageImpl<>(List.of(a1), pageable, 1);

        when(auditLogRepository.findByTimestampBetween(start, end, pageable)).thenReturn(page);

        PaginatedResponse<AuditLog> result = auditLogService.getByDateRange(start, end, pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getTimestamp()).isBetween(start, end);
    }

    @Test
    @DisplayName("Should return empty result when no logs match date range")
    void getByDateRange_shouldReturnEmptyWhenNoMatch() {
        LocalDateTime start = LocalDateTime.of(2025, 1, 1, 0, 0);
        LocalDateTime end = LocalDateTime.of(2025, 12, 31, 23, 59);
        Pageable pageable = PageRequest.of(0, 10);
        Page<AuditLog> page = new PageImpl<>(List.of(), pageable, 0);

        when(auditLogRepository.findByTimestampBetween(start, end, pageable)).thenReturn(page);

        PaginatedResponse<AuditLog> result = auditLogService.getByDateRange(start, end, pageable);

        assertThat(result.getContent()).isEmpty();
        assertThat(result.getTotalElements()).isEqualTo(0);
    }
}
