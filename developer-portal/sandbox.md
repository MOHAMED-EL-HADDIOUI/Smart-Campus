# Developer Sandbox

A safe, isolated environment for testing your SmartCampus integrations.

## Overview

The Developer Sandbox provides a fully functional SmartCampus environment for development and testing. It includes:

- **Test Data** - Pre-populated with realistic academic data
- **Isolated Environment** - Your changes don't affect production
- **API Access** - Full access to all API endpoints
- **Reset Capability** - Reset to initial state at any time

## Getting Started

### 1. Create Sandbox

```bash
# Using CLI
smartcampus sandbox create --name "my-dev-sandbox"

# Using API
curl -X POST https://api.smartcampus.dev/sandbox \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{"name": "my-dev-sandbox"}'
```

**Response:**
```json
{
  "id": "sb_1234567890",
  "name": "my-dev-sandbox",
  "url": "https://sb-1234567890.api.smartcampus.dev",
  "createdAt": "2026-07-01T10:00:00Z",
  "expiresAt": "2026-08-01T10:00:00Z",
  "status": "active"
}
```

### 2. Configure Your SDK

```javascript
// TypeScript
import { SmartCampusClient } from '@smartcampus/sdk';

const client = new SmartCampusClient({
  baseUrl: 'https://sb-1234567890.api.smartcampus.dev/api'
});

// Authenticate with sandbox credentials
await client.authenticate('sandbox_admin', 'sandbox_password');
```

```python
# Python
from smartcampus import SmartCampusClient

client = SmartCampusClient(
    base_url='https://sb-1234567890.api.smartcampus.dev/api'
)

# Authenticate with sandbox credentials
client.authenticate('sandbox_admin', 'sandbox_password')
```

```java
// Java
import fr.smartcampus.sdk.SmartCampusSDK;

SmartCampusSDK client = SmartCampusSDK.builder()
    .baseUrl("https://sb-1234567890.api.smartcampus.dev/api")
    .build();

// Authenticate with sandbox credentials
client.authenticate("sandbox_admin", "sandbox_password");
```

### 3. Start Testing

```javascript
// List departments
const departments = await client.getDepartments();
console.log('Departments:', departments.content);

// Create a test department
const newDept = await client.createDepartment({ nom: 'Test Department' });
console.log('Created:', newDept);
```

## Sandbox Features

### Pre-populated Data

The sandbox comes with realistic test data:

- **10 Departments** - Including Informatique, Mathématiques, Physique, etc.
- **25 Programs** - License, Master, and Doctorat programs
- **100 Modules** - Various academic modules
- **50 Teachers** - Mix of permanent and adjunct teachers
- **5 Academic Years** - Historical and current years
- **200 Activities** - Courses, TDs, and TPs

### Data Reset

Reset your sandbox to the initial state:

```bash
# Using CLI
smartcampus sandbox reset --id sb_1234567890

# Using API
curl -X POST https://api.smartcampus.dev/sandbox/sb_1234567890/reset \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Sandbox Limits

| Resource | Limit |
|----------|-------|
| API Requests | 1,000 per hour |
| Storage | 100 MB |
| File Uploads | 10 MB max |
| Active Connections | 10 |
| Sandbox Duration | 30 days |

### Sandbox URLs

| Service | URL |
|---------|-----|
| API | `https://sb-{id}.api.smartcampus.dev/api` |
| WebSocket | `wss://sb-{id}.api.smartcampus.dev/ws` |
| File Storage | `https://sb-{id}.api.smartcampus.dev/files` |

## Test Credentials

Use these credentials for sandbox testing:

| Role | Username | Password |
|------|----------|----------|
| Admin | `sandbox_admin` | `sandbox_password` |
| Department Head | `sandbox_head` | `sandbox_password` |
| Teacher | `sandbox_teacher` | `sandbox_password` |
| Read Only | `sandbox_readonly` | `sandbox_password` |

## Testing Workflows

### Authentication Flow

```javascript
// Test login
const auth = await client.authenticate('sandbox_admin', 'sandbox_password');
console.log('Token:', auth.accessToken);

// Test token refresh
const refreshed = await client.refreshAccessToken();
console.log('New token:', refreshed.accessToken);

// Test protected endpoint
const profile = await client.getProfile();
console.log('User:', profile);
```

### CRUD Operations

```javascript
// Create
const dept = await client.createDepartment({ nom: 'Test Dept' });

// Read
const fetched = await client.getDepartment(dept.id);

// Update
const updated = await client.updateDepartment(dept.id, { nom: 'Updated Dept' });

// Delete
await client.deleteDepartment(dept.id);
```

### Pagination Testing

```javascript
// Test pagination
const page1 = await client.getDepartments(0, 10);
console.log('Page 1:', page1.content.length, 'items');
console.log('Total:', page1.totalElements);

const page2 = await client.getDepartments(1, 10);
console.log('Page 2:', page2.content.length, 'items');
```

### Error Handling

```javascript
try {
  await client.getDepartment(999999);
} catch (error) {
  console.log('Status:', error.statusCode);
  console.log('Message:', error.message);
}
```

## Webhook Testing

### Set Up Webhook Endpoint

```bash
# Register a webhook
curl -X POST https://api.smartcampus.dev/sandbox/sb_1234567890/webhooks \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{
    "url": "https://your-webhook-endpoint.com/hook",
    "events": ["department.created", "module.updated"]
  }'
```

### Test Webhook Events

```bash
# Trigger a test event
curl -X POST https://api.smartcampus.dev/sandbox/sb_1234567890/webhooks/test \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -d '{"event": "department.created"}'
```

## Common Testing Scenarios

### 1. Integration Testing

```javascript
describe('SmartCampus Integration', () => {
  let client;

  beforeEach(async () => {
    client = new SmartCampusClient({ baseUrl: SANDBOX_URL });
    await client.authenticate('sandbox_admin', 'sandbox_password');
  });

  test('should list departments', async () => {
    const departments = await client.getDepartments();
    expect(departments.content.length).toBeGreaterThan(0);
  });

  test('should create and delete department', async () => {
    const dept = await client.createDepartment({ nom: 'Test' });
    expect(dept.id).toBeDefined();
    
    await client.deleteDepartment(dept.id);
    
    try {
      await client.getDepartment(dept.id);
      fail('Should have thrown');
    } catch (error) {
      expect(error.statusCode).toBe(404);
    }
  });
});
```

### 2. Performance Testing

```javascript
async function performanceTest() {
  const start = Date.now();
  
  // Simulate concurrent requests
  const promises = [];
  for (let i = 0; i < 100; i++) {
    promises.push(client.getDepartments());
  }
  
  await Promise.all(promises);
  
  const duration = Date.now() - start;
  console.log(`100 requests completed in ${duration}ms`);
}
```

### 3. Data Migration Testing

```javascript
async function testMigration() {
  // Export data
  const departments = await client.getDepartments();
  
  // Reset sandbox
  await resetSandbox();
  
  // Re-import
  for (const dept of departments.content) {
    await client.createDepartment({ nom: dept.nom });
  }
  
  // Verify
  const imported = await client.getDepartments();
  console.log('Imported:', imported.totalElements);
}
```

## Troubleshooting

### Common Issues

| Issue | Solution |
|-------|----------|
| 401 Unauthorized | Check token expiration, refresh if needed |
| 429 Rate Limited | Wait before retrying, implement backoff |
| Sandbox Expired | Create a new sandbox |
| Data Not Found | Check if sandbox was reset |

### Debug Mode

Enable debug logging:

```javascript
const client = new SmartCampusClient({
  baseUrl: SANDBOX_URL,
  debug: true  // Enable request/response logging
});
```

### Check Sandbox Status

```bash
smartcampus sandbox status --id sb_1234567890
```

**Response:**
```json
{
  "id": "sb_1234567890",
  "status": "active",
  "requestsToday": 150,
  "storageUsed": "12.5 MB",
  "expiresAt": "2026-08-01T10:00:00Z"
}
```

## Best Practices

1. **Use Sandboxes for Development** - Never test against production
2. **Reset When Needed** - Start fresh for clean test runs
3. **Check Rate Limits** - Monitor your API usage
4. **Clean Up** - Delete unused sandboxes
5. **Document Tests** - Keep track of test scenarios

## Support

For sandbox issues:
- Email: support@smartcampus.dev
- Slack: #sandbox-help channel

---

*Sandbox environment is automatically cleaned up after 30 days of inactivity.*
