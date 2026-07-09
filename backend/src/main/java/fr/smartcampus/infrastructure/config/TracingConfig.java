package fr.smartcampus.infrastructure.config;

import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

@Configuration
public class TracingConfig {

    private final MeterRegistry meterRegistry;

    public TracingConfig(MeterRegistry meterRegistry) {
        this.meterRegistry = meterRegistry;
    }

    @Bean
    public OncePerRequestFilter tracingFilter() {
        return new OncePerRequestFilter() {
            @Override
            protected void doFilterInternal(HttpServletRequest request,
                                            HttpServletResponse response,
                                            FilterChain filterChain)
                    throws ServletException, IOException {

                String traceId = request.getHeader("X-Trace-Id");
                if (traceId == null || traceId.isBlank()) {
                    traceId = UUID.randomUUID().toString();
                }
                response.setHeader("X-Trace-Id", traceId);

                long startTime = System.nanoTime();
                try {
                    filterChain.doFilter(request, response);
                } finally {
                    long duration = System.nanoTime() - startTime;
                    Timer.builder("smartcampus.http.request.duration")
                            .tag("method", request.getMethod())
                            .tag("uri", normalizeUri(request.getRequestURI()))
                            .tag("status", String.valueOf(response.getStatus()))
                            .register(meterRegistry)
                            .record(duration, TimeUnit.NANOSECONDS);
                }
            }

            private String normalizeUri(String uri) {
                if (uri.startsWith("/v1/students/")) return "/v1/students/{id}";
                if (uri.startsWith("/v1/modules/")) return "/v1/modules/{id}";
                if (uri.startsWith("/v1/enseignants/")) return "/v1/enseignants/{id}";
                if (uri.startsWith("/v1/filieres/")) return "/v1/filieres/{id}";
                if (uri.startsWith("/v1/departements/")) return "/v1/departements/{id}";
                return uri;
            }

            @Override
            protected boolean shouldNotFilter(HttpServletRequest request) {
                String path = request.getRequestURI();
                return path.startsWith("/actuator") || path.startsWith("/api-docs")
                        || path.startsWith("/swagger-ui");
            }
        };
    }
}
