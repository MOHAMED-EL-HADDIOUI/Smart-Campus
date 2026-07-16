package fr.smartcampus.infrastructure.tenant;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * Interceptor that extracts tenant information from the request
 * and sets it in the TenantContext for the duration of the request.
 */
@Component
@RequiredArgsConstructor
@Slf4j
public class TenantInterceptor implements HandlerInterceptor {

    private static final String TENANT_HEADER = "X-Tenant-ID";
    private static final String TENANT_QUERY_PARAM = "tenantId";

    @Override
    public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) {
        // Extract tenant ID from header or query parameter
        String tenantIdStr = request.getHeader(TENANT_HEADER);
        if (tenantIdStr == null || tenantIdStr.isBlank()) {
            tenantIdStr = request.getParameter(TENANT_QUERY_PARAM);
        }

        if (tenantIdStr != null && !tenantIdStr.isBlank()) {
            try {
                Long tenantId = Long.parseLong(tenantIdStr);
                TenantContext.setTenantId(tenantId);
                log.debug("Tenant context set for request: {}", tenantId);
            } catch (NumberFormatException e) {
                log.warn("Invalid tenant ID format: {}", tenantIdStr);
                response.setStatus(HttpServletResponse.SC_BAD_REQUEST);
                return false;
            }
        }

        return true;
    }

    @Override
    public void afterCompletion(HttpServletRequest request, HttpServletResponse response,
                                Object handler, Exception ex) {
        // Clear tenant context to prevent memory leaks
        TenantContext.clear();
    }
}
