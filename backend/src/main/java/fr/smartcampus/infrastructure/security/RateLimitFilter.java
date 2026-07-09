package fr.smartcampus.infrastructure.security;

import fr.smartcampus.domain.entity.RateLimitRequest;
import fr.smartcampus.infrastructure.persistence.repository.RateLimitRequestRepository;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int LOGIN_MAX_REQUESTS = 5;
    private static final int REGISTER_MAX_REQUESTS = 3;
    private static final long RATE_LIMIT_WINDOW_MS = 60_000; // 1 minute
    private static final long CLEANUP_INTERVAL_MS = 300_000; // 5 minutes

    private final RateLimitRequestRepository rateLimitRepository;

    private volatile long lastCleanupTime = 0;

    @Override
    @Transactional
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String clientIp = getClientIp(request);
        String requestUri = request.getRequestURI();

        cleanupExpiredEntries();

        if (requestUri.endsWith("/v1/auth/login")) {
            if (!isAllowed(clientIp, LOGIN_MAX_REQUESTS)) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Too many login attempts. Please try again later.\"}");
                return;
            }
        } else if (requestUri.endsWith("/v1/auth/register")) {
            if (!isAllowed(clientIp + ":register", REGISTER_MAX_REQUESTS)) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Too many registration attempts. Please try again later.\"}");
                return;
            }
        }

        filterChain.doFilter(request, response);
    }

    private boolean isAllowed(String key, int maxRequests) {
        long now = System.currentTimeMillis();
        long windowStart = now - (now % RATE_LIMIT_WINDOW_MS);

        Optional<RateLimitRequest> existing = rateLimitRepository.findByClientKeyAndWindowStart(key, windowStart);

        if (existing.isEmpty()) {
            rateLimitRepository.save(RateLimitRequest.builder()
                    .clientKey(key)
                    .windowStart(windowStart)
                    .requestCount(1)
                    .createdAt(now)
                    .expiresAt(windowStart + RATE_LIMIT_WINDOW_MS)
                    .build());
            return true;
        }

        RateLimitRequest entry = existing.get();
        if (entry.getRequestCount() >= maxRequests) {
            return false;
        }

        entry.setRequestCount(entry.getRequestCount() + 1);
        rateLimitRepository.save(entry);
        return true;
    }

    private void cleanupExpiredEntries() {
        long now = System.currentTimeMillis();
        if (now - lastCleanupTime > CLEANUP_INTERVAL_MS) {
            lastCleanupTime = now;
            rateLimitRepository.deleteExpired(now);
        }
    }

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
