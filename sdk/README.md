# SmartCampus SDK Collection

Official SDKs for the SmartCampus PaaS Platform.

## Available SDKs

| Language | Directory | Package | Version |
|----------|-----------|---------|---------|
| Java | `sdk/java/` | `fr.smartcampus:sdk` | 4.0.0 |
| TypeScript | `sdk/typescript/` | `@smartcampus/sdk` | 4.0.0 |
| Python | `sdk/python/` | `smartcampus` | 4.0.0 |
| .NET | `sdk/dotnet/` | `SmartCampus.SDK` | 4.0.0 |
| Go | `sdk/go/` | `github.com/smartcampus/sdk-go` | 4.0.0 |

## Documentation

- [Platform SDK Documentation](../PLATFORM_SDK.md) - Comprehensive guide
- [API Reference](../API_REFERENCE.md) - Complete API documentation
- [Developer Portal](../developer-portal/) - Developer resources

## Quick Start

### Java

```java
import fr.smartcampus.sdk.SmartCampusSDK;

SmartCampusSDK client = SmartCampusSDK.builder()
    .baseUrl("https://api.smartcampus.dev/api")
    .build();

client.authenticate("admin", "admin123");
var departments = client.getDepartments(0, 10);
```

### TypeScript

```typescript
import { SmartCampusClient } from '@smartcampus/sdk';

const client = new SmartCampusClient({
  baseUrl: 'https://api.smartcampus.dev/api'
});

await client.authenticate('admin', 'admin123');
const departments = await client.getDepartments(0, 10);
```

### Python

```python
from smartcampus import SmartCampusClient

client = SmartCampusClient(
    base_url='https://api.smartcampus.dev/api'
)

client.authenticate('admin', 'admin123')
departments = client.get_departments(page=0, size=10)
```

## Installation

See individual SDK directories for installation instructions:

- [Java SDK](java/) - Maven/Gradle
- [TypeScript SDK](typescript/) - npm/yarn/pnpm
- [Python SDK](python/) - pip/poetry
- [.NET SDK](dotnet/) - NuGet
- [Go SDK](go/) - go get

## License

MIT License - See [LICENSE](LICENSE) for details.
