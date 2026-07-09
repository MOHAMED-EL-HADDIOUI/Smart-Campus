# Rate Limiting

SmartCampus enforces rate limits to ensure fair usage and platform stability.

## Rate Limits

| Plan | Requests/Minute | Requests/Hour | Requests/Day |
|------|----------------|---------------|--------------|
| Free | 60 | 1,000 | 10,000 |
| Developer | 300 | 10,000 | 100,000 |
| Enterprise | 1,000 | 50,000 | 1,000,000 |
| Admin | Unlimited | Unlimited | Unlimited |

## Rate Limit Headers

Every API response includes rate limit information:

```
X-RateLimit-Limit: 300
X-RateLimit-Remaining: 245
X-RateLimit-Reset: 1688764800
X-RateLimit-Policy: 300;w=60
```

| Header | Description |
|--------|-------------|
| `X-RateLimit-Limit` | Maximum requests per window |
| `X-RateLimit-Remaining` | Remaining requests in current window |
| `X-RateLimit-Reset` | Unix timestamp when the window resets |
| `X-RateLimit-Policy` | Rate limit policy (count;window_seconds) |

## 429 Too Many Requests

When you exceed the rate limit:

```json
{
  "status": 429,
  "error": "Too Many Requests",
  "message": "Rate limit exceeded. Try again in 30 seconds.",
  "retryAfter": 30
}
```

**Response Headers:**
```
HTTP/1.1 429 Too Many Requests
Retry-After: 30
X-RateLimit-Limit: 300
X-RateLimit-Remaining: 0
X-RateLimit-Reset: 1688764830
```

## Handling Rate Limits

### Best Practices

1. **Read the `Retry-After` header** - Wait the specified number of seconds
2. **Implement exponential backoff** - Start with 1s, double on each retry
3. **Cache responses** - Reduce unnecessary API calls
4. **Batch operations** - Use bulk endpoints for multiple items
5. **Monitor `X-RateLimit-Remaining`** - Slow down before hitting the limit

### Client Implementation

```typescript
async function apiCallWithRetry(fn: () => Promise<any>, maxRetries = 3) {
  for (let attempt = 0; attempt < maxRetries; attempt++) {
    try {
      return await fn();
    } catch (error) {
      if (error.status === 429) {
        const retryAfter = error.headers['retry-after'] || Math.pow(2, attempt);
        console.log(`Rate limited. Retrying in ${retryAfter}s...`);
        await new Promise(r => setTimeout(r, retryAfter * 1000));
      } else {
        throw error;
      }
    }
  }
  throw new Error('Max retries exceeded');
}
```

## Endpoint-Specific Limits

Some endpoints have stricter limits:

| Endpoint | Limit | Window |
|----------|-------|--------|
| `/auth/login` | 5 | per minute |
| `/auth/register` | 3 | per minute |
| `/export/*` | 10 | per hour |
| `/bulk/*` | 20 | per minute |
| `/search` | 120 | per minute |

## Quota Management

### Check Current Usage

```bash
curl -X GET http://localhost:8080/api/rate-limit/status \
  -H "Authorization: Bearer YOUR_TOKEN"
```

**Response:**
```json
{
  "plan": "developer",
  "limits": {
    "minute": { "limit": 300, "remaining": 245, "reset": 1688764800 },
    "hour": { "limit": 10000, "remaining": 8500, "reset": 1688768400 },
    "day": { "limit": 100000, "remaining": 95000, "reset": 1688793600 }
  }
}
```

### Request Quota Increase

Contact support@smartcampus.dev with:
- Your application name and use case
- Current usage patterns
- Requested quota
- Expected growth timeline
