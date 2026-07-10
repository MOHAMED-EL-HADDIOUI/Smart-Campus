package fr.smartcampus.application.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.ConcurrentHashMap;

@Service
@RequiredArgsConstructor
@Slf4j
public class AlertService {

    private final MetricsService metricsService;
    private final ObservabilityService observabilityService;
    private final MeterRegistry meterRegistry;

    private final ConcurrentHashMap<String, Alert> activeAlerts = new ConcurrentHashMap<>();
    private final List<AlertHistory> alertHistory = Collections.synchronizedList(new ArrayList<>());

    private static final double ERROR_RATE_THRESHOLD = 5.0;
    private static final double RESPONSE_TIME_THRESHOLD_MS = 500;
    private static final int MAX_ACTIVE_ALERTS = 100;

    public enum AlertSeverity { INFO, WARNING, CRITICAL }
    public enum AlertStatus { FIRING, RESOLVED, PENDING }

    public record Alert(
            String id,
            String name,
            AlertSeverity severity,
            AlertStatus status,
            String message,
            Map<String, Object> labels,
            LocalDateTime firedAt,
            LocalDateTime resolvedAt
    ) {}

    public record AlertHistory(
            String alertId,
            AlertStatus status,
            LocalDateTime timestamp,
            String message
    ) {}

    @Scheduled(fixedRate = 60000)
    public void evaluateAlertRules() {
        checkErrorRate();
        checkResponseTime();
        checkSystemHealth();
    }

    private void checkErrorRate() {
        double errorRate = metricsService.getErrorRate();
        String alertId = "error_rate_high";

        if (errorRate > ERROR_RATE_THRESHOLD) {
            fireAlert(alertId, "HighErrorRate", AlertSeverity.CRITICAL,
                    "Error rate is " + String.format("%.2f%%", errorRate),
                    Map.of("errorRate", errorRate, "threshold", ERROR_RATE_THRESHOLD));
        } else {
            resolveAlert(alertId);
        }
    }

    private void checkResponseTime() {
        double avgResponseTime = metricsService.getAverageResponseTime();
        String alertId = "response_time_high";

        if (avgResponseTime > RESPONSE_TIME_THRESHOLD_MS) {
            fireAlert(alertId, "HighResponseTime", AlertSeverity.WARNING,
                    "Average response time is " + String.format("%.0fms", avgResponseTime),
                    Map.of("responseTimeMs", avgResponseTime, "threshold", RESPONSE_TIME_THRESHOLD_MS));
        } else {
            resolveAlert(alertId);
        }
    }

    private void checkSystemHealth() {
        Map<String, Object> health = metricsService.getSystemHealth();
        @SuppressWarnings("unchecked")
        Map<String, Object> memory = (Map<String, Object>) health.get("memory");
        if (memory != null) {
            double heapUsagePercent = (double) memory.get("heapUsagePercent");
            String alertId = "memory_usage_high";

            if (heapUsagePercent > 85) {
                fireAlert(alertId, "HighMemoryUsage", AlertSeverity.CRITICAL,
                        "Heap usage is " + String.format("%.1f%%", heapUsagePercent),
                        Map.of("heapUsagePercent", heapUsagePercent, "threshold", 85.0));
            } else {
                resolveAlert(alertId);
            }
        }
    }

    public void fireAlert(String id, String name, AlertSeverity severity, String message, Map<String, Object> labels) {
        Alert existing = activeAlerts.get(id);
        if (existing != null && existing.status() == AlertStatus.FIRING) {
            return;
        }

        Alert alert = new Alert(id, name, severity, AlertStatus.FIRING, message, labels, LocalDateTime.now(), null);
        activeAlerts.put(id, alert);
        alertHistory.add(new AlertHistory(id, AlertStatus.FIRING, LocalDateTime.now(), message));

        Counter.builder("smartcampus.alerts.fired")
                .tag("severity", severity.name())
                .tag("name", name)
                .register(meterRegistry)
                .increment();

        log.warn("ALERT FIRED: {} [{}] - {}", name, severity, message);
    }

    public void resolveAlert(String id) {
        Alert existing = activeAlerts.remove(id);
        if (existing != null) {
            Alert resolved = new Alert(existing.id(), existing.name(), existing.severity(),
                    AlertStatus.RESOLVED, existing.message(), existing.labels(),
                    existing.firedAt(), LocalDateTime.now());
            alertHistory.add(new AlertHistory(id, AlertStatus.RESOLVED, LocalDateTime.now(), "Resolved"));

            Counter.builder("smartcampus.alerts.resolved")
                    .tag("severity", existing.severity().name())
                    .tag("name", existing.name())
                    .register(meterRegistry)
                    .increment();

            log.info("ALERT RESOLVED: {} [{}]", existing.name(), existing.severity());
        }
    }

    public List<Alert> getActiveAlerts() {
        return new ArrayList<>(activeAlerts.values());
    }

    public List<AlertHistory> getAlertHistory(int limit) {
        int size = alertHistory.size();
        return alertHistory.subList(Math.max(0, size - limit), size);
    }

    public Map<String, Object> getAlertSummary() {
        return Map.of(
                "activeCount", activeAlerts.size(),
                "totalFired", alertHistory.stream().filter(a -> a.status() == AlertStatus.FIRING).count(),
                "totalResolved", alertHistory.stream().filter(a -> a.status() == AlertStatus.RESOLVED).count(),
                "criticalCount", activeAlerts.values().stream().filter(a -> a.severity() == AlertSeverity.CRITICAL).count(),
                "warningCount", activeAlerts.values().stream().filter(a -> a.severity() == AlertSeverity.WARNING).count()
        );
    }
}
