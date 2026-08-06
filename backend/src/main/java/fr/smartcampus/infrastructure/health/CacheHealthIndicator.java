package fr.smartcampus.infrastructure.health;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.cache.CacheManager;
import org.springframework.stereotype.Component;

import java.util.HashMap;
import java.util.Map;

@Component
@RequiredArgsConstructor
@Slf4j
public class CacheHealthIndicator implements HealthIndicator {

    private final CacheManager cacheManager;

    @Override
    public Health health() {
        try {
            Map<String, Object> cacheDetails = new HashMap<>();

            if (cacheManager != null) {
                for (String cacheName : cacheManager.getCacheNames()) {
                    org.springframework.cache.Cache springCache = cacheManager.getCache(cacheName);
                    if (springCache != null) {
                        Map<String, Object> cacheInfo = new HashMap<>();
                        cacheInfo.put("status", "available");
                        cacheDetails.put(cacheName, cacheInfo);
                    }
                }
            }

            return Health.up()
                    .withDetail("cacheManager", "Caffeine")
                    .withDetail("caches", cacheDetails.size())
                    .withDetails(cacheDetails)
                    .build();
        } catch (Exception e) {
            log.error("Cache health check failed", e);
            return Health.down()
                    .withDetail("error", e.getMessage())
                    .build();
        }
    }
}
