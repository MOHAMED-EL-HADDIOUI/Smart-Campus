# ADR-003: Multi-Tenant Strategy

**Status:** Accepted  
**Date:** 2026-07-07  
**Deciders:** SmartCampus Architecture Team

## Context

SmartCampus may serve multiple universities or departments as separate tenants, requiring data isolation and tenant-specific configuration.

## Decision

We adopt a **Shared Database, Shared Schema** multi-tenancy strategy with a `tenant_id` column on all tenant-scoped tables.

### Data Isolation

```sql
-- Every tenant-scoped table includes:
ALTER TABLE departments ADD COLUMN tenant_id BIGINT NOT NULL;
ALTER TABLE programs ADD COLUMN tenant_id BIGINT NOT NULL;
ALTER TABLE modules ADD COLUMN tenant_id BIGINT NOT NULL;

-- Row-level security
CREATE POLICY tenant_isolation ON departments
    USING (tenant_id = current_setting('app.tenant_id')::BIGINT);
```

### Tenant Context Propagation

```java
// Tenant is resolved from JWT token
@Component
public class TenantFilter implements Filter {
    @Override
    public void doFilter(ServletRequest req, ServletResponse res, FilterChain chain) {
        String tenantId = extractTenantFromToken(request);
        TenantContext.setCurrent(tenantId);
        chain.doFilter(req, res);
        TenantContext.clear();
    }
}
```

### Query Interception

All JPA queries automatically include tenant filter:

```java
@EntityListeners(TenantEntityListener.class)
@MappedSuperclass
public abstract class TenantAwareEntity {
    @Column(name = "tenant_id", nullable = false)
    private Long tenantId;
}
```

## Consequences

### Positive
- Simple data model, no schema duplication
- Shared infrastructure reduces cost
- Easy to migrate between tenants
- Transparent to application code

### Negative
- Risk of data leakage if tenant filter is missing
- Tenant-level backup/restore is complex
- Noisy neighbor risk for performance

## Security Measures

1. **Row-Level Security (RLS)** - Database-enforced tenant isolation
2. **Query Interceptor** - Application-level filter as defense-in-depth
3. **JWT Tenant Claim** - Tenant ID in authentication token
4. **Audit Logging** - Track cross-tenant access attempts

## Future Considerations

- Dedicated tenant databases for high-security tenants
- Tenant-specific feature flags
- Per-tenant rate limiting

## References

- [Multi-Tenancy Patterns - Microsoft](https://learn.microsoft.com/en-us/azure/architecture/guide/multitenant/overview/)
- [SmartCampus Security Architecture](../../SECURITY_ARCHITECTURE.md)
