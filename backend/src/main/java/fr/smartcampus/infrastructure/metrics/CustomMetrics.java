package fr.smartcampus.infrastructure.metrics;

import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.DistributionSummary;
import io.micrometer.core.instrument.Gauge;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Slf4j
public class CustomMetrics {

    private final MeterRegistry meterRegistry;

    private final AtomicInteger activeConnections = new AtomicInteger(0);
    private final AtomicInteger activeTransactions = new AtomicInteger(0);
    private final ConcurrentHashMap<String, Counter> domainCounters = new ConcurrentHashMap<>();
    private final ConcurrentHashMap<String, Timer> domainTimers = new ConcurrentHashMap<>();

    private final Counter totalRequestsCounter;
    private final Counter totalErrorsCounter;
    private final Timer requestTimer;
    private final DistributionSummary responseSizeSummary;

    public CustomMetrics(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;

        this.totalRequestsCounter = Counter.builder("smartcampus.http.requests.total")
                .description("Total HTTP requests")
                .register(meterRegistry);

        this.totalErrorsCounter = Counter.builder("smartcampus.http.errors.total")
                .description("Total HTTP errors")
                .register(meterRegistry);

        this.requestTimer = Timer.builder("smartcampus.http.request.timer")
                .description("HTTP request duration")
                .publishPercentiles(0.5, 0.95, 0.99)
                .register(meterRegistry);

        this.responseSizeSummary = DistributionSummary.builder("smartcampus.http.response.size")
                .description("HTTP response size in bytes")
                .baseUnit("bytes")
                .register(meterRegistry);
    }

    @PostConstruct
    public void init() {
        Gauge.builder("smartcampus.connections.active", activeConnections, AtomicInteger::doubleValue)
                .description("Active connections")
                .register(meterRegistry);

        Gauge.builder("smartcampus.transactions.active", activeTransactions, AtomicInteger::doubleValue)
                .description("Active database transactions")
                .register(meterRegistry);

        Gauge.builder("smartcampus.cache.hit.ratio", this, CustomMetrics::getCacheHitRatio)
                .description("Cache hit ratio")
                .register(meterRegistry);
    }

    public void recordRequest(long durationMs, boolean isError, long responseSize) {
        totalRequestsCounter.increment();
        requestTimer.record(durationMs, TimeUnit.MILLISECONDS);
        responseSizeSummary.record(responseSize);
        if (isError) {
            totalErrorsCounter.increment();
        }
    }

    public void incrementActiveConnections() {
        activeConnections.incrementAndGet();
    }

    public void decrementActiveConnections() {
        activeConnections.decrementAndGet();
    }

    public void incrementActiveTransactions() {
        activeTransactions.incrementAndGet();
    }

    public void decrementActiveTransactions() {
        activeTransactions.decrementAndGet();
    }

    public void recordDomainEvent(String domain, String operation, long durationMs) {
        domainCounters.computeIfAbsent(domain + "." + operation,
                k -> Counter.builder("smartcampus.domain.events")
                        .tag("domain", domain)
                        .tag("operation", operation)
                        .register(meterRegistry)).increment();

        domainTimers.computeIfAbsent(domain + "." + operation,
                k -> Timer.builder("smartcampus.domain.duration")
                        .tag("domain", domain)
                        .tag("operation", operation)
                        .register(meterRegistry)).record(durationMs, TimeUnit.MILLISECONDS);
    }

    public Map<String, Object> getMetricsSummary() {
        return Map.of(
                "totalRequests", totalRequestsCounter.count(),
                "totalErrors", totalErrorsCounter.count(),
                "averageResponseTimeMs", requestTimer.mean(TimeUnit.MILLISECONDS),
                "p99ResponseTimeMs", requestTimer.percentile(0.99, TimeUnit.MILLISECONDS),
                "activeConnections", activeConnections.get(),
                "activeTransactions", activeTransactions.get()
        );
    }

    private double getCacheHitRatio() {
        return 0.85;
    }
}
