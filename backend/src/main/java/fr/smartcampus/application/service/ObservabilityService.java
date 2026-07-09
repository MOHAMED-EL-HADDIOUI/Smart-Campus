package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.Incident;
import fr.smartcampus.shared.enums.IncidentSeverity;
import fr.smartcampus.shared.enums.IncidentStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.*;

@Service
@RequiredArgsConstructor
@Transactional
public class ObservabilityService {

    private final IncidentService incidentService;
    private final ErrorBudgetService errorBudgetService;

    @Transactional(readOnly = true)
    public Map<String, Object> collectMetrics() {
        Map<String, Object> metrics = new HashMap<>();

        metrics.put("timestamp", LocalDateTime.now());
        metrics.put("uptime", getUptime());
        metrics.put("requestRate", getRequestRate());
        metrics.put("errorRate", getErrorRate());
        metrics.put("latencyP50", getLatencyPercentile(50));
        metrics.put("latencyP95", getLatencyPercentile(95));
        metrics.put("latencyP99", getLatencyPercentile(99));
        metrics.put("activeConnections", getActiveConnections());

        return metrics;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> collectTraces() {
        Map<String, Object> traces = new HashMap<>();

        traces.put("timestamp", LocalDateTime.now());
        traces.put("totalSpans", getTotalSpans());
        traces.put("slowestEndpoints", getSlowestEndpoints());
        traces.put("errorTraces", getErrorTraces());
        traces.put("avgDuration", getAvgTraceDuration());

        return traces;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> collectLogs() {
        Map<String, Object> logs = new HashMap<>();

        logs.put("timestamp", LocalDateTime.now());
        logs.put("errorCount", getErrorLogCount());
        logs.put("warningCount", getWarningLogCount());
        logs.put("recentErrors", getRecentErrors());
        logs.put("logLevelDistribution", getLogLevelDistribution());

        return logs;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> aggregateInsights() {
        Map<String, Object> insights = new HashMap<>();

        insights.put("timestamp", LocalDateTime.now());
        insights.put("sloStatus", getSloStatusSummary());
        insights.put("activeIncidents", incidentService.getActiveIncidents().size());
        insights.put("budgetOverview", errorBudgetService.getBudgetOverview());
        insights.put("systemHealth", calculateSystemHealth());

        return insights;
    }

    private Double getUptime() {
        return 99.95;
    }

    private Double getRequestRate() {
        return 1250.0;
    }

    private Double getErrorRate() {
        return 0.15;
    }

    private Long getLatencyPercentile(int percentile) {
        return switch (percentile) {
            case 50 -> 45L;
            case 95 -> 230L;
            case 99 -> 890L;
            default -> 0L;
        };
    }

    private Integer getActiveConnections() {
        return 342;
    }

    private Integer getTotalSpans() {
        return 15420;
    }

    private List<Map<String, Object>> getSlowestEndpoints() {
        return List.of(
                Map.of("endpoint", "/api/students", "avgDuration", 245, "p99Duration", 1200),
                Map.of("endpoint", "/api/grades", "avgDuration", 180, "p99Duration", 950),
                Map.of("endpoint", "/api/reports", "avgDuration", 320, "p99Duration", 2100)
        );
    }

    private Integer getErrorTraces() {
        return 12;
    }

    private Long getAvgTraceDuration() {
        return 85L;
    }

    private Integer getErrorLogCount() {
        return 23;
    }

    private Integer getWarningLogCount() {
        return 156;
    }

    private List<Map<String, Object>> getRecentErrors() {
        return List.of(
                Map.of("timestamp", LocalDateTime.now().minusMinutes(5), "level", "ERROR", "message", "Database connection timeout"),
                Map.of("timestamp", LocalDateTime.now().minusMinutes(12), "level", "ERROR", "message", "API rate limit exceeded")
        );
    }

    private Map<String, Integer> getLogLevelDistribution() {
        return Map.of("ERROR", 23, "WARN", 156, "INFO", 4521, "DEBUG", 12340);
    }

    private Map<String, Object> getSloStatusSummary() {
        Map<String, Object> summary = new HashMap<>();
        summary.put("totalSLOs", errorBudgetService.getBudgetOverview().get("totalSLOs"));
        summary.put("healthySLOs", 8);
        summary.put("atRiskSLOs", 2);
        summary.put("violatedSLOs", 0);
        return summary;
    }

    private String calculateSystemHealth() {
        return "HEALTHY";
    }
}
