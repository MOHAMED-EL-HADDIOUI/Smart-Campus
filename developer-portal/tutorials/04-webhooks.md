# Tutorial 4: Webhooks

This tutorial covers setting up webhooks to receive real-time notifications from SmartCampus.

## What You'll Learn

- How to register webhook endpoints
- How to verify webhook signatures
- How to handle webhook events
- How to test webhooks

## Step 1: Register a Webhook

```typescript
const webhook = await client.webhooks.create({
  url: 'https://your-app.com/webhooks/smartcampus',
  events: [
    'department.created',
    'department.updated',
    'module.created'
  ],
  secret: 'your-webhook-secret'
});

console.log('Webhook ID:', webhook.id);
```

## Step 2: Verify Signatures

Always verify webhook signatures to ensure authenticity:

```typescript
import { WebhookVerifier } from '@smartcampus/sdk';

const verifier = new WebhookVerifier('your-webhook-secret');

// In your webhook handler
app.post('/webhooks/smartcampus', (req, res) => {
  const signature = req.headers['x-smartcampus-signature'];

  if (!verifier.verify(req.body, signature)) {
    return res.status(401).json({ error: 'Invalid signature' });
  }

  // Process the event
  const event = req.body;
  console.log(`Event: ${event.event}`);
  console.log(`Data:`, event.data);

  res.status(200).json({ received: true });
});
```

## Step 3: Handle Events

```typescript
// Event handler with routing
function handleWebhookEvent(event) {
  switch (event.event) {
    case 'department.created':
      console.log(`New department: ${event.data.name}`);
      break;
    case 'department.updated':
      console.log(`Department updated: ${event.data.id}`);
      break;
    case 'module.created':
      console.log(`New module: ${event.data.name}`);
      break;
    default:
      console.log(`Unknown event: ${event.event}`);
  }
}
```

## Step 4: Test Webhooks

Use the test endpoint to verify your webhook:

```typescript
await client.webhooks.test(webhook.id);
```

## Step 5: Manage Webhooks

```typescript
// List webhooks
const webhooks = await client.webhooks.list();

// Update webhook
await client.webhooks.update(webhook.id, {
  events: ['department.created', 'department.updated', 'department.deleted']
});

// Delete webhook
await client.webhooks.delete(webhook.id);
```

## Best Practices

1. Return 200 OK quickly - process events asynchronously
2. Verify signatures before processing
3. Handle idempotency using the event ID
4. Implement retry handling for failed deliveries
5. Monitor webhook delivery status

## Next Steps

- [Tutorial 5: Plugins](05-plugins.md)
- [Webhook Guide](../webhooks.md)
