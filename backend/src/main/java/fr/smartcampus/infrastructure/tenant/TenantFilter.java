package fr.smartcampus.infrastructure.tenant;

import jakarta.persistence.EntityManager;
import jakarta.persistence.EntityManagerFactory;
import jakarta.persistence.PersistenceContext;
import org.hibernate.Filter;
import org.hibernate.Session;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Hibernate filter for row-level multi-tenancy.
 * Automatically filters database queries by tenant_id column.
 */
@Component
public class TenantFilter {

    @PersistenceContext
    private EntityManager entityManager;

    /**
     * Enable the tenant filter on the current Hibernate session.
     * If no tenant context is set, the filter is not applied.
     */
    public void enableFilter() {
        Optional<Long> tenantId = TenantContext.getTenantId();
        if (tenantId.isPresent()) {
            Session session = entityManager.unwrap(Session.class);
            Filter filter = session.enableFilter("tenantFilter");
            filter.setParameter("tenantId", tenantId.get());
        }
    }

    /**
     * Disable the tenant filter on the current Hibernate session.
     */
    public void disableFilter() {
        Session session = entityManager.unwrap(Session.class);
        session.disableFilter("tenantFilter");
    }

    /**
     * Check if tenant filter is currently enabled.
     */
    public boolean isEnabled() {
        Session session = entityManager.unwrap(Session.class);
        return session.getEnabledFilter("tenantFilter") != null;
    }
}
