package fr.smartcampus.infrastructure.audit;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import fr.smartcampus.application.service.AuditLogService;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.annotation.Pointcut;
import org.springframework.data.repository.CrudRepository;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import java.lang.reflect.Method;
import java.util.Optional;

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

        if (args.length > 0 && args[0] instanceof Long) {
            entityId = (Long) args[0];
        }

        if (args.length > 1) {
            entityName = args[1].getClass().getSimpleName();
        }

        if (entityId != null && !entityName.isEmpty()) {
            oldEntity = findEntity(joinPoint, entityId);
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

        if (args.length > 0 && args[0] instanceof Long) {
            entityId = (Long) args[0];
        }

        Object oldEntity = null;
        if (entityId != null) {
            oldEntity = findEntity(joinPoint, entityId);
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
        try {
            Method getIdMethod = entity.getClass().getMethod("getId");
            Object id = getIdMethod.invoke(entity);
            if (id instanceof Long) {
                return (Long) id;
            }
        } catch (Exception e) {
            log.debug("Could not extract ID from entity", e);
        }
        return null;
    }

    private Object findEntity(ProceedingJoinPoint joinPoint, Long entityId) {
        try {
            Object target = joinPoint.getTarget();
            Method[] methods = target.getClass().getMethods();
            for (Method method : methods) {
                if (method.getName().equals("getById") && method.getParameterCount() == 1) {
                    method.setAccessible(true);
                    Object result = method.invoke(target, entityId);
                    if (result instanceof Optional) {
                        return ((Optional<?>) result).orElse(null);
                    }
                    return result;
                }
            }
        } catch (Exception e) {
            log.debug("Could not find entity before operation", e);
        }
        return null;
    }

    private String extractEntityNameFromMethod(ProceedingJoinPoint joinPoint) {
        String methodName = joinPoint.getSignature().getName();
        String serviceName = joinPoint.getTarget().getClass().getSimpleName();
        return serviceName.replace("Service", "");
    }
}
