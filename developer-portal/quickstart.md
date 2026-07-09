# Quick Start Guide

Get up and running with the SmartCampus API in minutes.

## Prerequisites

- Node.js 18+ (for TypeScript SDK)
- Python 3.8+ (for Python SDK)
- Java 11+ (for Java SDK)
- .NET 6+ (for .NET SDK)
- Go 1.19+ (for Go SDK)

## Step 1: Get API Credentials

1. Register at [SmartCampus Developer Portal](https://developer.smartcampus.dev)
2. Create a new application
3. Note your API credentials:
   - **Client ID**: Your application identifier
   - **Client Secret**: Your secret key
   - **Base URL**: `https://api.smartcampus.dev/api`

## Step 2: Install SDK

Choose your preferred language:

### TypeScript/JavaScript

```bash
npm install @smartcampus/sdk
# or
yarn add @smartcampus/sdk
# or
pnpm add @smartcampus/sdk
```

### Python

```bash
pip install smartcampus
# or
poetry add smartcampus
```

### Java (Maven)

```xml
<dependency>
    <groupId>fr.smartcampus</groupId>
    <artifactId>sdk</artifactId>
    <version>4.0.0</version>
</dependency>
```

### Java (Gradle)

```groovy
implementation 'fr.smartcampus:sdk:4.0.0'
```

### .NET

```bash
dotnet add package SmartCampus.SDK
```

### Go

```bash
go get github.com/smartcampus/sdk-go
```

## Step 3: Initialize Client

### TypeScript

```typescript
import { SmartCampusClient } from '@smartcampus/sdk';

const client = new SmartCampusClient({
  baseUrl: 'https://api.smartcampus.dev/api'
});
```

### Python

```python
from smartcampus import SmartCampusClient

client = SmartCampusClient(
    base_url='https://api.smartcampus.dev/api'
)
```

### Java

```java
import fr.smartcampus.sdk.SmartCampusSDK;

SmartCampusSDK client = SmartCampusSDK.builder()
    .baseUrl("https://api.smartcampus.dev/api")
    .build();
```

### .NET

```csharp
using SmartCampus.SDK;

var client = new SmartCampusClient("https://api.smartcampus.dev/api");
```

### Go

```go
package main

import (
    "github.com/smartcampus/sdk-go"
)

func main() {
    client := smartcampus.NewClient("https://api.smartcampus.dev/api")
}
```

## Step 4: Authenticate

### TypeScript

```typescript
// Login
const auth = await client.authenticate('your_username', 'your_password');
console.log('Access Token:', auth.accessToken);

// Or use credentials directly
const auth = await client.authenticateWithCredentials({
  username: 'your_username',
  password: 'your_password'
});
```

### Python

```python
# Login
auth = client.authenticate('your_username', 'your_password')
print(f"Access Token: {auth.access_token}")

# Or use credentials directly
auth = client.authenticate_with_credentials(
    username='your_username',
    password='your_password'
)
```

### Java

```java
// Login
AuthResponse auth = client.authenticate("your_username", "your_password");
System.out.println("Access Token: " + auth.getAccessToken());
```

### .NET

```csharp
// Login
var auth = await client.AuthenticateAsync("your_username", "your_password");
Console.WriteLine($"Access Token: {auth.AccessToken}");
```

### Go

```go
// Login
auth, err := client.Authenticate("your_username", "your_password")
if err != nil {
    log.Fatal(err)
}
fmt.Printf("Access Token: %s\n", auth.AccessToken)
```

## Step 5: Make API Calls

### List Departments

**TypeScript:**
```typescript
const departments = await client.getDepartments();
console.log('Departments:', departments.content);
```

**Python:**
```python
departments = client.get_departments()
print(f"Departments: {departments.content}")
```

**Java:**
```java
PaginatedResponse<Department> departments = client.getDepartments(0, 20);
System.out.println("Departments: " + departments.getContent());
```

### Create a Department

**TypeScript:**
```typescript
const newDept = await client.createDepartment({ nom: 'Computer Science' });
console.log('Created:', newDept);
```

**Python:**
```python
from smartcampus import CreateDepartmentRequest

new_dept = client.create_department(CreateDepartmentRequest(nom='Computer Science'))
print(f"Created: {new_dept}")
```

**Java:**
```java
Department newDept = client.createDepartment("Computer Science");
System.out.println("Created: " + newDept);
```

### Get Department by ID

**TypeScript:**
```typescript
const dept = await client.getDepartment(1);
console.log('Department:', dept);
```

**Python:**
```python
dept = client.get_department(1)
print(f"Department: {dept}")
```

**Java:**
```java
Department dept = client.getDepartment(1L);
System.out.println("Department: " + dept);
```

### Search

**TypeScript:**
```typescript
const results = await client.globalSearch('informatique');
console.log('Search results:', results);
```

**Python:**
```python
results = client.global_search('informatique')
print(f"Search results: {results}")
```

**Java:**
```java
List<SearchResult> results = client.globalSearch("informatique");
System.out.println("Search results: " + results);
```

## Step 6: Handle Pagination

### TypeScript

```typescript
// Get first page
const page1 = await client.getDepartments(0, 10);
console.log('Page 1:', page1.content);
console.log('Total pages:', page1.totalPages);

// Iterate through all pages
for (let page = 0; page < page1.totalPages; page++) {
  const departments = await client.getDepartments(page, 10);
  console.log(`Page ${page + 1}:`, departments.content);
}
```

### Python

```python
# Get first page
page1 = client.get_departments(page=0, size=10)
print(f"Page 1: {page1.content}")
print(f"Total pages: {page1.total_pages}")

# Iterate through all pages
for page in range(page1.total_pages):
    departments = client.get_departments(page=page, size=10)
    print(f"Page {page + 1}: {departments.content}")
```

### Java

```java
// Get first page
PaginatedResponse<Department> page1 = client.getDepartments(0, 10);
System.out.println("Page 1: " + page1.getContent());
System.out.println("Total pages: " + page1.getTotalPages());

// Iterate through all pages
for (int page = 0; page < page1.getTotalPages(); page++) {
    PaginatedResponse<Department> departments = client.getDepartments(page, 10);
    System.out.println("Page " + (page + 1) + ": " + departments.getContent());
}
```

## Step 7: Error Handling

### TypeScript

```typescript
import { SmartCampusError } from '@smartcampus/sdk';

try {
  const dept = await client.getDepartment(999);
} catch (error) {
  if (error instanceof SmartCampusError) {
    console.log('Status:', error.statusCode);
    console.log('Message:', error.message);
  }
}
```

### Python

```python
from smartcampus import SmartCampusError

try:
    dept = client.get_department(999)
except SmartCampusError as e:
    print(f"Status: {e.status_code}")
    print(f"Message: {e.message}")
```

### Java

```java
import fr.smartcampus.sdk.SmartCampusSDK.SmartCampusException;

try {
    Department dept = client.getDepartment(999L);
} catch (SmartCampusException e) {
    System.out.println("Status: " + e.getStatusCode());
    System.out.println("Message: " + e.getMessage());
}
```

## Complete Example

### TypeScript

```typescript
import { SmartCampusClient } from '@smartcampus/sdk';

async function main() {
  // Initialize client
  const client = new SmartCampusClient({
    baseUrl: 'https://api.smartcampus.dev/api'
  });

  try {
    // Authenticate
    await client.authenticate('admin', 'admin123');
    console.log('Authenticated!');

    // Get dashboard stats
    const stats = await client.getDashboardStats();
    console.log('Total Departments:', stats.totalDepartments);
    console.log('Total Teachers:', stats.totalTeachers);

    // List departments
    const departments = await client.getDepartments(0, 5);
    console.log('Departments:', departments.content.map(d => d.nom));

    // Create a new department
    const newDept = await client.createDepartment({ nom: 'Data Science' });
    console.log('Created department:', newDept.id);

    // Search
    const results = await client.globalSearch('science');
    console.log('Search found', results.length, 'results');

  } catch (error) {
    console.error('Error:', error.message);
  } finally {
    client.logout();
  }
}

main();
```

### Python

```python
from smartcampus import SmartCampusClient, SmartCampusError

def main():
    # Initialize client
    client = SmartCampusClient(
        base_url='https://api.smartcampus.dev/api'
    )

    try:
        # Authenticate
        client.authenticate('admin', 'admin123')
        print('Authenticated!')

        # Get dashboard stats
        stats = client.get_dashboard_stats()
        print(f'Total Departments: {stats.total_departments}')
        print(f'Total Teachers: {stats.total_teachers}')

        # List departments
        departments = client.get_departments(page=0, size=5)
        print(f'Departments: {[d.nom for d in departments.content]}')

        # Create a new department
        from smartcampus import CreateDepartmentRequest
        new_dept = client.create_department(CreateDepartmentRequest(nom='Data Science'))
        print(f'Created department: {new_dept.id}')

        # Search
        results = client.global_search('science')
        print(f'Search found {len(results)} results')

    except SmartCampusError as e:
        print(f'Error: {e.message}')
    finally:
        client.logout()

if __name__ == '__main__':
    main()
```

### Java

```java
import fr.smartcampus.sdk.SmartCampusSDK;
import fr.smartcampus.sdk.SmartCampusSDK.*;

public class SmartCampusExample {
    public static void main(String[] args) {
        try {
            // Initialize client
            SmartCampusSDK client = SmartCampusSDK.builder()
                .baseUrl("https://api.smartcampus.dev/api")
                .build();

            // Authenticate
            client.authenticate("admin", "admin123");
            System.out.println("Authenticated!");

            // Get dashboard stats
            DashboardStats stats = client.getDashboardStats();
            System.out.println("Total Departments: " + stats.getTotalDepartments());
            System.out.println("Total Teachers: " + stats.getTotalTeachers());

            // List departments
            PaginatedResponse<Department> departments = client.getDepartments(0, 5);
            departments.getContent().forEach(d -> 
                System.out.println("Department: " + d.getNom())
            );

            // Create a new department
            Department newDept = client.createDepartment("Data Science");
            System.out.println("Created department: " + newDept.getId());

            // Search
            var results = client.globalSearch("science");
            System.out.println("Search found " + results.size() + " results");

        } catch (SmartCampusException e) {
            System.err.println("Error: " + e.getMessage());
        }
    }
}
```

## Next Steps

- [API Reference](../API_REFERENCE.md) - Complete API documentation
- [SDK Documentation](../PLATFORM_SDK.md) - Detailed SDK guides
- [Developer Sandbox](sandbox.md) - Test environment
- [Architecture Guide](../ARCHITECTURE.md) - Platform architecture

## Support

- **Documentation**: https://docs.smartcampus.dev
- **Email**: support@smartcampus.dev
- **GitHub**: https://github.com/smartcampus

---

*Last updated: July 2026*
