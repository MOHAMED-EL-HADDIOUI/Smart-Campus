package fr.smartcampus.infrastructure.config;

import jakarta.annotation.PostConstruct;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates required secrets at application startup.
 * Fails fast if critical secrets are missing.
 */
@Component
@Slf4j
public class SecretsValidator {

    @Value("${DB_USERNAME:}")
    private String dbUsername;

    @Value("${DB_PASSWORD:}")
    private String dbPassword;

    @Value("${JWT_SECRET:}")
    private String jwtSecret;

    @Value("${MAIL_USERNAME:}")
    private String mailUsername;

    @Value("${MAIL_PASSWORD:}")
    private String mailPassword;

    @PostConstruct
    public void validateSecrets() {
        List<String> missingSecrets = new ArrayList<>();

        // Required secrets
        if (dbUsername == null || dbUsername.isBlank()) {
            missingSecrets.add("DB_USERNAME");
        }
        if (dbPassword == null || dbPassword.isBlank()) {
            missingSecrets.add("DB_PASSWORD");
        }
        if (jwtSecret == null || jwtSecret.isBlank()) {
            missingSecrets.add("JWT_SECRET");
        }

        // Warn about optional but recommended secrets
        if (mailUsername == null || mailUsername.isBlank()) {
            log.warn("MAIL_USERNAME not set - email functionality will be disabled");
        }
        if (mailPassword == null || mailPassword.isBlank()) {
            log.warn("MAIL_PASSWORD not set - email functionality will be disabled");
        }

        // Validate JWT secret strength
        if (jwtSecret != null && !jwtSecret.isBlank()) {
            if (jwtSecret.length() < 32) {
                log.warn("JWT_SECRET is shorter than recommended (32+ characters). Consider using a stronger secret.");
            }
        }

        if (!missingSecrets.isEmpty()) {
            log.error("========================================");
            log.error("SECURITY ERROR: Missing required secrets!");
            log.error("Missing: {}", String.join(", ", missingSecrets));
            log.error("Please set the following environment variables:");
            missingSecrets.forEach(s -> log.error("  - {}", s));
            log.error("========================================");
            throw new IllegalStateException(
                    "Application cannot start without required secrets: " + String.join(", ", missingSecrets));
        }

        log.info("Secrets validation completed successfully");
    }
}
