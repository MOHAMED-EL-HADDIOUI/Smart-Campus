# TypeScript SDK Guide

The SmartCampus TypeScript SDK provides a fully typed client for Node.js and browser environments.

## Installation

```bash
npm install @smartcampus/sdk
```

## Quick Start

```typescript
import { SmartCampusClient } from '@smartcampus/sdk';

const client = new SmartCampusClient({
  baseUrl: 'http://localhost:8080/api',
  clientId: 'your-client-id',
  clientSecret: 'your-client-secret'
});

// List departments
const departments = await client.departments.list({ page: 0, size: 10 });
console.log(departments.content.map(d => d.name));

// Create a department
const newDept = await client.departments.create({
  name: 'Data Science',
  code: 'DS',
  description: 'Department of Data Science'
});
console.log('Created:', newDept.id);
```

## Configuration

```typescript
const client = new SmartCampusClient({
  baseUrl: 'http://localhost:8080/api',
  clientId: 'your-client-id',
  clientSecret: 'your-client-secret',
  timeout: 30000,
  maxRetries: 3,
  retryDelay: 1000
});
```

## API Modules

```typescript
// Departments
const departments = await client.departments.list({ page: 0, size: 10 });
const dept = await client.departments.get(1);
await client.departments.create({ name: 'CS', code: 'CS' });
await client.departments.update(1, { name: 'Computer Science' });
await client.departments.delete(1);

// Programs
const programs = await client.programs.list({ departmentId: 1 });
const program = await client.programs.get(1);

// Modules
const modules = await client.modules.list({ page: 0, size: 10 });

// Teachers
const teachers = await client.teachers.list({ type: 'PERMANENT' });

// Dashboard
const stats = await client.dashboard.getStats();

// Export
const pdf = await client.export.departments('pdf');
const excel = await client.export.modules('xlsx');
```

## Error Handling

```typescript
import {
  SmartCampusError,
  NotFoundError,
  ValidationError,
  UnauthorizedError,
  RateLimitError
} from '@smartcampus/sdk';

try {
  const dept = await client.departments.get(999);
} catch (error) {
  if (error instanceof NotFoundError) {
    console.log('Not found:', error.message);
  } else if (error instanceof ValidationError) {
    console.log('Validation errors:', error.details);
  } else if (error instanceof RateLimitError) {
    console.log('Rate limited, retry after:', error.retryAfter);
  } else if (error instanceof SmartCampusError) {
    console.log('API error:', error.status, error.message);
  }
}
```

## Webhooks

```typescript
import { WebhookVerifier } from '@smartcampus/sdk';

const verifier = new WebhookVerifier('your-webhook-secret');

// Express.js middleware
app.post('/webhooks/smartcampus', (req, res) => {
  const signature = req.headers['x-smartcampus-signature'] as string;
  if (!verifier.verify(req.body, signature)) {
    return res.status(401).json({ error: 'Invalid signature' });
  }
  // Process webhook event
  res.status(200).json({ received: true });
});
```

## Pagination

```typescript
// Auto-paginate all results
for await (const dept of client.departments.listAll()) {
  console.log(dept.name);
}

// Manual pagination
const page = await client.departments.list({ page: 0, size: 10 });
if (page.number < page.totalPages - 1) {
  const next = await client.departments.list({ page: page.number + 1, size: 10 });
}
```

## TypeScript Types

All request and response types are exported:

```typescript
import type {
  Department,
  Program,
  Module,
  Teacher,
  Page,
  DashboardStats,
  CreateDepartmentRequest,
  UpdateDepartmentRequest
} from '@smartcampus/sdk';
```
