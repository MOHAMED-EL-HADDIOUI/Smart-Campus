# Migration Guide: v3.x to v4.0

Comprehensive guide for migrating from SmartCampus API v3.x to v4.0.

## Overview

SmartCampus API v4.0 introduces significant improvements including:
- Simplified authentication with refresh tokens
- Consistent English naming across all endpoints
- Enhanced pagination with 0-indexed pages
- Improved error response format
- New SDK implementations

## Pre-Migration Checklist

- [ ] Review breaking changes
- [ ] Update SDK to v4.0
- [ ] Test in sandbox environment
- [ ] Update authentication logic
- [ ] Update entity references
- [ ] Update pagination handling
- [ ] Run integration tests
- [ ] Deploy to production

## Authentication Changes

### v3.x (Single Token)

```typescript
// Before
const auth = await client.login('user', 'pass');
const token = auth.token; // Single token
```

### v4.0 (Access + Refresh Tokens)

```typescript
// After
const auth = await client.authenticate('user', 'pass');
const accessToken = auth.accessToken;   // Access token
const refreshToken = auth.refreshToken; // Refresh token (new)

// Token refresh is automatic in v4.0 SDKs
// But you can also handle it manually:
await client.refreshAccessToken();
```

### Token Expiration

v4.0 tokens have configurable expiration:
- **Access Token**: 24 hours (default)
- **Refresh Token**: 30 days (default)

## Endpoint Changes

### URL Structure

| v3.x | v4.0 |
|------|------|
| `/departements` | `/departments` |
| `/filieres` | `/programs` |
| `/enseignants` | `/teachers` |
| `/annees-universitaires` | `/academic-years` |
| `/periodes` | `/periods` |
| `/reunions` | `/meetings` |
| `/affectations-enseignement` | `/teaching-assignments` |

### Filter Parameters

| v3.x | v4.0 |
|------|------|
| `?departement_id=1` | `?departmentId=1` |
| `?filiere_id=1` | `?programId=1` |
| `?enseignant_id=1` | `?teacherId=1` |
| `?accreditation_id=1` | `?accreditationId=1` |

### Path Parameters

| v3.x | v4.0 |
|------|------|
| `/filieres/by-departement/{id}` | `/programs/by-department/{id}` |
| `/enseignants/permanent` | `/teachers/permanent` |
| `/enseignants/vacataire` | `/teachers/adjunct` |

## Response Format Changes

### Pagination

**v3.x:**
```json
{
  "data": [...],
  "total": 100,
  "page": 1,
  "per_page": 20
}
```

**v4.0:**
```json
{
  "content": [...],
  "totalElements": 100,
  "page": 0,
  "size": 20,
  "totalPages": 5
}
```

**Key Changes:**
- `data` → `content`
- `total` → `totalElements`
- `page` starts at 0 (not 1)
- `per_page` → `size`
- Added `totalPages`

### Error Responses

**v3.x:**
```json
{
  "error": "Not Found",
  "message": "Resource not found"
}
```

**v4.0:**
```json
{
  "timestamp": "2026-07-01T10:00:00Z",
  "status": 404,
  "error": "Not Found",
  "message": "Resource not found with id: 123",
  "path": "/departments/123"
}
```

**Key Changes:**
- Added `timestamp`
- Added `status` code
- Added `path`
- More descriptive `message`

### Entity Fields

**v3.x:**
```json
{
  "id": 1,
  "nom": "Informatique",
  "date_creation": "2024-01-01",
  "date_modification": "2024-06-15"
}
```

**v4.0:**
```json
{
  "id": 1,
  "nom": "Informatique",
  "createdAt": "2024-01-01T00:00:00Z",
  "updatedAt": "2024-06-15T00:00:00Z"
}
```

**Key Changes:**
- `date_creation` → `createdAt`
- `date_modification` → `updatedAt`
- ISO 8601 format with timezone

## SDK Migration

### TypeScript

```typescript
// Before (v3.x)
import { SmartCampusClient } from '@smartcampus/sdk-v3';

const client = new SmartCampusClient({
  baseUrl: 'https://api.smartcampus.dev/v3/api',
  token: 'your-token'
});

// After (v4.0)
import { SmartCampusClient } from '@smartcampus/sdk';

const client = new SmartCampusClient({
  baseUrl: 'https://api.smartcampus.dev/api' // v4 is default
});

// Authenticate (token is now managed automatically)
await client.authenticate('username', 'password');
```

### Python

```python
# Before (v3.x)
from smartcampus_v3 import SmartCampusClient

client = SmartCampusClient(
    base_url='https://api.smartcampus.dev/v3/api',
    token='your-token'
)

# After (v4.0)
from smartcampus import SmartCampusClient

client = SmartCampusClient(
    base_url='https://api.smartcampus.dev/api'
)

# Authenticate
client.authenticate('username', 'password')
```

### Java

```java
// Before (v3.x)
import fr.smartcampus.sdk.v3.SmartCampusSDK;

SmartCampusSDK client = SmartCampusSDK.builder()
    .baseUrl("https://api.smartcampus.dev/v3/api")
    .token("your-token")
    .build();

// After (v4.0)
import fr.smartcampus.sdk.SmartCampusSDK;

SmartCampusSDK client = SmartCampusSDK.builder()
    .baseUrl("https://api.smartcampus.dev/api")
    .build();

// Authenticate
client.authenticate("username", "password");
```

## Code Examples

### Listing Departments

```typescript
// v3.x
const response = await client.get('/departements?page=1&per_page=10');
const departments = response.data;
const total = response.total;

// v4.0
const response = await client.getDepartments(0, 10); // 0-indexed page
const departments = response.content;
const total = response.totalElements;
```

### Creating a Department

```typescript
// v3.x
const response = await client.post('/departements', {
  nom: 'Computer Science'
});

// v4.0
const department = await client.createDepartment({
  nom: 'Computer Science'
});
```

### Searching Teachers

```typescript
// v3.x
const response = await client.get('/enseignants/search?q=Smith');

// v4.0
const teachers = await client.searchTeachers('Smith');
```

### Error Handling

```typescript
// v3.x
try {
  await client.get('/departements/999');
} catch (error) {
  console.log(error.message);
}

// v4.0
import { SmartCampusError } from '@smartcampus/sdk';

try {
  await client.getDepartment(999);
} catch (error) {
  if (error instanceof SmartCampusError) {
    console.log(error.statusCode);
    console.log(error.message);
  }
}
```

## Testing Migration

### 1. Update Test Configuration

```typescript
// test/config.ts
export const TEST_CONFIG = {
  v3: {
    baseUrl: 'https://staging-api.smartcampus.dev/v3/api',
    // ... v3 credentials
  },
  v4: {
    baseUrl: 'https://staging-api.smartcampus.dev/api',
    // ... v4 credentials
  }
};
```

### 2. Run Parallel Tests

```typescript
// test/departments.test.ts
import { SmartCampusClient } from '@smartcampus/sdk';

describe('Department Migration', () => {
  let v4Client: SmartCampusClient;

  beforeAll(async () => {
    v4Client = new SmartCampusClient({
      baseUrl: TEST_CONFIG.v4.baseUrl
    });
    await v4Client.authenticate('test_user', 'test_pass');
  });

  test('should list departments with pagination', async () => {
    const response = await v4Client.getDepartments(0, 10);
    expect(response.content).toBeDefined();
    expect(response.page).toBe(0);
    expect(response.size).toBe(10);
  });
});
```

### 3. Validate Response Formats

```typescript
test('response format matches v4 spec', async () => {
  const response = await v4Client.getDepartments();
  
  // Check new field names
  expect(response).toHaveProperty('content');
  expect(response).toHaveProperty('totalElements');
  expect(response).toHaveProperty('page');
  expect(response).toHaveProperty('size');
  expect(response).toHaveProperty('totalPages');
  
  // Verify 0-indexed pagination
  expect(response.page).toBeGreaterThanOrEqual(0);
});
```

## Rollback Plan

If issues arise during migration:

### 1. Maintain v3.x Endpoint

v3.x endpoints remain available until sunset date:
```
https://api.smartcampus.dev/v3/departments
```

### 2. SDK Version Switch

```typescript
// Quick rollback
const client = new SmartCampusClient({
  baseUrl: 'https://api.smartcampus.dev/v3/api'
});
```

### 3. Feature Flags

```typescript
const useV4 = process.env.USE_API_V4 === 'true';

const client = new SmartCampusClient({
  baseUrl: useV4 
    ? 'https://api.smartcampus.dev/api'
    : 'https://api.smartcampus.dev/v3/api'
});
```

## Common Issues

### Issue: 401 Unauthorized

**Cause:** Token format changed between versions

**Solution:**
```typescript
// Re-authenticate with v4 credentials
await client.authenticate('username', 'password');
```

### Issue: Pagination Returns Empty

**Cause:** Page indexing changed (1-based to 0-based)

**Solution:**
```typescript
// v3.x: page=1 for first page
// v4.0: page=0 for first page
const response = await client.getDepartments(0, 10);
```

### Issue: 404 Not Found

**Cause:** Endpoint URL changed

**Solution:**
```typescript
// v3.x: /filieres
// v4.0: /programs
const programs = await client.getPrograms();
```

## Migration Script

Automated migration script:

```javascript
// migrate.js
const fs = require('fs');

const migrationMap = {
  // Endpoint mappings
  '/departements': '/departments',
  '/filieres': '/programs',
  '/enseignants': '/teachers',
  '/annees-universitaires': '/academic-years',
  '/periodes': '/periods',
  '/reunions': '/meetings',
  '/affectations-enseignement': '/teaching-assignments',
  
  // Parameter mappings
  'departement_id': 'departmentId',
  'filiere_id': 'programId',
  'enseignant_id': 'teacherId',
  'accreditation_id': 'accreditationId',
};

function migrateEndpoint(path) {
  let migrated = path;
  
  for (const [old, newPath] of Object.entries(migrationMap)) {
    migrated = migrated.replace(old, newPath);
  }
  
  return migrated;
}

// Export for use in your application
module.exports = { migrateEndpoint };
```

## Support

For migration assistance:
- **Email**: migration@smartcampus.dev
- **Slack**: #migration-help
- **Office Hours**: Thursdays 14:00-15:00 UTC

## Additional Resources

- [API Reference](../../API_REFERENCE.md)
- [SDK Documentation](../../PLATFORM_SDK.md)
- [Sandbox Environment](../../developer-portal/sandbox.md)

---

*Last updated: July 2026*
