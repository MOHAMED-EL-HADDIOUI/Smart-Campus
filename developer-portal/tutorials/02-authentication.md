# Tutorial 2: Authentication

This tutorial covers all authentication flows including login, token refresh, and API key usage.

## What You'll Learn

- How to authenticate with username/password
- How to refresh expired tokens
- How to use API keys for service-to-service auth
- How to handle authentication errors

## Step 1: Basic Login

```typescript
import { SmartCampusClient } from '@smartcampus/sdk';

const client = new SmartCampusClient({
  baseUrl: 'http://localhost:8080/api'
});

// Login
const auth = await client.auth.login({
  username: 'admin',
  password: 'admin123'
});

console.log('Token:', auth.accessToken);
console.log('Expires in:', auth.expiresIn, 'ms');
```

## Step 2: Automatic Token Management

The SDK handles token storage and refresh automatically:

```typescript
// The client stores the token and uses it for all requests
const departments = await client.departments.list({ page: 0, size: 10 });
// Token is automatically included in the Authorization header
```

## Step 3: Manual Token Refresh

When the access token expires, refresh it:

```typescript
const newTokens = await client.auth.refresh({
  refreshToken: auth.refreshToken
});

console.log('New access token:', newTokens.accessToken);
```

## Step 4: Handle Auth Errors

```typescript
try {
  const dept = await client.departments.get(1);
} catch (error) {
  if (error.status === 401) {
    // Token expired, refresh or re-login
    await client.auth.refresh({ refreshToken: '...' });
    // Retry the request
  }
}
```

## Step 5: Using API Keys

For service-to-service communication:

```typescript
const client = new SmartCampusClient({
  baseUrl: 'http://localhost:8080/api',
  apiKey: 'your-api-key'
});
```

## Security Best Practices

1. Never store tokens in localStorage - use httpOnly cookies or secure storage
2. Implement token refresh before expiration
3. Use API keys only for server-to-server communication
4. Rotate API keys regularly

## Next Steps

- [Tutorial 3: CRUD Operations](03-crud-operations.md)
- [Authentication Guide](../authentication.md)
