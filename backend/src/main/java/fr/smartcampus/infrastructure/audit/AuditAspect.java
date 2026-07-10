package fr.smartcampus.infrastructure.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import fr.smartcampus.application.service.AuditLogService;
import fr.smartcampus.domain.entity.BaseEntity;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;

@Slf4j
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogService auditLogService;
    private final ObjectMapper objectMapper;

    public AuditAspect(AuditLogService auditLogService) {
        this.auditLogService = auditLogService;
        this.objectMapper = new ObjectMapper();
        this.objectMapper.registerModule(new JavaTimeModule());
        this.objectMapper.disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    }

    @Pointcut("execution(* fr.smartcampus.application.service.*.create*(..))")
    public void createMethods() {}

    @Pointcut("execution(* fr.smartcampus.application.service.*.update*(..))")
    public void updateMethods() {}

    @Pointcut("execution(* fr.smartcampus.application.service.*.delete*(..))")
    public void deleteMethods() {}

    @Around("createMethods()")
    public Object auditCreate(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        if (result != null) {
            String entityName = result.getClass().getSimpleName();
            Long entityId = extractId(result);
            String newValues = serializeToJson(result);
            logAudit("CREATE", entityName, entityId, null, newValues);
        }
        return result;
    }

    @Around("updateMethods()")
    public Object auditUpdate(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        String entityName = "";
        Long entityId = null;
        Object oldEntity = null;

        if (args.length > 0 && args[0] instanceof Long id) {
            entityId = id;
        }

        if (args.length > 1) {
            entityName = args[1].getClass().getSimpleName();
        }

        if (entityId != null && !entityName.isEmpty()) {
            oldEntity = findEntityById(joinPoint, entityId);
        }

        Object result = joinPoint.proceed();

        if (result != null) {
            String newValues = serializeToJson(result);
            String oldValues = oldEntity != null ? serializeToJson(oldEntity) : null;
            String actualEntityName = result.getClass().getSimpleName();
            logAudit("UPDATE", actualEntityName, extractId(result), oldValues, newValues);
        }
        return result;
    }

    @Around("deleteMethods()")
    public Object auditDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        Long entityId = null;
        String entityName = extractEntityNameFromMethod(joinPoint);

        if (args.length > 0 && args[0] instanceof Long id) {
            entityId = id;
        }

        Object oldEntity = null;
        if (entityId != null) {
            oldEntity = findEntityById(joinPoint, entityId);
        }

        Object result = joinPoint.proceed();
        String oldValues = oldEntity != null ? serializeToJson(oldEntity) : null;
        logAudit("DELETE", entityName, entityId, oldValues, null);
        return result;
    }

    private void logAudit(String action, String entityName, Long entityId,
                          String oldValues, String newValues) {
        String performedBy = getCurrentUsername();
        String ipAddress = getClientIpAddress();

        auditLogService.log(action, entityName, entityId, oldValues, newValues, performedBy, ipAddress);
        log.info("Audit: {} on {}[{}] by {} from {}", action, entityName, entityId, performedBy, ipAddress);
    }

    private String getCurrentUsername() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication != null && authentication.isAuthenticated()) {
            return authentication.getName();
        }
        return "system";
    }

    private String getClientIpAddress() {
        try {
            ServletRequestAttributes attributes = (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attributes != null) {
                HttpServletRequest request = attributes.getRequest();
                String xForwardedFor = request.getHeader("X-Forwarded-For");
                if (xForwardedFor != null && !xForwardedFor.isEmpty()) {
                    return xForwardedFor.split(",")[0].trim();
                }
                return request.getRemoteAddr();
            }
        } catch (Exception e) {
            log.warn("Could not determine client IP address", e);
        }
        return "unknown";
    }

    private String serializeToJson(Object object) {
        try {
            return objectMapper.writeValueAsString(object);
        } catch (Exception e) {
            log.error("Failed to serialize object to JSON", e);
            return "{}";
        }
    }

    private Long extractId(Object entity) {
        if (entity instanceof BaseEntity baseEntity) {
            try {
                Method getIdMethod = entity.getClass().getMethod("getId");
                Object id = getIdMethod.invoke(entity);
                if (id instanceof Long longId) {
                    return longId;
                }
            } catch (Exception e) {
                log.debug("Could not extract ID from entity of type {}", entity.getClass().getSimpleName(), e);
            }
        }
        return null;
    }

    /**
     * Finds the entity before modification using the service's getById method.
     * Falls back to reflection-based discovery if no cached approach works.
     */
    private Object findEntityById(ProceedingJoinPoint joinPoint, Long entityId) {
        try {
            Object target = joinPoint.getTarget();
            try {
                Method getByIdMethod = target.getClass().getMethod("getById", Long.class);
                return getByIdMethod.invoke(target, entityId);
            } catch (NoSuchMethodException e) {
                try {
                    Method findByIdMethod = target.getClass().getMethod("findById", Long.class);
                    Object result = findByIdMethod.invoke(target, entityId);
                    if (result instanceof java.util.Optional<?> opt) {
                        return opt.orElse(null);
                    }
                    return result;
                } catch (NoSuchMethodException e2) {
                    log.debug("Service {} has no getById/findById method; audit will skip old values",
                            target.getClass().getSimpleName());
                    return null;
                }
            }
        } catch (Exception e) {
            log.debug("Could not find entity before operation on {}", entityId, e);
            return null;
        }
    }

    private String extractEntityNameFromMethod(ProceedingJoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String serviceName = joinPoint.getTarget().getClass().getSimpleName();
        return serviceName.replace("Service", "");
    }
}
