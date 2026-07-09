# Deprecation Policy

SmartCampus API deprecation guidelines and procedures.

## Overview

This document outlines the official deprecation policy for the SmartCampus API. Our goal is to provide stability for existing integrations while enabling innovation and improvement.

## Principles

1. **Transparency** - Clear communication about changes
2. **Stability** - Predictable deprecation timelines
3. **Migration Support** - Tools and documentation for upgrades
4. **Backward Compatibility** - Minimize breaking changes

## Deprecation Process

### Phase 1: Announcement (12 months before sunset)

**Actions:**
- Blog post announcing deprecation
- Email notification to registered developers
- Update API documentation with deprecation notice
- Add deprecation headers to affected endpoints
- Create migration guide

**Example Announcement:**
```
API v3.1 endpoints will be deprecated on September 1, 2026, 
and sunset on March 1, 2027. Please migrate to v4.0.
```

### Phase 2: Deprecated (6 months before sunset)

**Actions:**
- API endpoints return deprecation warnings
- SDK versions display console warnings
- Documentation marked as deprecated
- Regular reminders via email

**Warning Headers:**
```http
Deprecation: true
Sunset: Sun, 01 Mar 2027 00:00:00 GMT
Link: <https://docs.smartcampus.dev/migration/v4>; rel="successor-version"
X-API-Deprecated-Version: 3.1
X-API-Current-Version: 4.0
```

### Phase 3: End of Life (Sunset)

**Actions:**
- Endpoints return 410 Gone status
- Error message directs to migration guide
- SDK versions display error
- Documentation archived

**Response:**
```http
HTTP/1.1 410 Gone
Content-Type: application/json

{
  "error": "Gone",
  "message": "API v3.1 has been sunset. Please migrate to v4.0.",
  "migrationGuide": "https://docs.smartcampus.dev/migration/v4"
}
```

## Timeline Template

| Milestone | Date | Action |
|-----------|------|--------|
| Announcement | T-12 months | Public announcement |
| Deprecated | T-6 months | Deprecation warnings |
| Last Update | T-3 months | Final maintenance release |
| Sunset | T-0 | Endpoints removed |
| Cleanup | T+3 months | Legacy code removal |

## Version Support Matrix

| Version | Support Level | Duration |
|---------|---------------|----------|
| Current | Full support | Active development |
| N-1 | Maintenance | Bug fixes, security patches |
| N-2 | Deprecated | Warnings, no new features |
| N-3+ | End of Life | Removed |

## Communication Channels

### Email Notifications

- **Announcement**: All registered developers
- **Deprecated**: Weekly reminders
- **Sunset Warning**: Daily reminders (last 7 days)

### API Headers

Every response includes version information:

```http
X-API-Version: 4.0
X-API-Deprecation-Status: current | deprecated | sunset
X-API-Sunset: 2027-01-01T00:00:00Z
```

### SDK Warnings

SDKs display warnings for deprecated versions:

```typescript
// Console output
[SmartCampus SDK] Warning: API v3.1 is deprecated.
Please migrate to v4.0. See: https://docs.smartcampus.dev/migration/v4
```

## Migration Support

### Migration Guides

Detailed guides for each version upgrade:
- v3.0 to v3.1
- v3.1 to v3.2
- v3.2 to v4.0

### Migration Tools

```bash
# Check current usage
smartcampus migrate check

# Generate migration script
smartcampus migrate generate --from v3.1 --to v4.0

# Run migration
smartcampus migrate run --script migration.js
```

### Sandbox Testing

Test migration in isolated environment:

```bash
# Create migration sandbox
smartcampus sandbox create --name "migration-test" --version v4.0

# Run tests
smartcampus test --sandbox migration-test
```

## Exceptions

### Emergency Security Patches

Security fixes may require immediate action:
- Patched version released immediately
- Deprecated version sunset accelerated
- Clear communication of urgency

### Critical Bugs

Critical bugs affecting data integrity:
- Hotfix released within 48 hours
- No deprecation period required
- Clear communication of impact

## Compliance

### Enterprise Customers

Enterprise customers receive:
- Extended deprecation notice (18 months)
- Dedicated migration support
- Custom migration timeline

### Academic Institutions

Academic institutions receive:
- Extended deprecation notice (24 months)
- Free migration assistance
- Training workshops

## Monitoring

### Deprecation Metrics

Track deprecation adoption:
- API version usage statistics
- Migration progress
- Support ticket trends

### Dashboard

Monitor deprecation status:
```
https://developer.smartcampus.dev/deprecation-dashboard
```

## Contact

For deprecation questions:
- **Email**: api@smartcampus.dev
- **Slack**: #api-versioning
- **Office Hours**: Tuesdays 10:00-11:00 UTC

---

*Last updated: July 2026*
