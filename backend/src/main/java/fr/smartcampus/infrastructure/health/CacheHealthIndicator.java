package fr.smartcampus.infrastructure.health;

import com.github.benmanes.caffeine.cache.Cache;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.actuate.health.Health;
import org.springframework.boot.actuate.health.HealthIndicator;
import org.springframework.cache.CacheManager;
import org.springframework.cache.caffeine.CaffeineCacheManager;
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
            long totalHits = 0;
            long totalMisses = 0;

            if (cacheManager instanceof CaffeineCacheManager caffeineManager) {
                for (String cacheName : caffeineManager.getCacheNames()) {
                    org.springframework.cache.Cache springCache = caffeineManager.getCache(cacheName);
                    if (springCache != null) {
                        Object nativeCache = springCache.getNativeCache();
                        if (nativeCache instanceof Cache<?, ?> caffeineCache) {
                            CacheStatistics stats = caffeineCache.stats();
                            long hits = stats.hitCount();
                            long misses = stats.missCount();
                            totalHits += hits;
                            totalMisses += misses;

                            double hitRate = (hits + misses > 0) ?
                                    (double) hits / (hits + misses) * 100 : 0;

                            Map<String, Object> cacheStats = new HashMap<>();
                            cacheStats.put("size", caffeineCache.estimatedSize());
                            cacheStats.put("hits", hits);
                            cacheStats.put("misses", misses);
                            cacheStats.put("hitRate", String.format("%.2f%%", hitRate));

                            cacheDetails.put(cacheName, cacheStats);
                        }
                    }
                }
            }

            double overallHitRate = (totalHits + totalMisses > 0) ?
                    (double) totalHits / (totalHits + totalMisses) * 100 : 0;

            return Health.up()
                    .withDetail("cacheManager", "Caffeine")
                    .withDetail("totalHits", totalHits)
                    .withDetail("totalMisses", totalMisses)
                    .withDetail("overallHitRate", String.format("%.2f%%", overallHitRate))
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
