package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.SecurityEvent;
import fr.smartcampus.infrastructure.persistence.repository.SecurityEventRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional
public class SecurityMonitoringService {

    private static final int MAX_FAILED_LOGIN_THRESHOLD = 5;
    private static final int SUSPICIOUS_WINDOW_HOURS = 24;

    private final SecurityEventRepository securityEventRepository;

    public SecurityEvent logSecurityEvent(String eventType, String details,
                                          String ipAddress, String username) {
        SecurityEvent event = SecurityEvent.builder()
                .eventType(eventType)
                .details(details)
                .ipAddress(ipAddress)
                .username(username)
                .build();
        return securityEventRepository.save(event);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<SecurityEvent> getSecurityEvents(Pageable pageable) {
        Page<SecurityEvent> page = securityEventRepository.findAllByOrderByTimestampDesc(pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<SecurityEvent> getSecurityEventsByType(String eventType, Pageable pageable) {
        Page<SecurityEvent> page = securityEventRepository.findByEventTypeOrderByTimestampDesc(eventType, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public PaginatedResponse<SecurityEvent> getSecurityEventsByUsername(String username, Pageable pageable) {
        Page<SecurityEvent> page = securityEventRepository.findByUsernameOrderByTimestampDesc(username, pageable);
        return PaginatedResponse.of(page);
    }

    @Transactional(readOnly = true)
    public long getFailedLoginAttempts(String username) {
        LocalDateTime since = LocalDateTime.now().minusHours(SUSPICIOUS_WINDOW_HOURS);
        return securityEventRepository.countByEventTypeAndUsernameSince("FAILED_LOGIN", username, since);
    }

    @Transactional(readOnly = true)
    public Map<String, Object> checkSuspiciousActivity(String username) {
        LocalDateTime since = LocalDateTime.now().minusHours(SUSPICIOUS_WINDOW_HOURS);
        List<SecurityEvent> suspiciousEvents = securityEventRepository.findSuspiciousActivity(username, since);
        long failedLogins = securityEventRepository.countByEventTypeAndUsernameSince("FAILED_LOGIN", username, since);

        Map<String, Object> result = new HashMap<>();
        result.put("username", username);
        result.put("windowHours", SUSPICIOUS_WINDOW_HOURS);
        result.put("failedLoginAttempts", failedLogins);
        result.put("isSuspicious", failedLogins >= MAX_FAILED_LOGIN_THRESHOLD);
        result.put("recentEvents", suspiciousEvents.size());
        result.put("events", suspiciousEvents);
        return result;
    }
}
