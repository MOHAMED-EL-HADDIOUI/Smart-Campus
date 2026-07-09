# Go SDK Guide

The SmartCampus Go SDK provides an idiomatic Go client for integrating with the SmartCampus API.

## Installation

```bash
go get github.com/smartcampus/sdk-go
```

## Quick Start

```go
package main

import (
    "context"
    "fmt"
    "log"

    smartcampus "github.com/smartcampus/sdk-go"
)

func main() {
    client, err := smartcampus.NewClient(
        smartcampus.WithBaseURL("http://localhost:8080/api"),
        smartcampus.WithCredentials("your-client-id", "your-client-secret"),
    )
    if err != nil {
        log.Fatal(err)
    }

    ctx := context.Background()

    // List departments
    departments, err := client.Departments.List(ctx, &smartcampus.ListOptions{Page: 0, Size: 10})
    if err != nil {
        log.Fatal(err)
    }
    for _, dept := range departments.Content {
        fmt.Println(dept.Name)
    }

    // Create a department
    newDept, err := client.Departments.Create(ctx, &smartcampus.CreateDepartmentRequest{
        Name:        "Data Science",
        Code:        "DS",
        Description: "Department of Data Science",
    })
    if err != nil {
        log.Fatal(err)
    }
    fmt.Printf("Created: %d\n", newDept.ID)
}
```

## Configuration

```go
client, err := smartcampus.NewClient(
    smartcampus.WithBaseURL("http://localhost:8080/api"),
    smartcampus.WithCredentials("client-id", "client-secret"),
    smartcampus.WithTimeout(30*time.Second),
    smartcampus.WithMaxRetries(3),
    smartcampus.WithRetryDelay(1*time.Second),
)
```

## API Modules

```go
ctx := context.Background()

// Departments
departments, _ := client.Departments.List(ctx, &smartcampus.ListOptions{Page: 0, Size: 10})
dept, _ := client.Departments.Get(ctx, 1)
newDept, _ := client.Departments.Create(ctx, &smartcampus.CreateDepartmentRequest{Name: "CS", Code: "CS"})
client.Departments.Update(ctx, 1, &smartcampus.UpdateDepartmentRequest{Name: "Computer Science"})
client.Departments.Delete(ctx, 1)

// Programs
programs, _ := client.Programs.List(ctx, &smartcampus.ListOptions{DepartmentID: 1})

// Modules
modules, _ := client.Modules.List(ctx, &smartcampus.ListOptions{Page: 0, Size: 10})

// Teachers
teachers, _ := client.Teachers.List(ctx, &smartcampus.TeacherFilter{Type: "PERMANENT"})

// Dashboard
stats, _ := client.Dashboard.GetStats(ctx)

// Export
pdf, _ := client.Export.Departments(ctx, smartcampus.ExportFormatPDF)
excel, _ := client.Export.Modules(ctx, smartcampus.ExportFormatXLSX)
```

## Error Handling

```go
import smartcampus "github.com/smartcampus/sdk-go"

dept, err := client.Departments.Get(ctx, 999)
if err != nil {
    var notFound *smartcampus.NotFoundError
    var validation *smartcampus.ValidationError
    var rateLimit *smartcampus.RateLimitError
    var apiErr *smartcampus.APIError

    switch {
    case errors.As(err, &notFound):
        fmt.Println("Not found:", err.Error())
    case errors.As(err, &validation):
        for _, d := range validation.Details {
            fmt.Printf("%s: %s\n", d.Field, d.Message)
        }
    case errors.As(err, &rateLimit):
        fmt.Printf("Rate limited, retry after: %ds\n", rateLimit.RetryAfter)
    case errors.As(err, &apiErr):
        fmt.Printf("API error: %d - %s\n", apiErr.Status, apiErr.Message)
    default:
        fmt.Println("Unexpected error:", err)
    }
}
```

## Webhooks

```go
import "github.com/smartcampus/sdk-go/webhooks"

verifier := webhooks.NewVerifier("your-webhook-secret")

http.HandleFunc("/webhooks/smartcampus", func(w http.ResponseWriter, r *http.Request) {
    body, _ := io.ReadAll(r.Body)
    signature := r.Header.Get("X-SmartCampus-Signature")

    if !verifier.Verify(body, signature) {
        http.Error(w, "Invalid signature", http.StatusUnauthorized)
        return
    }

    var event smartcampus.WebhookEvent
    json.Unmarshal(body, &event)
    fmt.Printf("Received: %s\n", event.Event)
    w.WriteHeader(http.StatusOK)
    json.NewEncoder(w).Encode(map[string]bool{"received": true})
})
```

## Pagination

```go
// Iterate all results
iter := client.Departments.ListAll(ctx)
for iter.Next() {
    dept := iter.Value()
    fmt.Println(dept.Name)
}
if err := iter.Err(); err != nil {
    log.Fatal(err)
}

// Manual pagination
page, _ := client.Departments.List(ctx, &smartcampus.ListOptions{Page: 0, Size: 10})
for page.Number < page.TotalPages-1 {
    page, _ = client.Departments.List(ctx, &smartcampus.ListOptions{Page: page.Number + 1, Size: 10})
}
```

## Context Support

All methods accept a `context.Context` for cancellation and timeouts:

```go
ctx, cancel := context.WithTimeout(context.Background(), 5*time.Second)
defer cancel()

dept, err := client.Departments.Get(ctx, 1)
if err != nil {
    if errors.Is(err, context.DeadlineExceeded) {
        fmt.Println("Request timed out")
    }
}
```
