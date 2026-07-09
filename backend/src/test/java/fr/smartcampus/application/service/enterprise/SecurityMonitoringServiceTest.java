package fr.smartcampus.application.service.enterprise;

import fr.smartcampus.application.service.SecurityMonitoringService;
import fr.smartcampus.domain.entity.SecurityEvent;
import fr.smartcampus.infrastructure.persistence.repository.SecurityEventRepository;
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
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("SecurityMonitoringService Tests")
class SecurityMonitoringServiceTest {

    @Mock
    private SecurityEventRepository securityEventRepository;

    @InjectMocks
    private SecurityMonitoringService securityMonitoringService;

    private SecurityEvent createSampleEvent() {
        return SecurityEvent.builder()
                .id(1L)
                .eventType("FAILED_LOGIN")
                .details("Invalid password")
                .ipAddress("192.168.1.100")
                .username("admin")
                .timestamp(LocalDateTime.now())
                .severity("INFO")
                .build();
    }

    @Test
    @DisplayName("Should log security event")
    void logSecurityEvent_shouldReturnSavedEvent() {
        when(securityEventRepository.save(any(SecurityEvent.class))).thenAnswer(inv -> {
            SecurityEvent event = inv.getArgument(0);
            event.setId(1L);
            return event;
        });

        SecurityEvent result = securityMonitoringService.logSecurityEvent(
                "FAILED_LOGIN", "Invalid password", "192.168.1.100", "admin");

        assertThat(result).isNotNull();
        assertThat(result.getEventType()).isEqualTo("FAILED_LOGIN");
        assertThat(result.getDetails()).isEqualTo("Invalid password");
        assertThat(result.getIpAddress()).isEqualTo("192.168.1.100");
        assertThat(result.getUsername()).isEqualTo("admin");
        verify(securityEventRepository).save(any(SecurityEvent.class));
    }

    @Test
    @DisplayName("Should get security events with pagination")
    void getSecurityEvents_shouldReturnPaginatedEvents() {
        Pageable pageable = PageRequest.of(0, 10);
        SecurityEvent event = createSampleEvent();
        Page<SecurityEvent> page = new PageImpl<>(List.of(event), pageable, 1);

        when(securityEventRepository.findAllByOrderByTimestampDesc(pageable)).thenReturn(page);

        PaginatedResponse<SecurityEvent> result = securityMonitoringService.getSecurityEvents(pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getTotalElements()).isEqualTo(1);
    }

    @Test
    @DisplayName("Should get security events by type")
    void getSecurityEventsByType_shouldReturnFilteredEvents() {
        Pageable pageable = PageRequest.of(0, 10);
        SecurityEvent event = createSampleEvent();
        Page<SecurityEvent> page = new PageImpl<>(List.of(event), pageable, 1);

        when(securityEventRepository.findByEventTypeOrderByTimestampDesc("FAILED_LOGIN", pageable)).thenReturn(page);

        PaginatedResponse<SecurityEvent> result = securityMonitoringService.getSecurityEventsByType("FAILED_LOGIN", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getEventType()).isEqualTo("FAILED_LOGIN");
    }

    @Test
    @DisplayName("Should get security events by username")
    void getSecurityEventsByUsername_shouldReturnFilteredEvents() {
        Pageable pageable = PageRequest.of(0, 10);
        SecurityEvent event = createSampleEvent();
        Page<SecurityEvent> page = new PageImpl<>(List.of(event), pageable, 1);

        when(securityEventRepository.findByUsernameOrderByTimestampDesc("admin", pageable)).thenReturn(page);

        PaginatedResponse<SecurityEvent> result = securityMonitoringService.getSecurityEventsByUsername("admin", pageable);

        assertThat(result.getContent()).hasSize(1);
        assertThat(result.getContent().get(0).getUsername()).isEqualTo("admin");
    }

    @Test
    @DisplayName("Should count failed login attempts")
    void getFailedLoginAttempts_shouldReturnCount() {
        when(securityEventRepository.countByEventTypeAndUsernameSince(
                eq("FAILED_LOGIN"), eq("admin"), any(LocalDateTime.class)))
                .thenReturn(3L);

        long result = securityMonitoringService.getFailedLoginAttempts("admin");

        assertThat(result).isEqualTo(3L);
    }

    @Test
    @DisplayName("Should check suspicious activity - not suspicious")
    void checkSuspiciousActivity_shouldReturnNotSuspicious() {
        SecurityEvent event = createSampleEvent();
        when(securityEventRepository.findSuspiciousActivity(eq("admin"), any(LocalDateTime.class)))
                .thenReturn(List.of(event));
        when(securityEventRepository.countByEventTypeAndUsernameSince(
                eq("FAILED_LOGIN"), eq("admin"), any(LocalDateTime.class)))
                .thenReturn(2L);

        Map<String, Object> result = securityMonitoringService.checkSuspiciousActivity("admin");

        assertThat(result.get("username")).isEqualTo("admin");
        assertThat(result.get("failedLoginAttempts")).isEqualTo(2L);
        assertThat(result.get("isSuspicious")).isEqualTo(false);
        assertThat(result.get("recentEvents")).isEqualTo(1);
        assertThat(result).containsKey("events");
    }

    @Test
    @DisplayName("Should check suspicious activity - suspicious (>=5 failed logins)")
    void checkSuspiciousActivity_shouldReturnSuspicious() {
        when(securityEventRepository.findSuspiciousActivity(eq("admin"), any(LocalDateTime.class)))
                .thenReturn(List.of());
        when(securityEventRepository.countByEventTypeAndUsernameSince(
                eq("FAILED_LOGIN"), eq("admin"), any(LocalDateTime.class)))
                .thenReturn(7L);

        Map<String, Object> result = securityMonitoringService.checkSuspiciousActivity("admin");

        assertThat(result.get("failedLoginAttempts")).isEqualTo(7L);
        assertThat(result.get("isSuspicious")).isEqualTo(true);
    }

    @Test
    @DisplayName("Should handle zero failed login attempts")
    void checkSuspiciousActivity_shouldHandleZeroAttempts() {
        when(securityEventRepository.findSuspiciousActivity(eq("user"), any(LocalDateTime.class)))
                .thenReturn(List.of());
        when(securityEventRepository.countByEventTypeAndUsernameSince(
                eq("FAILED_LOGIN"), eq("user"), any(LocalDateTime.class)))
                .thenReturn(0L);

        Map<String, Object> result = securityMonitoringService.checkSuspiciousActivity("user");

        assertThat(result.get("isSuspicious")).isEqualTo(false);
        assertThat(result.get("failedLoginAttempts")).isEqualTo(0L);
    }
}
