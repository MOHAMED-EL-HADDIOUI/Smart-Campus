# .NET SDK Guide

The SmartCampus .NET SDK provides a strongly-typed client for .NET applications.

## Installation

```bash
dotnet add package SmartCampus.SDK
```

## Quick Start

```csharp
using SmartCampus.SDK;
using SmartCampus.SDK.Models;

var client = new SmartCampusClient(new SmartCampusOptions
{
    BaseUrl = "http://localhost:8080/api",
    ClientId = "your-client-id",
    ClientSecret = "your-client-secret"
});

// List departments
var departments = await client.Departments.ListAsync(new PageRequest { Page = 0, Size = 10 });
foreach (var dept in departments.Content)
{
    Console.WriteLine(dept.Name);
}

// Create a department
var newDept = await client.Departments.CreateAsync(new CreateDepartmentRequest
{
    Name = "Data Science",
    Code = "DS",
    Description = "Department of Data Science"
});
Console.WriteLine($"Created: {newDept.Id}");
```

## Configuration

```csharp
var client = new SmartCampusClient(new SmartCampusOptions
{
    BaseUrl = "http://localhost:8080/api",
    ClientId = "your-client-id",
    ClientSecret = "your-client-secret",
    Timeout = TimeSpan.FromSeconds(30),
    MaxRetries = 3,
    RetryDelay = TimeSpan.FromSeconds(1)
});
```

## API Modules

```csharp
// Departments
var departments = await client.Departments.ListAsync(new PageRequest { Page = 0, Size = 10 });
var dept = await client.Departments.GetAsync(1);
await client.Departments.CreateAsync(request);
await client.Departments.UpdateAsync(1, request);
await client.Departments.DeleteAsync(1);

// Programs
var programs = await client.Programs.ListAsync(new PageRequest { DepartmentId = 1 });

// Modules
var modules = await client.Modules.ListAsync(new PageRequest { Page = 0, Size = 10 });

// Teachers
var teachers = await client.Teachers.ListAsync(new TeacherFilter { Type = TeacherType.PERMANENT });

// Dashboard
var stats = await client.Dashboard.GetStatsAsync();

// Export
byte[] pdf = await client.Export.DepartmentsAsync(ExportFormat.PDF);
byte[] excel = await client.Export.ModulesAsync(ExportFormat.XLSX);
```

## Error Handling

```csharp
using SmartCampus.SDK.Exceptions;

try
{
    var dept = await client.Departments.GetAsync(999);
}
catch (NotFoundException e)
{
    Console.WriteLine($"Not found: {e.Message}");
}
catch (ValidationException e)
{
    foreach (var detail in e.Details)
    {
        Console.WriteLine($"{detail.Field}: {detail.Message}");
    }
}
catch (RateLimitException e)
{
    Console.WriteLine($"Rate limited, retry after: {e.RetryAfter}s");
}
catch (SmartCampusException e)
{
    Console.WriteLine($"API error: {e.Status} - {e.Message}");
}
```

## Dependency Injection

```csharp
// Program.cs or Startup.cs
services.AddSmartCampusClient(options =>
{
    options.BaseUrl = "http://localhost:8080/api";
    options.ClientId = configuration["SmartCampus:ClientId"];
    options.ClientSecret = configuration["SmartCampus:ClientSecret"];
});

// Inject into controllers
[ApiController]
[Route("api/[controller]")]
public class DepartmentsController : ControllerBase
{
    private readonly ISmartCampusClient _client;

    public DepartmentsController(ISmartCampusClient client)
    {
        _client = client;
    }

    [HttpGet]
    public async Task<ActionResult<Page<Department>>> List([FromQuery] PageRequest request)
    {
        return Ok(await _client.Departments.ListAsync(request));
    }
}
```

## Webhooks

```csharp
using SmartCampus.SDK.Webhooks;

var verifier = new WebhookVerifier("your-webhook-secret");

app.MapPost("/webhooks/smartcampus", async (HttpContext context) =>
{
    using var reader = new StreamReader(context.Request.Body);
    var payload = await reader.ReadToEndAsync();
    var signature = context.Request.Headers["X-SmartCampus-Signature"].ToString();

    if (!verifier.Verify(payload, signature))
    {
        return Results.Unauthorized();
    }

    var webhookEvent = JsonSerializer.Deserialize<WebhookEvent>(payload);
    Console.WriteLine($"Received: {webhookEvent.Event}");
    return Results.Ok(new { received = true });
});
```

## Pagination

```csharp
// Auto-paginate
await foreach (var dept in client.Departments.ListAllAsync())
{
    Console.WriteLine(dept.Name);
}

// Manual pagination
var page = await client.Departments.ListAsync(new PageRequest { Page = 0, Size = 10 });
while (page.HasNext)
{
    page = await client.Departments.ListAsync(new PageRequest { Page = page.Number + 1, Size = 10 });
}
```
