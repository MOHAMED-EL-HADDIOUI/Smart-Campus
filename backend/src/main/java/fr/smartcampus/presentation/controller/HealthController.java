package fr.smartcampus.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.Instant;
import java.util.HashMap;
import java.util.Map;

/**
 * Health check endpoints for Kubernetes probes.
 * Provides liveness, readiness, and startup probes.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Health", description = "Health check endpoints for Kubernetes")
public class HealthController {

    @Autowired
    private DataSource dataSource;

    @Value("${spring.application.name:smartcampus-backend}")
    private String applicationName;

    @Value("${info.app.version:2.0.0}")
    private String appVersion;

    private final Instant startupTime = Instant.now();

    /**
     * Liveness probe - indicates if the application is running.
     * Returns 200 if the application process is alive.
     * Kubernetes will restart the pod if this fails.
     */
    @GetMapping("/health/liveness")
    @Operation(summary = "Kubernetes liveness probe")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Application is alive"),
            @ApiResponse(responseCode = "503", description = "Application is not responding")
    })
    public ResponseEntity<Map<String, Object>> liveness() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "UP");
        status.put("timestamp", Instant.now().toString());
        status.put("uptimeSeconds", Instant.now().getEpochSecond() - startupTime.getEpochSecond());
        status.put("application", applicationName);
        status.put("version", appVersion);
        return ResponseEntity.ok(status);
    }

    /**
     * Readiness probe - indicates if the application is ready to accept traffic.
     * Returns 200 only if the application can serve requests (database connection works).
     * Kubernetes will stop sending traffic if this fails.
     */
    @GetMapping("/health/readiness")
    @Operation(summary = "Kubernetes readiness probe")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Application is ready"),
            @ApiResponse(responseCode = "503", description = "Application is not ready")
    })
    public ResponseEntity<Map<String, Object>> readiness() {
        Map<String, Object> status = new HashMap<>();

        // Check database connectivity
        boolean databaseReady = checkDatabase();
        status.put("database", databaseReady ? "UP" : "DOWN");

        // Check if application is initialized
        boolean appReady = databaseReady;
        status.put("status", appReady ? "READY" : "NOT_READY");
        status.put("timestamp", Instant.now().toString());
        status.put("application", applicationName);
        status.put("version", appVersion);

        if (appReady) {
            return ResponseEntity.ok(status);
        } else {
            log.warn("Readiness probe failed: {}", status);
            return ResponseEntity.status(503).body(status);
        }
    }

    /**
     * Startup probe - indicates if the application has started successfully.
     * Used for slow-starting applications.
     */
    @GetMapping("/health/startup")
    @Operation(summary = "Kubernetes startup probe")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Application has started"),
            @ApiResponse(responseCode = "503", description = "Application is still starting")
    })
    public ResponseEntity<Map<String, Object>> startup() {
        Map<String, Object> status = new HashMap<>();
        status.put("status", "STARTED");
        status.put("timestamp", Instant.now().toString());
        status.put("startupTime", startupTime.toString());
        status.put("application", applicationName);
        status.put("version", appVersion);
        return ResponseEntity.ok(status);
    }

    private boolean checkDatabase() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(3);
        } catch (SQLException e) {
            log.error("Database health check failed during readiness probe", e);
            return false;
        }
    }

    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(HealthController.class);
}
