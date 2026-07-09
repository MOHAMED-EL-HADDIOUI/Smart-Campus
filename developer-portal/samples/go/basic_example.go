// Basic SmartCampus SDK example.
//
// Run: go run basic_example.go
package main

import (
	"context"
	"errors"
	"fmt"
	"log"
	"time"

	smartcampus "github.com/smartcampus/sdk-go"
)

func main() {
	client, err := smartcampus.NewClient(
		smartcampus.WithBaseURL("http://localhost:8080/api"),
		smartcampus.WithCredentials("your-client-id", "your-client-secret"),
		smartcampus.WithTimeout(30*time.Second),
	)
	if err != nil {
		log.Fatal(err)
	}

	ctx := context.Background()

	// 1. List departments
	fmt.Println("=== Departments ===")
	departments, err := client.Departments.List(ctx, &smartcampus.ListOptions{Page: 0, Size: 5})
	if err != nil {
		log.Fatal(err)
	}
	for _, dept := range departments.Content {
		fmt.Printf("  [%d] %s (%s)\n", dept.ID, dept.Name, dept.Code)
	}

	// 2. Create a department
	fmt.Println("\n=== Create Department ===")
	newDept, err := client.Departments.Create(ctx, &smartcampus.CreateDepartmentRequest{
		Name:        "Artificial Intelligence",
		Code:        "AI",
		Description: "Department of AI and Machine Learning",
	})
	if err != nil {
		log.Fatal(err)
	}
	fmt.Printf("  Created: [%d] %s\n", newDept.ID, newDept.Name)

	// 3. Get department by ID
	fmt.Println("\n=== Get Department ===")
	dept, err := client.Departments.Get(ctx, newDept.ID)
	if err != nil {
		log.Fatal(err)
	}
	fmt.Printf("  Name: %s\n", dept.Name)

	// 4. Update department
	fmt.Println("\n=== Update Department ===")
	err = client.Departments.Update(ctx, newDept.ID, &smartcampus.UpdateDepartmentRequest{
		Description: "Department of Artificial Intelligence and Data Science",
	})
	if err != nil {
		log.Fatal(err)
	}
	fmt.Println("  Updated successfully")

	// 5. List programs
	fmt.Println("\n=== Programs ===")
	programs, err := client.Programs.List(ctx, &smartcampus.ListOptions{DepartmentID: dept.ID})
	if err != nil {
		log.Fatal(err)
	}
	for _, program := range programs.Content {
		fmt.Printf("  [%d] %s\n", program.ID, program.Name)
	}

	// 6. Dashboard stats
	fmt.Println("\n=== Dashboard Stats ===")
	stats, err := client.Dashboard.GetStats(ctx)
	if err != nil {
		log.Fatal(err)
	}
	fmt.Printf("  Departments: %d\n", stats.TotalDepartments)
	fmt.Printf("  Programs: %d\n", stats.TotalPrograms)
	fmt.Printf("  Modules: %d\n", stats.TotalModules)
	fmt.Printf("  Teachers: %d\n", stats.TotalTeachers)

	// 7. Search
	fmt.Println("\n=== Search ===")
	results, err := client.Search.Query(ctx, "computer science")
	if err != nil {
		log.Fatal(err)
	}
	fmt.Printf("  Found %d results\n", results.Total)

	// 8. Export
	fmt.Println("\n=== Export ===")
	pdf, err := client.Export.Departments(ctx, smartcampus.ExportFormatPDF)
	if err != nil {
		log.Fatal(err)
	}
	fmt.Printf("  Generated PDF: %d bytes\n", len(pdf))

	// 9. Cleanup
	fmt.Println("\n=== Cleanup ===")
	err = client.Departments.Delete(ctx, newDept.ID)
	if err != nil {
		log.Fatal(err)
	}
	fmt.Println("  Deleted department")
}

// Error handling example
func handleError(err error) {
	var notFound *smartcampus.NotFoundError
	var validation *smartcampus.ValidationError
	var rateLimit *smartcampus.RateLimitError
	var apiErr *smartcampus.APIError

	switch {
	case errors.As(err, &notFound):
		fmt.Println("Not found:", err.Error())
	case errors.As(err, &validation):
		for _, d := range validation.Details {
			fmt.Printf("  Validation: %s - %s\n", d.Field, d.Message)
		}
	case errors.As(err, &rateLimit):
		fmt.Printf("Rate limited. Retry after: %ds\n", rateLimit.RetryAfter)
	case errors.As(err, &apiErr):
		fmt.Printf("API error: %d - %s\n", apiErr.Status, apiErr.Message)
	default:
		fmt.Println("Unexpected error:", err)
	}
}
