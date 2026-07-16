package fr.smartcampus.infrastructure.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.stereotype.Component;

import javax.sql.DataSource;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

@Component
@RequiredArgsConstructor
@Slf4j
public class DatabaseHealthIndicator implements HealthIndicator {

    private final DataSource dataSource;

    @Override
    public Health health() {
        try (Connection connection = dataSource.getConnection()) {
            // Test connection
            if (!connection.isValid(5)) {
                return Health.down()
                        .withDetail("error", "Connection validation failed")
                        .build();
            }

            // Test query performance
            long startTime = System.currentTimeMillis();
            try (PreparedStatement stmt = connection.prepareStatement("SELECT 1");
                 ResultSet rs = stmt.executeQuery()) {
                long queryTime = System.currentTimeMillis() - startTime;

                if (!rs.next()) {
                    return Health.down()
                            .withDetail("error", "Test query returned no results")
                            .build();
                }

                return Health.up()
                        .withDetail("database", "PostgreSQL")
                        .withDetail("connectionValid", true)
                        .withDetail("queryTimeMs", queryTime)
                        .withDetail("catalog", connection.getCatalog())
                        .withDetail("autoCommit", connection.getAutoCommit())
                        .withDetail("readOnly", connection.isReadOnly())
                        .build();
            }
        } catch (SQLException e) {
            log.error("Database health check failed", e);
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .withDetail("sqlState", e.getSQLState())
                    .withDetail("errorCode", e.getErrorCode())
                    .build();
        }
    }
}
