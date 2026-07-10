package fr.smartcampus.application.service;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import javax.sql.DataSource;
import java.lang.management.ManagementFactory;
import java.lang.management.MemoryMXBean;
import java.lang.management.OperatingSystemMXBean;
import java.lang.management.RuntimeMXBean;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

@Service
@Slf4j
public class MetricsService {

    private final MeterRegistry meterRegistry;
    private final DataSource dataSource;
    private final AtomicLong activeUsers = new AtomicLong(0);

    private final Counter requestCounter;
    private final Timer responseTimer;
    private final Counter errorCounter;

    public MetricsService(MeterRegistry meterRegistry, DataSource dataSource) {
        this.meterRegistry = meterRegistry;
        this.dataSource = dataSource;

        this.requestCounter = Counter.builder("smartcampus.requests.total")
                .description("Total number of HTTP requests")
                .register(meterRegistry);

        this.responseTimer = Timer.builder("smartcampus.response.time")
                .description("HTTP response time")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(meterRegistry);

        this.errorCounter = Counter.builder("smartcampus.errors.total")
                .description("Total number of errors")
                .register(meterRegistry);

        Gauge.builder("smartcampus.users.active", activeUsers, AtomicLong::doubleValue)
                .description("Number of active users")
                .register(meterRegistry);
    }

    public void recordRequest(long durationMs, boolean isError) {
        requestCounter.increment();
        responseTimer.record(durationMs, TimeUnit.MILLISECONDS);
        if (isError) {
            errorCounter.increment();
        }
    }

    public long getRequestCount() {
        return (long) requestCounter.count();
    }

    public double getAverageResponseTime() {
        return responseTimer.mean(TimeUnit.MILLISECONDS);
    }

    public double getErrorRate() {
        double total = requestCounter.count();
        if (total == 0) return 0.0;
        return (errorCounter.count() / total) * 100.0;
    }

    public int getActiveUsers() {
        return (int) activeUsers.get();
    }

    public void incrementActiveUsers() {
        activeUsers.incrementAndGet();
    }

    public void decrementActiveUsers() {
        activeUsers.decrementAndGet();
    }

    public Map<String, Object> getSystemHealth() {
        Map<String, Object> health = new HashMap<>();

        MemoryMXBean memoryBean = ManagementFactory.getMemoryMXBean();
        RuntimeMXBean runtimeBean = ManagementFactory.getRuntimeMXBean();
        OperatingSystemMXBean osBean = ManagementFactory.getOperatingSystemMXBean();

        long heapUsed = memoryBean.getHeapMemoryUsage().getUsed() / (1024 * 1024);
        long heapMax = memoryBean.getHeapMemoryUsage().getMax() / (1024 * 1024);
        long nonHeapUsed = memoryBean.getNonHeapMemoryUsage().getUsed() / (1024 * 1024);

        health.put("status", "UP");
        health.put("memory", Map.of(
                "heapUsedMB", heapUsed,
                "heapMaxMB", heapMax,
                "heapUsagePercent", heapMax > 0 ? (heapUsed * 100.0 / heapMax) : 0,
                "nonHeapUsedMB", nonHeapUsed
        ));
        health.put("runtime", Map.of(
                "uptimeMs", runtimeBean.getUptime(),
                "availableProcessors", osBean.getAvailableProcessors()
        ));
        health.put("metrics", Map.of(
                "requestCount", getRequestCount(),
                "averageResponseTimeMs", getAverageResponseTime(),
                "errorRatePercent", getErrorRate(),
                "activeUsers", getActiveUsers()
        ));

        try (Connection conn = dataSource.getConnection()) {
            health.put("database", Map.of(
                    "status", conn.isValid(5) ? "UP" : "DOWN",
                    "url", conn.getMetaData().getURL()
            ));
        } catch (SQLException e) {
            health.put("database", Map.of("status", "DOWN", "error", e.getMessage()));
        }

        return health;
    }
}
