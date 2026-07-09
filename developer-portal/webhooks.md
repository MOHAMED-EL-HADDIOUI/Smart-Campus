# Webhook Guide

Webhooks allow your application to receive real-time notifications when events occur in SmartCampus.

## Overview

```
┌──────────────┐     ┌──────────────┐     ┌──────────────┐
│  SmartCampus │────▶│  Webhook     │────▶│  Your        │
│  Event       │     │  Dispatcher  │     │  Endpoint    │
└──────────────┘     └──────────────┘     └──────────────┘
```

## Setting Up Webhooks

### 1. Register a Webhook Endpoint

```bash
curl -X POST http://localhost:8080/api/webhooks \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "url": "https://your-app.com/webhooks/smartcampus",
    "events": ["department.created", "department.updated"],
    "secret": "your-webhook-secret"
  }'
```

### 2. Verify Webhook Signatures

Each webhook request includes an `X-SmartCampus-Signature` header with an HMAC-SHA256 signature.

**Node.js:**
```javascript
const crypto = require('crypto');

function verifyWebhook(payload, signature, secret) {
  const expected = crypto
    .createHmac('sha256', secret)
    .update(payload)
    .digest('hex');
  return crypto.timingSafeEqual(
    Buffer.from(signature),
    Buffer.from(expected)
  );
}
```

**Python:**
```python
import hmac
import hashlib

def verify_webhook(payload: bytes, signature: str, secret: str) -> bool:
    expected = hmac.new(
        secret.encode(), payload, hashlib.sha256
    ).hexdigest()
    return hmac.compare_digest(signature, expected)
```

## Available Events

| Event | Description |
|-------|-------------|
| `department.created` | New department added |
| `department.updated` | Department information modified |
| `department.deleted` | Department removed |
| `program.created` | New program added |
| `program.updated` | Program modified |
| `module.created` | New module added |
| `module.updated` | Module modified |
| `teacher.created` | New teacher registered |
| `teacher.updated` | Teacher information modified |
| `assignment.created` | Teaching assignment created |
| `assignment.updated` | Assignment modified |
| `assignment.deleted` | Assignment removed |
| `academic_year.created` | New academic year |
| `academic_year.activated` | Academic year activated |

## Webhook Payload

```json
{
  "id": "wh_abc123",
  "event": "department.created",
  "timestamp": "2026-07-07T12:00:00Z",
  "data": {
    "id": 1,
    "name": "Computer Science",
    "code": "CS",
    "createdBy": "admin",
    "createdAt": "2026-07-07T12:00:00Z"
  },
  "metadata": {
    "userId": 1,
    "tenantId": "university-main"
  }
}
```

## Retry Policy

Failed deliveries are retried with exponential backoff:

| Attempt | Delay |
|---------|-------|
| 1 | Immediate |
| 2 | 1 minute |
| 3 | 5 minutes |
| 4 | 30 minutes |
| 5 | 2 hours |

After 5 failed attempts, the webhook is disabled and you receive an email notification.

## Managing Webhooks

### List Webhooks
```bash
curl -X GET http://localhost:8080/api/webhooks \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Update Webhook
```bash
curl -X PUT http://localhost:8080/api/webhooks/{id} \
  -H "Authorization: Bearer YOUR_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "events": ["department.created", "department.updated", "department.deleted"]
  }'
```

### Delete Webhook
```bash
curl -X DELETE http://localhost:8080/api/webhooks/{id} \
  -H "Authorization: Bearer YOUR_TOKEN"
```

### Test Webhook
```bash
curl -X POST http://localhost:8080/api/webhooks/{id}/test \
  -H "Authorization: Bearer YOUR_TOKEN"
```

## Best Practices

1. **Verify signatures** - Always validate the `X-SmartCampus-Signature` header
2. **Respond quickly** - Return 200 OK within 5 seconds
3. **Process asynchronously** - Queue events for background processing
4. **Handle idempotency** - Use the `id` field to deduplicate
5. **Monitor failures** - Track webhook delivery status via the API
