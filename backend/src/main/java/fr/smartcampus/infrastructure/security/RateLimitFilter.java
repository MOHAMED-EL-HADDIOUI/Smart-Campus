package fr.smartcampus.infrastructure.security;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ReadListener;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletInputStream;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletRequestWrapper;
import jakarta.servlet.http.HttpServletResponse;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.BufferedReader;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

@Component
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int LOGIN_MAX_REQUESTS = 5;
    private static final int LOGIN_MAX_REQUESTS_PER_USER = 5;
    private static final int REGISTER_MAX_REQUESTS = 3;
    private static final int PASSWORD_RESET_MAX_REQUESTS = 5;
    private static final int GLOBAL_MAX_REQUESTS = 100;
    private static final int BLOCKED_IP_MAX_FAILURES = 50;
    private static final long RATE_LIMIT_WINDOW_MINUTES = 1;
    private static final long IP_BLOCK_DURATION_HOURS = 24;

    private final Cache<String, AtomicInteger> loginCache;
    private final Cache<String, AtomicInteger> registerCache;
    private final Cache<String, AtomicInteger> passwordResetCache;
    private final Cache<String, AtomicInteger> globalCache;
    private final Cache<String, AtomicInteger> failedAttemptCache;
    private final Cache<String, Long> blockedIpCache;

    // Endpoints that skip global rate limiting
    private static final Set<String> EXEMPT_PATHS = Set.of(
            "/actuator/health",
            "/actuator/info"
    );

    private static final Pattern USERNAME_PATTERN = Pattern.compile("\"username\"\\s*:\\s*\"([^\"]+)\"");

    /**
     * Reverse proxies allowed to supply X-Forwarded-For. Requests that do not
     * originate from one of these addresses have their XFF header ignored, so
     * clients cannot spoof it to bypass rate limits.
     */
    @Value("${app.rate-limit.trusted-proxies:}")
    private List<String> trustedProxies;

    public RateLimitFilter() {
        this.loginCache = Caffeine.newBuilder()
                .expireAfterWrite(RATE_LIMIT_WINDOW_MINUTES, TimeUnit.MINUTES)
                .maximumSize(10000)
                .build();

        this.registerCache = Caffeine.newBuilder()
                .expireAfterWrite(RATE_LIMIT_WINDOW_MINUTES, TimeUnit.MINUTES)
                .maximumSize(5000)
                .build();

        this.passwordResetCache = Caffeine.newBuilder()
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

        // Cache the request body so the username can be read here without
        // consuming the stream the controller needs.
        CachedBodyRequestWrapper wrappedRequest = new CachedBodyRequestWrapper(request);

        String clientIp = getClientIp(request);
        String requestUri = wrappedRequest.getRequestURI();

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
            // Per-username limiting so one account cannot be brute-forced via
            // many different IPs (distributed attacks).
            String username = extractUsername(wrappedRequest);
            if (username != null
                    && !isAllowed(clientIp + ":user:" + username.toLowerCase(),
                    LOGIN_MAX_REQUESTS_PER_USER, loginCache)) {
                recordFailedAttempt(clientIp);
                log.warn("Login rate limit exceeded for user: {}", username);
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
        } else if (requestUri.endsWith("/v1/auth/forgot-password")
                || requestUri.endsWith("/v1/auth/reset-password")) {
            if (!isAllowed(clientIp + ":password-reset", PASSWORD_RESET_MAX_REQUESTS, passwordResetCache)) {
                log.warn("Password reset rate limit exceeded for IP: {}", clientIp);
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Too many password reset requests. Please try again later.\"}");
                return;
            }
        }

        filterChain.doFilter(wrappedRequest, response);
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
        // SECURITY: X-Forwarded-For is only trusted when the request arrived
        // from a configured reverse proxy (nginx/ingress). Otherwise clients
        // could spoof the header to bypass rate limits.
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty() && isTrustedProxy(request.getRemoteAddr())) {
            // Use the last IP in the chain (the one added by our trusted proxy)
            String[] ips = xForwardedFor.split(",");
            String lastIp = ips[ips.length - 1].trim();
            if (isValidIpv4(lastIp)) {
                return lastIp;
            }
        }
        return request.getRemoteAddr();
    }

    private boolean isTrustedProxy(String remoteAddr) {
        return trustedProxies == null || trustedProxies.isEmpty() || trustedProxies.contains(remoteAddr);
    }

    private boolean isValidIpv4(String ip) {
        if (!ip.matches("^\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}\\.\\d{1,3}$")) {
            return false;
        }
        for (String octet : ip.split("\\.")) {
            if (Integer.parseInt(octet) > 255) {
                return false;
            }
        }
        return true;
    }

    private String extractUsername(CachedBodyRequestWrapper request) {
        String body = request.getBody();
        if (body == null || body.isEmpty()) {
            return null;
        }
        Matcher matcher = USERNAME_PATTERN.matcher(body);
        return matcher.find() ? matcher.group(1) : null;
    }

    public void unblockIp(String clientIp) {
        blockedIpCache.invalidate(clientIp);
        log.info("IP unblocked: {}", clientIp);
    }

    public int getBlockedIpCount() {
        return (int) blockedIpCache.estimatedSize();
    }

    /**
     * Request wrapper that buffers the body so it can be read multiple times.
     */
    private static class CachedBodyRequestWrapper extends HttpServletRequestWrapper {

        private final byte[] body;

        CachedBodyRequestWrapper(HttpServletRequest request) throws IOException {
            super(request);
            this.body = request.getInputStream().readAllBytes();
        }

        String getBody() {
            return new String(body, StandardCharsets.UTF_8);
        }

        @Override
        public ServletInputStream getInputStream() {
            ByteArrayInputStream byteArrayInputStream = new ByteArrayInputStream(body);
            return new ServletInputStream() {
                @Override
                public int read() {
                    return byteArrayInputStream.read();
                }

                @Override
                public boolean isFinished() {
                    return byteArrayInputStream.available() == 0;
                }

                @Override
                public boolean isReady() {
                    return true;
                }

                @Override
                public void setReadListener(ReadListener readListener) {
                    // Not used for buffered requests
                }
            };
        }

        @Override
        public BufferedReader getReader() {
            return new BufferedReader(new InputStreamReader(getInputStream(), StandardCharsets.UTF_8));
        }
    }
}
