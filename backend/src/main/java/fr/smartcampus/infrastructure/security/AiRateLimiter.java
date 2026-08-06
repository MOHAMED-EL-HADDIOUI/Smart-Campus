package fr.smartcampus.infrastructure.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Enterprise AI rate limiter with per-user and per-organization limits.
 * Implements token bucket algorithm with burst protection.
 */
@Component
@Slf4j
public class AiRateLimiter {

    // Rate limits
    private static final int USER_REQUESTS_PER_MINUTE = 20;
    private static final int ORG_REQUESTS_PER_MINUTE = 100;
    private static final int USER_DAILY_TOKENS = 100000;
    private static final int ORG_DAILY_TOKENS = 1000000;
    private static final int BURST_LIMIT = 10;

    // Caches for rate limiting
    private final Cache<String, AtomicInteger> userRequestCache;
    private final Cache<String, AtomicInteger> orgRequestCache;
    private final Cache<String, AtomicInteger> userTokenCache;
    private final Cache<String, AtomicInteger> orgTokenCache;
    private final Cache<String, Long> burstCache;
    private final Cache<String, Boolean> blockedCache;

    public AiRateLimiter() {
        this.userRequestCache = Caffeine.newBuilder()
                .expireAfterWrite(1, TimeUnit.MINUTES)
                .maximumSize(10000)
                .build();

        this.orgRequestCache = Caffeine.newBuilder()
                .expireAfterWrite(1, TimeUnit.MINUTES)
                .maximumSize(1000)
                .build();

        this.userTokenCache = Caffeine.newBuilder()
                .expireAfterWrite(24, TimeUnit.HOURS)
                .maximumSize(10000)
                .build();

        this.orgTokenCache = Caffeine.newBuilder()
                .expireAfterWrite(24, TimeUnit.HOURS)
                .maximumSize(1000)
                .build();

        this.burstCache = Caffeine.newBuilder()
                .expireAfterWrite(10, TimeUnit.SECONDS)
                .maximumSize(10000)
                .build();

        this.blockedCache = Caffeine.newBuilder()
                .expireAfterWrite(1, TimeUnit.HOURS)
                .maximumSize(1000)
                .build();
    }

    /**
     * Check if a request is allowed based on rate limits.
     */
    public RateLimitResult checkRateLimit(Long userId, Long organizationId, int tokenCount) {
        String userKey = "user:" + userId;
        String orgKey = "org:" + organizationId;
        String burstKey = "burst:" + userId;

        // Check if user is blocked
        if (Boolean.TRUE.equals(blockedCache.getIfPresent(userKey))) {
            log.warn("Blocked user {} attempted AI access", userId);
            return RateLimitResult.blocked("User temporarily blocked due to abuse");
        }

        // Check burst protection
        Long lastRequest = burstCache.getIfPresent(burstKey);
        if (lastRequest != null) {
            long timeSinceLastRequest = System.currentTimeMillis() - lastRequest;
            if (timeSinceLastRequest < 100) { // Less than 100ms between requests
                AtomicInteger burstCount = userRequestCache.get("burst:" + userKey, k -> new AtomicInteger(0));
                if (burstCount.incrementAndGet() > BURST_LIMIT) {
                    log.warn("Burst limit exceeded for user {}", userId);
                    blockedCache.put(userKey, true);
                    return RateLimitResult.blocked("Burst limit exceeded");
                }
            }
        }
        burstCache.put(burstKey, System.currentTimeMillis());

        // Check per-user request limit
        AtomicInteger userRequests = userRequestCache.get(userKey, k -> new AtomicInteger(0));
        if (userRequests.incrementAndGet() > USER_REQUESTS_PER_MINUTE) {
            log.warn("User {} exceeded request rate limit", userId);
            return RateLimitResult.limited("User request rate limit exceeded");
        }

        // Check per-organization request limit
        AtomicInteger orgRequests = orgRequestCache.get(orgKey, k -> new AtomicInteger(0));
        if (orgRequests.incrementAndGet() > ORG_REQUESTS_PER_MINUTE) {
            log.warn("Organization {} exceeded request rate limit", organizationId);
            return RateLimitResult.limited("Organization request rate limit exceeded");
        }

        // Check per-user token limit
        AtomicInteger userTokens = userTokenCache.get(userKey, k -> new AtomicInteger(0));
        if (userTokens.addAndGet(tokenCount) > USER_DAILY_TOKENS) {
            log.warn("User {} exceeded daily token limit", userId);
            return RateLimitResult.limited("User daily token limit exceeded");
        }

        // Check per-organization token limit
        AtomicInteger orgTokens = orgTokenCache.get(orgKey, k -> new AtomicInteger(0));
        if (orgTokens.addAndGet(tokenCount) > ORG_DAILY_TOKENS) {
            log.warn("Organization {} exceeded daily token limit", organizationId);
            return RateLimitResult.limited("Organization daily token limit exceeded");
        }

        return RateLimitResult.allowed();
    }

    /**
     * Get current usage statistics.
     */
    public Map<String, Object> getUsageStats(Long userId, Long organizationId) {
        String userKey = "user:" + userId;
        String orgKey = "org:" + organizationId;

        AtomicInteger userRequests = userRequestCache.getIfPresent(userKey);
        AtomicInteger orgRequests = orgRequestCache.getIfPresent(orgKey);
        AtomicInteger userTokens = userTokenCache.getIfPresent(userKey);
        AtomicInteger orgTokens = orgTokenCache.getIfPresent(orgKey);

        Map<String, Object> stats = new java.util.HashMap<>();
        stats.put("userRequests", userRequests != null ? userRequests.get() : 0);
        stats.put("userRequestsLimit", USER_REQUESTS_PER_MINUTE);
        stats.put("orgRequests", orgRequests != null ? orgRequests.get() : 0);
        stats.put("orgRequestsLimit", ORG_REQUESTS_PER_MINUTE);
        stats.put("userTokens", userTokens != null ? userTokens.get() : 0);
        stats.put("userTokensLimit", USER_DAILY_TOKENS);
        stats.put("orgTokens", orgTokens != null ? orgTokens.get() : 0);
        stats.put("orgTokensLimit", ORG_DAILY_TOKENS);

        return stats;
    }

    public record RateLimitResult(boolean isAllowed, String reason) {
        public static RateLimitResult allowed() {
            return new RateLimitResult(true, null);
        }

        public static RateLimitResult limited(String reason) {
            return new RateLimitResult(false, reason);
        }

        public static RateLimitResult blocked(String reason) {
            return new RateLimitResult(false, reason);
        }
    }
}
