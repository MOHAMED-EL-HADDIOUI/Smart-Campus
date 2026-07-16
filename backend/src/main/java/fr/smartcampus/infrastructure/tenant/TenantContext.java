package fr.smartcampus.infrastructure.tenant;

import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Thread-local holder for the current tenant context.
 * Used to store and retrieve the current tenant ID throughout the request lifecycle.
 */
@Component
public class TenantContext {

    private static final ThreadLocal<Long> CURRENT_TENANT_ID = new ThreadLocal<>();
    private static final ThreadLocal<String> CURRENT_TENANT_CODE = new ThreadLocal<>();

    /**
     * Set the current tenant ID for this request.
     */
    public static void setTenantId(Long tenantId) {
        CURRENT_TENANT_ID.set(tenantId);
    }

    /**
     * Get the current tenant ID.
     * @return Optional containing the tenant ID, or empty if not set.
     */
    public static Optional<Long> getTenantId() {
        return Optional.ofNullable(CURRENT_TENANT_ID.get());
    }

    /**
     * Get the current tenant ID, throwing an exception if not set.
     * @return The tenant ID.
     * @throws IllegalStateException if no tenant context is set.
     */
    public static Long getRequiredTenantId() {
        return CURRENT_TENANT_ID.get();
    }

    /**
     * Set the current tenant code for this request.
     */
    public static void setTenantCode(String tenantCode) {
        CURRENT_TENANT_CODE.set(tenantCode);
    }

    /**
     * Get the current tenant code.
     * @return Optional containing the tenant code, or empty if not set.
     */
    public static Optional<String> getTenantCode() {
        return Optional.ofNullable(CURRENT_TENANT_CODE.get());
    }

    /**
     * Clear the current tenant context.
     * Should be called at the end of each request to prevent memory leaks.
     */
    public static void clear() {
        CURRENT_TENANT_ID.remove();
        CURRENT_TENANT_CODE.remove();
    }

    /**
     * Check if a tenant context is currently set.
     */
    public static boolean isSet() {
        return CURRENT_TENANT_ID.get() != null;
    }
}
