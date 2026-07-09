package fr.smartcampus.infrastructure.logging;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import lombok.extern.slf4j.Slf4j;
import org.slf4j.MDC;
import org.springframework.stereotype.Component;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Map;

@Component
@Slf4j
public class StructuredLogger {

    private final ObjectMapper objectMapper;

    public StructuredLogger() {
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    public void logEvent(String level, String category, String message, Map<String, Object> context) {
        Map<String, Object> structured = new LinkedHashMap<>();
        structured.put("timestamp", Instant.now().toString());
        structured.put("level", level);
        structured.put("category", category);
        structured.put("message", message);
        if (context != null) {
            structured.put("context", context);
        }
        structured.put("traceId", MDC.get("traceId"));
        structured.put("spanId", MDC.get("spanId"));
        structured.put("userId", MDC.get("userId"));

        try {
            String json = objectMapper.writeValueAsString(structured);
            log.info("{}", json);
        } catch (Exception e) {
            log.info("Structured log: category={}, message={}", category, message);
        }
    }

    public void logHttpRequest(String method, String uri, int status, long durationMs) {
        Map<String, Object> context = new LinkedHashMap<>();
        context.put("method", method);
        context.put("uri", uri);
        context.put("status", status);
        context.put("durationMs", durationMs);
        logEvent("INFO", "http_request", method + " " + uri, context);
    }

    public void logAuditEvent(String action, String resourceType, String resourceId,
                              String userId, Map<String, Object> details) {
        Map<String, Object> context = new LinkedHashMap<>();
        context.put("action", action);
        context.put("resourceType", resourceType);
        context.put("resourceId", resourceId);
        context.put("userId", userId);
        context.put("details", details);
        logEvent("INFO", "audit", action + " on " + resourceType, context);
    }

    public void logSecurityEvent(String eventType, String userId, String ip, String details) {
        Map<String, Object> context = new LinkedHashMap<>();
        context.put("eventType", eventType);
        context.put("userId", userId);
        context.put("ip", ip);
        context.put("details", details);
        logEvent("WARN", "security", eventType, context);
    }

    public void logDatabaseEvent(String operation, String entity, long durationMs, int rowsAffected) {
        Map<String, Object> context = new LinkedHashMap<>();
        context.put("operation", operation);
        context.put("entity", entity);
        context.put("durationMs", durationMs);
        context.put("rowsAffected", rowsAffected);
        logEvent("DEBUG", "database", operation + " " + entity, context);
    }
}
