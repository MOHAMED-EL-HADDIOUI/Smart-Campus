# SDK Documentation

SmartCampus provides official SDKs for five languages. Each SDK wraps the REST API with type-safe clients, automatic authentication, and idiomatic patterns.

## Available SDKs

| Language | Package | Version | Status |
|----------|---------|---------|--------|
| Java | `fr.smartcampus:sdk` | 4.0.0 | Stable |
| TypeScript | `@smartcampus/sdk` | 4.0.0 | Stable |
| Python | `smartcampus` | 4.0.0 | Stable |
| .NET | `SmartCampus.SDK` | 4.0.0 | Stable |
| Go | `github.com/smartcampus/sdk-go` | 4.0.0 | Stable |

## Quick Install

```bash
# Java (Maven)
<dependency>
  <groupId>fr.smartcampus</groupId>
  <artifactId>sdk</artifactId>
  <version>4.0.0</version>
</dependency>

# TypeScript / Node.js
npm install @smartcampus/sdk

# Python
pip install smartcampus

# .NET
dotnet add package SmartCampus.SDK

# Go
go get github.com/smartcampus/sdk-go
```

## Basic Usage

All SDKs follow the same pattern:

```typescript
// Initialize client
const client = new SmartCampusClient({
  baseUrl: 'http://localhost:8080/api',
  clientId: 'your-client-id',
  clientSecret: 'your-client-secret'
});

// Use the API
const departments = await client.departments.list({ page: 0, size: 10 });
const dept = await client.departments.get(1);
```

## Features

- **Automatic Authentication** - Handles login, token refresh, and caching
- **Type Safety** - Full type definitions for all request/response models
- **Pagination Helpers** - Iterate over paginated results easily
- **Retry Logic** - Exponential backoff on transient failures
- **Webhook Support** - Built-in webhook signature verification
- **Export Helpers** - Generate PDF, Excel, and CSV reports

## SDK-Specific Guides

| Language | Guide |
|----------|-------|
| Java | [Java SDK Guide](sdks/java.md) |
| TypeScript | [TypeScript SDK Guide](sdks/typescript.md) |
| Python | [Python SDK Guide](sdks/python.md) |
| .NET | [.NET SDK Guide](sdks/dotnet.md) |
| Go | [Go SDK Guide](sdks/go.md) |

## Error Handling

All SDKs throw typed exceptions:

```typescript
try {
  const dept = await client.departments.get(999);
} catch (error) {
  if (error instanceof NotFoundError) {
    console.log('Department not found');
  } else if (error instanceof UnauthorizedError) {
    console.log('Token expired, refreshing...');
  }
}
```

## Rate Limiting

SDKs handle rate limiting automatically:

- Retry-After header respected
- Exponential backoff on 429 responses
- Configurable max retries (default: 3)

## Support

- [GitHub Issues](https://github.com/smartcampus/sdk/issues)
- [API Reference](api-reference.md)
- [Error Codes](errors.md)
