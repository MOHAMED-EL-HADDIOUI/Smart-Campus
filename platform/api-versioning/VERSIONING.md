# API Versioning Strategy

SmartCampus API versioning policy and migration guidelines.

## Overview

SmartCampus follows a semantic versioning strategy for API releases to ensure backward compatibility and provide clear migration paths.

## Version Format

```
v{major}.{minor}.{patch}
```

- **Major**: Breaking changes, new resource structures, removed endpoints
- **Minor**: New features, new endpoints, backward-compatible changes
- **Patch**: Bug fixes, performance improvements, documentation updates

## Current Versions

| Version | Status | Sunset Date |
|---------|--------|-------------|
| v4.0 | Current | N/A |
| v3.2 | Maintenance | 2027-01-01 |
| v3.1 | Deprecated | 2026-09-01 |
| v3.0 | End of Life | 2026-06-01 |
| v2.x | End of Life | 2025-12-01 |

## Version Selection

### URL Path Versioning (Recommended)

```
https://api.smartcampus.dev/v4/departments
https://api.smartcampus.dev/v3/departements
```

### Header Versioning

```http
Accept: application/json; version=4.0
X-API-Version: 4.0
```

### Query Parameter Versioning

```
https://api.smartcampus.dev/departments?api-version=4.0
```

## Deprecation Policy

### Timeline

1. **Announcement**: 12 months before deprecation
2. **Deprecated**: 6 months with warnings
3. **End of Life**: Removed from API

### Warning Headers

Deprecated endpoints include warning headers:

```http
Deprecation: true
Sunset: Sat, 01 Jan 2027 00:00:00 GMT
Link: <https://docs.smartcampus.dev/migration/v4>; rel="successor-version"
```

### SDK Support

SDKs automatically handle version selection and display deprecation warnings:

```typescript
// SDK shows warning in console
const client = new SmartCampusClient({
  baseUrl: 'https://api.smartcampus.dev/api',
  version: '3.1' // Deprecated - will show warning
});
```

## Breaking Changes

The following are considered breaking changes:

- Removing endpoints
- Changing request/response structures
- Changing authentication methods
- Modifying error response formats
- Changing pagination structures
- Removing fields from responses
- Changing field types

## Non-Breaking Changes

The following are NOT considered breaking changes:

- Adding new endpoints
- Adding optional request parameters
- Adding new fields to responses
- Adding new enum values
- Adding new response codes
- Performance improvements

## Migration Guides

### v3.x to v4.0

#### Authentication Changes

**Before (v3.x):**
```json
POST /auth/login
{
  "username": "user",
  "password": "pass"
}

Response:
{
  "token": "eyJhbGciOiJIUzI1NiJ9...",
  "type": "Bearer"
}
```

**After (v4.0):**
```json
POST /auth/login
{
  "username": "user",
  "password": "pass"
}

Response:
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000
}
```

#### Pagination Changes

**Before (v3.x):**
```json
{
  "data": [...],
  "total": 100,
  "page": 1,
  "per_page": 20
}
```

**After (v4.0):**
```json
{
  "content": [...],
  "totalElements": 100,
  "page": 0,
  "size": 20,
  "totalPages": 5
}
```

Note: Pages are now 0-indexed.

#### Entity Naming

**Before (v3.x):**
```
GET /departements
GET /filieres
GET /enseignants
```

**After (v4.0):**
```
GET /departments (v3.x endpoint still available)
GET /programs (v4.0 naming)
GET /teachers (v4.0 naming)
```

#### Filter Parameters

**Before (v3.x):**
```
GET /filieres?departement_id=1
```

**After (v4.0):**
```
GET /programs?departmentId=1
GET /programs/by-department/1
```

### SDK Migration

#### TypeScript

```typescript
// Before (v3.x)
const client = new SmartCampusClient({
  baseUrl: 'https://api.smartcampus.dev/v3/api',
  version: '3.x'
});

// After (v4.0)
const client = new SmartCampusClient({
  baseUrl: 'https://api.smartcampus.dev/v4/api'
  // v4 is the default
});
```

#### Python

```python
# Before (v3.x)
client = SmartCampusClient(
    base_url='https://api.smartcampus.dev/v3/api',
    version='3.x'
)

# After (v4.0)
client = SmartCampusClient(
    base_url='https://api.smartcampus.dev/v4/api'
)
```

#### Java

```java
// Before (v3.x)
SmartCampusSDK client = SmartCampusSDK.builder()
    .baseUrl("https://api.smartcampus.dev/v3/api")
    .version("3.x")
    .build();

// After (v4.0)
SmartCampusSDK client = SmartCampusSDK.builder()
    .baseUrl("https://api.smartcampus.dev/v4/api")
    .build();
```

## Version Lifecycle

```
┌─────────────────────────────────────────────────────────────────┐
│                        API VERSION LIFECYCLE                     │
├─────────────────────────────────────────────────────────────────┤
│                                                                  │
│  Release ──► Current ──► Maintenance ──► Deprecated ──► EOL     │
│     │           │             │              │            │       │
│     │           │             │              │            │       │
│  New features  Bug fixes   Security      Migration    Removed   │
│  announced     only        patches       warnings     from API  │
│                                                                  │
│  Duration:    12 months   6 months      6 months    Permanent   │
│                                                                  │
└─────────────────────────────────────────────────────────────────┘
```

## Version Negotiation

### Client Request

```http
GET /departments
Accept: application/json
X-API-Version: 4.0
```

### Server Response

```http
HTTP/1.1 200 OK
Content-Type: application/json
X-API-Version: 4.0
X-API-Deprecated: false
```

### Fallback Behavior

If the requested version is not available:

1. Server responds with the closest lower version
2. Includes `X-API-Version` header indicating actual version
3. Includes deprecation warnings if applicable

```http
HTTP/1.1 200 OK
Content-Type: application/json
X-API-Version: 3.2
X-API-Deprecated: true
Deprecation: true
Sunset: Sat, 01 Jan 2027 00:00:00 GMT
```

## Best Practices

### For API Consumers

1. **Always specify version** - Don't rely on defaults
2. **Check deprecation headers** - Monitor for sunset warnings
3. **Test migration early** - Use sandbox environment
4. **Update SDKs** - Keep client libraries current
5. **Handle version negotiation** - Implement fallback logic

### For API Providers

1. **Announce early** - Give 12+ months notice
2. **Document changes** - Clear migration guides
3. **Maintain compatibility** - Don't break existing clients
4. **Provide tools** - SDKs, CLI, and migration scripts
5. **Communicate regularly** - Blog posts, emails, changelogs

## Changelog

### v4.0.0 (July 2026)

- New authentication flow with refresh tokens
- Simplified pagination (0-indexed pages)
- Consistent English naming for all endpoints
- Enhanced error response format
- Added webhook support
- New SDK implementations (Java, TypeScript, Python, .NET, Go)

### v3.2.0 (March 2026)

- Bug fixes and performance improvements
- Added export endpoints (PDF, Excel, CSV)
- Enhanced search functionality

### v3.1.0 (September 2025)

- Added bulk operations
- Added audit logging
- Enhanced notification system

### v3.0.0 (June 2025)

- Initial REST API release
- JWT authentication
- Pagination support
- Role-based access control

---

*Last updated: July 2026*
