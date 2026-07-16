package fr.smartcampus.infrastructure.tenant;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.stereotype.Component;

/**
 * AOP aspect that automatically enables the Hibernate tenant filter
 * for all service methods that access the database.
 */
@Aspect
@Component
@RequiredArgsConstructor
@Slf4j
public class TenantFilterAspect {

    private final TenantFilter tenantFilter;

    /**
     * Around advice that enables the tenant filter before service method execution
     * and disables it after execution completes.
     */
    @Around("execution(* fr.smartcampus.application.service.*.*(..))")
    public Object manageTenantFilter(ProceedingJoinPoint joinPoint) throws Throwable {
        boolean wasEnabled = tenantFilter.isEnabled();

        try {
            // Enable tenant filter if a tenant context is set
            if (TenantContext.isSet() && !wasEnabled) {
                tenantFilter.enableFilter();
            }

            // Execute the service method
            return joinPoint.proceed();
        } finally {
            // Disable tenant filter only if we enabled it
            if (!wasEnabled && tenantFilter.isEnabled()) {
                tenantFilter.disableFilter();
            }
        }
    }
}
