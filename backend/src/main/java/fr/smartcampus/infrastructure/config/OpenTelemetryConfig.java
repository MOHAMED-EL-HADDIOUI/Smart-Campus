package fr.smartcampus.infrastructure.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.MDC;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.Order;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Configuration
public class OpenTelemetryConfig {

    private final MeterRegistry meterRegistry;

    public OpenTelemetryConfig(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @Bean
    @Order(Ordered.HIGHEST_PRECEDENCE + 1)
    public OncePerRequestFilter openTelemetryFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain filterChain)
                    throws ServletException, IOException {

                // Generate or extract trace context
                String traceId = request.getHeader("traceparent");
                if (traceId == null || traceId.isBlank()) {
                    traceId = request.getHeader("X-Trace-Id");
                }
                if (traceId == null || traceId.isBlank()) {
                    traceId = UUID.randomUUID().toString();
                }

                String spanId = UUID.randomUUID().toString().substring(0, 16);

                // Set MDC for structured logging
                MDC.put("trace_id", traceId);
                MDC.put("span_id", spanId);
                MDC.put("service.name", "smartcampus-backend");
                MDC.put("service.version", "2.0.0");

                // Set response headers
                response.setHeader("X-Trace-Id", traceId);
                response.setHeader("X-Span-Id", spanId);

                long startTime = System.nanoTime();
                try {
                    filterChain.doFilter(request, response);
                } finally {
                    long duration = System.nanoTime() - startTime;

                    // Record metrics with trace context
                    Timer.builder("http.server.requests")
                            .tag("method", request.getMethod())
                            .tag("uri", normalizeUri(request.getRequestURI()))
                            .tag("status", String.valueOf(response.getStatus()))
                            .tag("trace_id", traceId)
                            .register(meterRegistry)
                            .record(duration, TimeUnit.NANOSECONDS);

                    // Clear MDC
                    MDC.clear();
                }
            }

            private String normalizeUri(String uri) {
                // Normalize path variables to prevent metric cardinality explosion
                if (uri.matches("/v1/students/\\d+")) return "/v1/students/{id}";
                if (uri.matches("/v1/modules/\\d+")) return "/v1/modules/{id}";
                if (uri.matches("/v1/enseignants/\\d+")) return "/v1/enseignants/{id}";
                if (uri.matches("/v1/filieres/\\d+")) return "/v1/filieres/{id}";
                if (uri.matches("/v1/departements/\\d+")) return "/v1/departements/{id}";
                if (uri.matches("/v1/grades/\\d+")) return "/v1/grades/{id}";
                if (uri.matches("/v1/exams/\\d+")) return "/v1/exams/{id}";
                if (uri.matches("/v1/users/\\d+")) return "/v1/users/{id}";
                return uri;
            }

            @Override
            protected boolean shouldNotFilter(HttpServletRequest request) {
                String path = request.getRequestURI();
                return path.startsWith("/actuator") ||
                       path.startsWith("/api-docs") ||
                       path.startsWith("/swagger-ui") ||
                       path.endsWith(".ico") ||
                       path.endsWith(".png");
            }
        };
    }
}
