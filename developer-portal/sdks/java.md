# Java SDK Guide

The SmartCampus Java SDK provides a type-safe client for integrating with the SmartCampus API.

## Installation

### Maven

```xml
<dependency>
  <groupId>fr.smartcampus</groupId>
  <artifactId>sdk</artifactId>
  <version>4.0.0</version>
</dependency>
```

### Gradle

```groovy
implementation 'fr.smartcampus:sdk:4.0.0'
```

## Quick Start

```java
import fr.smartcampus.sdk.SmartCampusClient;
import fr.smartcampus.sdk.models.Department;

public class Main {
    public static void main(String[] args) {
        SmartCampusClient client = SmartCampusClient.builder()
            .baseUrl("http://localhost:8080/api")
            .credentials("admin", "admin123")
            .build();

        // List departments
        Page<Department> departments = client.departments().list(PageRequest.of(0, 10));
        departments.getContent().forEach(dept ->
            System.out.println(dept.getName())
        );

        // Create a department
        Department newDept = client.departments().create(
            Department.builder()
                .name("Data Science")
                .code("DS")
                .description("Department of Data Science")
                .build()
        );
        System.out.println("Created: " + newDept.getId());
    }
}
```

## Configuration

```java
SmartCampusClient client = SmartCampusClient.builder()
    .baseUrl("http://localhost:8080/api")
    .credentials("admin", "admin123")
    .timeout(Duration.ofSeconds(30))
    .maxRetries(3)
    .connectTimeout(Duration.ofSeconds(10))
    .build();
```

## API Modules

```java
// Departments
client.departments().list(PageRequest.of(0, 10));
client.departments().get(1L);
client.departments().create(department);
client.departments().update(1L, department);
client.departments().delete(1L);

// Programs
client.programs().list(PageRequest.of(0, 10));
client.programs().get(1L);
client.programs().create(program);

// Modules
client.modules().list(PageRequest.of(0, 10));
client.modules().get(1L);

// Teachers
client.teachers().list(PageRequest.of(0, 10));
client.teachers().get(1L);
client.teachers().create(teacher);

// Dashboard
client.dashboard().getStats();
client.dashboard().getDepartmentStats();

// Export
byte[] pdf = client.export().departments(ExportFormat.PDF);
byte[] excel = client.export().modules(ExportFormat.XLSX);
```

## Error Handling

```java
import fr.smartcampus.sdk.exceptions.*;

try {
    Department dept = client.departments().get(999L);
} catch (NotFoundException e) {
    System.out.println("Not found: " + e.getMessage());
} catch (ValidationException e) {
    e.getDetails().forEach(d ->
        System.out.println(d.getField() + ": " + d.getMessage())
    );
} catch (RateLimitException e) {
    System.out.println("Rate limited, retry after: " + e.getRetryAfter());
} catch (SmartCampusException e) {
    System.out.println("Error: " + e.getStatus() + " - " + e.getMessage());
}
```

## Webhooks

```java
import fr.smartcampus.sdk.webhooks.WebhookVerifier;

WebhookVerifier verifier = new WebhookVerifier("your-webhook-secret");

boolean isValid = verifier.verify(payload, signature);
```

## Pagination

```java
// Iterate over all results
for (Department dept : client.departments().listAll()) {
    System.out.println(dept.getName());
}

// Manual pagination
Page<Department> page = client.departments().list(PageRequest.of(0, 10));
while (page.hasNext()) {
    page = client.departments().list(page.nextPageable());
}
```

## Async Support

```java
CompletableFuture<Page<Department>> future = client.departments().listAsync(PageRequest.of(0, 10));
future.thenAccept(departments -> {
    departments.getContent().forEach(dept ->
        System.out.println(dept.getName())
    );
});
```
