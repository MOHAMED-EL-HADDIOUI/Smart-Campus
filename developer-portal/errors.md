# Error Handling Guide

SmartCampus uses standard HTTP status codes and consistent error response formats.

## Error Response Format

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "timestamp": "2026-07-07T12:00:00Z",
  "path": "/api/departments",
  "details": [
    {
      "field": "name",
      "message": "Name is required",
      "rejectedValue": null
    }
  ]
}
```

## HTTP Status Codes

| Code | Meaning | Description |
|------|---------|-------------|
| 200 | OK | Request succeeded |
| 201 | Created | Resource created successfully |
| 204 | No Content | Successful deletion |
| 400 | Bad Request | Invalid request body or parameters |
| 401 | Unauthorized | Missing or invalid authentication |
| 403 | Forbidden | Insufficient permissions |
| 404 | Not Found | Resource does not exist |
| 409 | Conflict | Resource already exists or version conflict |
| 422 | Unprocessable Entity | Validation errors |
| 429 | Too Many Requests | Rate limit exceeded |
| 500 | Internal Server Error | Unexpected server error |
| 503 | Service Unavailable | Service temporarily unavailable |

## Common Errors

### 400 - Validation Error

```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "details": [
    { "field": "name", "message": "Must not be blank" },
    { "field": "code", "message": "Must be 2-10 characters" }
  ]
}
```

### 401 - Authentication Error

```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Invalid credentials"
}
```

### 403 - Permission Error

```json
{
  "status": 403,
  "error": "Forbidden",
  "message": "Role TEACHER cannot access this resource"
}
```

### 404 - Not Found

```json
{
  "status": 404,
  "error": "Not Found",
  "message": "Department with id 999 not found"
}
```

### 409 - Conflict

```json
{
  "status": 409,
  "error": "Conflict",
  "message": "Department with code 'CS' already exists"
}
```

## Error Codes Reference

### Authentication Errors (AUTH_xxx)

| Code | Message |
|------|---------|
| AUTH_001 | Invalid username or password |
| AUTH_002 | Token has expired |
| AUTH_003 | Refresh token is invalid |
| AUTH_004 | Account is locked |
| AUTH_005 | Insufficient permissions |

### Validation Errors (VAL_xxx)

| Code | Message |
|------|---------|
| VAL_001 | Required field is missing |
| VAL_002 | Field value exceeds maximum length |
| VAL_003 | Invalid email format |
| VAL_004 | Invalid date format |
| VAL_005 | Duplicate value not allowed |

### Resource Errors (RES_xxx)

| Code | Message |
|------|---------|
| RES_001 | Resource not found |
| RES_002 | Resource already exists |
| RES_003 | Resource is referenced by other entities |
| RES_004 | Cannot delete resource with active dependencies |

### System Errors (SYS_xxx)

| Code | Message |
|------|---------|
| SYS_001 | Internal server error |
| SYS_002 | Database connection failed |
| SYS_003 | External service unavailable |
| SYS_004 | Request timeout |

## Client-Side Error Handling

### TypeScript

```typescript
import { SmartCampusError, NotFoundError, ValidationError } from '@smartcampus/sdk';

try {
  const dept = await client.departments.get(1);
} catch (error) {
  if (error instanceof NotFoundError) {
    console.log('Resource not found:', error.message);
  } else if (error instanceof ValidationError) {
    console.log('Validation errors:', error.details);
  } else if (error instanceof SmartCampusError) {
    console.log('API error:', error.status, error.message);
  } else {
    console.log('Unexpected error:', error);
  }
}
```

### Python

```python
from smartcampus.exceptions import (
    SmartCampusError,
    NotFoundError,
    ValidationError
)

try:
    dept = client.departments.get(1)
except NotFoundError:
    print("Resource not found")
except ValidationError as e:
    print("Validation errors:", e.details)
except SmartCampusError as e:
    print(f"API error: {e.status} - {e.message}")
```

### Java

```java
try {
    Department dept = client.departments().get(1L);
} catch (NotFoundException e) {
    log.info("Resource not found: {}", e.getMessage());
} catch (ValidationException e) {
    log.warn("Validation errors: {}", e.getDetails());
} catch (SmartCampusException e) {
    log.error("API error: {} - {}", e.getStatus(), e.getMessage());
}
```

## Best Practices

1. **Always check status codes** - Don't assume success
2. **Parse error details** - Use the `details` array for field-level errors
3. **Implement retry logic** - For 5xx errors with exponential backoff
4. **Log error responses** - Include the `timestamp` and `path` fields
5. **Handle 429 gracefully** - Respect the `Retry-After` header
