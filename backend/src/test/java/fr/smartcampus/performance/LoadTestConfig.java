package fr.smartcampus.performance;

import lombok.Data;

import java.util.List;

/**
 * Load test configuration for performance validation.
 */
@Data
public class LoadTestConfig {

    private int concurrentUsers = 100;
    private int durationSeconds = 300;
    private int rampUpSeconds = 60;
    private String targetUrl = "http://localhost:8080";

    // Performance targets
    private double targetP50LatencyMs = 100;
    private double targetP95LatencyMs = 500;
    private double targetP99LatencyMs = 1000;
    private double targetThroughputRps = 1000;
    private double targetErrorRatePercent = 1.0;

    // Test scenarios
    private List<String> scenarios = List.of(
            "GET /v1/departements",
            "GET /v1/filieres",
            "POST /v1/auth/login",
            "GET /v1/ai/chat",
            "GET /health/liveness"
    );

    public static LoadTestConfig for100Users() {
        LoadTestConfig config = new LoadTestConfig();
        config.setConcurrentUsers(100);
        config.setDurationSeconds(300);
        return config;
    }

    public static LoadTestConfig for500Users() {
        LoadTestConfig config = new LoadTestConfig();
        config.setConcurrentUsers(500);
        config.setDurationSeconds(300);
        config.setTargetP95LatencyMs(750);
        return config;
    }

    public static LoadTestConfig for1000Users() {
        LoadTestConfig config = new LoadTestConfig();
        config.setConcurrentUsers(1000);
        config.setDurationSeconds(300);
        config.setTargetP95LatencyMs(1000);
        return config;
    }
}
