# Tutorial 1: Getting Started

This tutorial walks you through setting up your development environment and making your first API call.

## What You'll Learn

- How to set up the SmartCampus SDK
- How to authenticate with the API
- How to make basic CRUD operations
- How to handle pagination

## Prerequisites

- SmartCampus developer account
- API credentials (Client ID and Client Secret)
- Your preferred programming language SDK installed

## Step 1: Install the SDK

Choose your language:

```bash
# TypeScript
npm install @smartcampus/sdk

# Python
pip install smartcampus

# Java (Maven)
<dependency>
  <groupId>fr.smartcampus</groupId>
  <artifactId>sdk</artifactId>
  <version>4.0.0</version>
</dependency>

# .NET
dotnet add package SmartCampus.SDK

# Go
go get github.com/smartcampus/sdk-go
```

## Step 2: Initialize the Client

```typescript
import { SmartCampusClient } from '@smartcampus/sdk';

const client = new SmartCampusClient({
  baseUrl: 'http://localhost:8080/api',
  clientId: 'your-client-id',
  clientSecret: 'your-client-secret'
});
```

## Step 3: List Resources

```typescript
const departments = await client.departments.list({ page: 0, size: 10 });
console.log(`Found ${departments.totalElements} departments`);

for (const dept of departments.content) {
  console.log(`- ${dept.name} (${dept.code})`);
}
```

## Step 4: Create a Resource

```typescript
const newDept = await client.departments.create({
  name: 'Artificial Intelligence',
  code: 'AI',
  description: 'Department of Artificial Intelligence'
});

console.log(`Created department: ${newDept.id}`);
```

## Step 5: Update a Resource

```typescript
await client.departments.update(newDept.id, {
  description: 'Department of Artificial Intelligence and Machine Learning'
});
```

## Step 6: Delete a Resource

```typescript
await client.departments.delete(newDept.id);
console.log('Department deleted');
```

## Next Steps

- [Tutorial 2: Authentication](02-authentication.md)
- [Tutorial 3: CRUD Operations](03-crud-operations.md)
- [API Reference](../api-reference.md)
