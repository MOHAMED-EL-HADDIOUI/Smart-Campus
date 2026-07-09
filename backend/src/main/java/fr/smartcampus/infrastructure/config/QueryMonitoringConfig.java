package fr.smartcampus.infrastructure.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.hibernate.SessionFactory;
import org.hibernate.stat.Statistics;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;

import jakarta.persistence.EntityManagerFactory;

/**
 * Query monitoring configuration.
 * Exposes Hibernate query statistics via Micrometer metrics.
 * Enable pg_stat_statements in PostgreSQL by adding to postgresql.conf:
 *   shared_preload_libraries = 'pg_stat_statements'
 *   pg_stat_statements.track = all
 */
@Configuration
@EnableScheduling
@Slf4j
public class QueryMonitoringConfig {

    private final EntityManagerFactory entityManagerFactory;

    public QueryMonitoringConfig(EntityManagerFactory entityManagerFactory) {
        this.entityManagerFactory = entityManagerFactory;
    }

    @Bean
    public Timer queryExecutionTimer(MeterRegistry registry) {
        return Timer.builder("hibernate.query.execution")
                .description("Time spent executing Hibernate queries")
                .register(registry);
    }

    /**
     * Logs Hibernate statistics every 60 seconds when statistics are enabled.
     * This helps identify N+1 queries and slow queries in staging environments.
     */
    @Scheduled(fixedRate = 60000, initialDelay = 30000)
    public void logQueryStatistics() {
        try {
            Statistics stats = entityManagerFactory.unwrap(SessionFactory.class).getStatistics();
            if (stats != null && stats.isStatisticsEnabled()) {
                log.debug("Hibernate stats - Queries: {}, Cache hits: {}, Cache misses: {}",
                        stats.getPrepareStatementCount(),
                        stats.getQueryCacheHitCount(),
                        stats.getQueryCacheMissCount());
                stats.logSummary();
            }
        } catch (Exception e) {
            log.debug("Could not log Hibernate statistics: {}", e.getMessage());
        }
    }
}
