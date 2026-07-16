package fr.smartcampus.infrastructure.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int LOGIN_MAX_REQUESTS = 5;
    private static final int REGISTER_MAX_REQUESTS = 3;
    private static final int GLOBAL_MAX_REQUESTS = 100;
    private static final int BLOCKED_IP_MAX_FAILURES = 50;
    private static final long RATE_LIMIT_WINDOW_MINUTES = 1;
    private static final long IP_BLOCK_DURATION_HOURS = 24;

    private final Cache<String, AtomicInteger> loginCache;
    private final Cache<String, AtomicInteger> registerCache;
    private final Cache<String, AtomicInteger> globalCache;
    private final Cache<String, AtomicInteger> failedAttemptCache;
    private final Cache<String, Long> blockedIpCache;

    // Endpoints that skip global rate limiting
    private static final Set<String> EXEMPT_PATHS = Set.of(
            "/actuator/health",
            "/actuator/info"
    );

    public RateLimitFilter() {
        this.loginCache = Caffeine.newBuilder()
                .expireAfterWrite(RATE_LIMIT_WINDOW_MINUTES, TimeUnit.MINUTES)
                .maximumSize(10000)
                .build();

        this.registerCache = Caffeine.newBuilder()
                .expireAfterWrite(RATE_LIMIT_WINDOW_MINUTES, TimeUnit.MINUTES)
                .maximumSize(5000)
                .build();

        this.globalCache = Caffeine.newBuilder()
                .expireAfterWrite(RATE_LIMIT_WINDOW_MINUTES, TimeUnit.MINUTES)
                .maximumSize(50000)
                .build();

        this.failedAttemptCache = Caffeine.newBuilder()
                .expireAfterWrite(RATE_LIMIT_WINDOW_MINUTES * 5, TimeUnit.MINUTES)
                .maximumSize(50000)
                .build();

        this.blockedIpCache = Caffeine.newBuilder()
                .expireAfterWrite(IP_BLOCK_DURATION_HOURS, TimeUnit.HOURS)
                .maximumSize(10000)
                .build();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String clientIp = getClientIp(request);
        String requestUri = request.getRequestURI();

        // Check if IP is blocked
        if (isIpBlocked(clientIp)) {
            log.warn("Blocked IP attempted access: {}", clientIp);
            response.setStatus(HttpStatus.FORBIDDEN.value());
            response.setContentType("application/json");
            response.getWriter().write("{\"error\":\"Access denied. Too many failed attempts.\"}");
            return;
        }

        // Global rate limiting (skip for exempt paths)
        if (!EXEMPT_PATHS.contains(requestUri)) {
            if (!isAllowed(clientIp + ":global", GLOBAL_MAX_REQUESTS, globalCache)) {
                log.warn("Global rate limit exceeded for IP: {}", clientIp);
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Rate limit exceeded. Please try again later.\"}");
                response.setHeader("Retry-After", "60");
                return;
            }
        }

        // Endpoint-specific rate limiting
        if (requestUri.endsWith("/v1/auth/login")) {
            if (!isAllowed(clientIp, LOGIN_MAX_REQUESTS, loginCache)) {
                recordFailedAttempt(clientIp);
                log.warn("Login rate limit exceeded for IP: {}", clientIp);
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Too many login attempts. Please try again later.\"}");
                return;
            }
        } else if (requestUri.endsWith("/v1/auth/register")) {
            if (!isAllowed(clientIp + ":register", REGISTER_MAX_REQUESTS, registerCache)) {
                log.warn("Registration rate limit exceeded for IP: {}", clientIp);
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Too many registration attempts. Please try again later.\"}");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isAllowed(String key, int maxRequests, Cache<String, AtomicInteger> cache) {
        AtomicInteger counter = cache.get(key, k -> new AtomicInteger(0));
        int current = counter.incrementAndGet();
        return current <= maxRequests;
    }

    private void recordFailedAttempt(String clientIp) {
        AtomicInteger attempts = failedAttemptCache.get(clientIp, k -> new AtomicInteger(0));
        int totalAttempts = attempts.incrementAndGet();

        if (totalAttempts >= BLOCKED_IP_MAX_FAILURES) {
            blockedIpCache.put(clientIp, System.currentTimeMillis());
            log.warn("IP blocked due to repeated rate limit violations: {}", clientIp);
        }
    }

    private boolean isIpBlocked(String clientIp) {
        return blockedIpCache.getIfPresent(clientIp) != null;
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    public void unblockIp(String clientIp) {
        blockedIpCache.invalidate(clientIp);
        log.info("IP unblocked: {}", clientIp);
    }

    public int getBlockedIpCount() {
        return (int) blockedIpCache.estimatedSize();
    }
}
