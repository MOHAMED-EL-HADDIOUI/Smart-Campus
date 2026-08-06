package fr.smartcampus.performance;

import lombok.Data;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.client.RestTemplate;

import java.util.*;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Performance benchmark for SmartCampus API endpoints.
 * Measures latency, throughput, and error rates.
 */
@Slf4j
public class PerformanceBenchmark {

    private final RestTemplate restTemplate;
    private final String baseUrl;

    public PerformanceBenchmark(String baseUrl) {
        this.restTemplate = new RestTemplate();
        this.baseUrl = baseUrl;
    }

    /**
     * Run a complete performance benchmark.
     */
    public BenchmarkResult runBenchmark(LoadTestConfig config) {
        log.info("Starting benchmark: {} users for {} seconds",
                config.getConcurrentUsers(), config.getDurationSeconds());

        ExecutorService executor = Executors.newFixedThreadPool(config.getConcurrentUsers());
        List<Long> latencies = new CopyOnWriteArrayList<>();
        AtomicInteger successCount = new AtomicInteger(0);
        AtomicInteger errorCount = new AtomicInteger(0);

        long startTime = System.currentTimeMillis();
        long endTime = startTime + (config.getDurationSeconds() * 1000L);

        // Launch concurrent requests
        List<Future<?>> futures = new ArrayList<>();
        for (int i = 0; i < config.getConcurrentUsers(); i++) {
            futures.add(executor.submit(() -> {
                while (System.currentTimeMillis() < endTime) {
                    long requestStart = System.currentTimeMillis();
                    try {
                        // Simulate API call
                        restTemplate.getForObject(baseUrl + "/health/liveness", String.class);
                        successCount.incrementAndGet();
                        
                        long latency = System.currentTimeMillis() - requestStart;
                        latencies.add(latency);
                    } catch (Exception e) {
                        errorCount.incrementAndGet();
                    }

                    // Small delay between requests
                    try {
                        Thread.sleep(10);
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        break;
                    }
                }
            }));
        }

        // Wait for all threads to complete
        for (Future<?> future : futures) {
            try {
                future.get(config.getDurationSeconds() + 10, TimeUnit.SECONDS);
            } catch (Exception e) {
                log.error("Thread execution error", e);
            }
        }
        executor.shutdown();

        long totalTime = System.currentTimeMillis() - startTime;

        // Calculate metrics
        List<Long> sortedLatencies = new ArrayList<>(latencies);
        Collections.sort(sortedLatencies);

        double p50 = getPercentile(sortedLatencies, 50);
        double p95 = getPercentile(sortedLatencies, 95);
        double p99 = getPercentile(sortedLatencies, 99);
        double throughput = (double) successCount.get() / (totalTime / 1000.0);
        double errorRate = (double) errorCount.get() / (successCount.get() + errorCount.get()) * 100;

        BenchmarkResult result = new BenchmarkResult();
        result.setConcurrentUsers(config.getConcurrentUsers());
        result.setDurationSeconds(config.getDurationSeconds());
        result.setTotalRequests(successCount.get() + errorCount.get());
        result.setSuccessfulRequests(successCount.get());
        result.setFailedRequests(errorCount.get());
        result.setP50LatencyMs(p50);
        result.setP95LatencyMs(p95);
        result.setP99LatencyMs(p99);
        result.setThroughputRps(throughput);
        result.setErrorRatePercent(errorRate);
        result.setTotalTimeMs(totalTime);

        log.info("Benchmark complete: {} requests, P50={}ms, P95={}ms, P99={}ms, Throughput={} rps, Error={}%",
                result.getTotalRequests(), p50, p95, p99, throughput, errorRate);

        return result;
    }

    private double getPercentile(List<Long> sortedValues, int percentile) {
        if (sortedValues.isEmpty()) return 0;
        int index = (int) Math.ceil(percentile / 100.0 * sortedValues.size()) - 1;
        return sortedValues.get(Math.max(0, Math.min(index, sortedValues.size() - 1)));
    }

    @Data
    public static class BenchmarkResult {
        private int concurrentUsers;
        private int durationSeconds;
        private long totalRequests;
        private long successfulRequests;
        private long failedRequests;
        private double p50LatencyMs;
        private double p95LatencyMs;
        private double p99LatencyMs;
        private double throughputRps;
        private double errorRatePercent;
        private long totalTimeMs;

        public boolean meetsTargets(double targetP95, double targetThroughput, double targetErrorRate) {
            return p95LatencyMs <= targetP95 &&
                   throughputRps >= targetThroughput &&
                   errorRatePercent <= targetErrorRate;
        }

        @Override
        public String toString() {
            return String.format(
                "BenchmarkResult{users=%d, requests=%d, P50=%.1fms, P95=%.1fms, P99=%.1fms, throughput=%.1f rps, errors=%.1f%%}",
                concurrentUsers, totalRequests, p50LatencyMs, p95LatencyMs, p99LatencyMs, throughputRps, errorRatePercent
            );
        }
    }
}
