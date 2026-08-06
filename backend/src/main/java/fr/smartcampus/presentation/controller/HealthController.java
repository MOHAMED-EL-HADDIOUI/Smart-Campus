package fr.smartcampus.presentation.controller;

import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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
 * SECURITY: Does not expose version information to anonymous users.
 */
@RestController
@RequestMapping("/api")
@Tag(name = "Health", description = "Health check endpoints for Kubernetes")
@Slf4j
public class HealthController {

    @Autowired
    private DataSource dataSource;

    private final Instant startupTime = Instant.now();

    /**
     * Liveness probe - indicates if the application is running.
     * SECURITY: Returns minimal information without sensitive data.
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
        // SECURITY: Do NOT expose application name or version
        return ResponseEntity.ok(status);
    }

    /**
     * Readiness probe - indicates if the application is ready to accept traffic.
     */
    @GetMapping("/health/readiness")
    @Operation(summary = "Kubernetes readiness probe")
    @ApiResponses(value = {
            @ApiResponse(responseCode = "200", description = "Application is ready"),
            @ApiResponse(responseCode = "503", description = "Application is not ready")
    })
    public ResponseEntity<Map<String, Object>> readiness() {
        Map<String, Object> status = new HashMap<>();

        boolean databaseReady = checkDatabase();
        status.put("database", databaseReady ? "UP" : "DOWN");
        status.put("status", databaseReady ? "READY" : "NOT_READY");
        status.put("timestamp", Instant.now().toString());
        // SECURITY: Do NOT expose application name or version

        if (databaseReady) {
            return ResponseEntity.ok(status);
        } else {
            log.warn("Readiness probe failed: database not available");
            return ResponseEntity.status(503).body(status);
        }
    }

    /**
     * Startup probe - indicates if the application has started successfully.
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
        // SECURITY: Do NOT expose startup time or version
        return ResponseEntity.ok(status);
    }

    private boolean checkDatabase() {
        try (Connection connection = dataSource.getConnection()) {
            return connection.isValid(3);
        } catch (SQLException e) {
            log.error("Database health check failed", e);
            return false;
        }
    }
}
