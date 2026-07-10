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
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

@Component
@Slf4j
public class RateLimitFilter extends OncePerRequestFilter {

    private static final int LOGIN_MAX_REQUESTS = 5;
    private static final int REGISTER_MAX_REQUESTS = 3;
    private static final long RATE_LIMIT_WINDOW_MINUTES = 1;

    private final Cache<String, AtomicInteger> loginCache;
    private final Cache<String, AtomicInteger> registerCache;

    public RateLimitFilter() {
        this.loginCache = Caffeine.newBuilder()
                .expireAfterWrite(RATE_LIMIT_WINDOW_MINUTES, TimeUnit.MINUTES)
                .maximumSize(10000)
                .build();

        this.registerCache = Caffeine.newBuilder()
                .expireAfterWrite(RATE_LIMIT_WINDOW_MINUTES, TimeUnit.MINUTES)
                .maximumSize(5000)
                .build();
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {

        String clientIp = getClientIp(request);
        String requestUri = request.getRequestURI();

        if (requestUri.endsWith("/v1/auth/login")) {
            if (!isAllowed(clientIp, LOGIN_MAX_REQUESTS, loginCache)) {
                response.setStatus(HttpStatus.TOO_MANY_REQUESTS.value());
                response.setContentType("application/json");
                response.getWriter().write("{\"error\":\"Too many login attempts. Please try again later.\"}");
                return;
            }
        } else if (requestUri.endsWith("/v1/auth/register")) {
            if (!isAllowed(clientIp + ":register", REGISTER_MAX_REQUESTS, registerCache)) {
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

    private String getClientIp(HttpServletRequest request) {
        String xForwardedFor = request.getHeader("X-Forwarded-For");
        if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
            return xForwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }
}
