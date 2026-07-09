package fr.smartcampus.sdk.example;

import fr.smartcampus.sdk.SmartCampusClient;
import fr.smartcampus.sdk.models.*;
import fr.smartcampus.sdk.exceptions.*;

import java.util.List;

/**
 * Basic SmartCampus SDK example.
 *
 * Run: mvn exec:java -Dexec.mainClass="fr.smartcampus.sdk.example.BasicExample"
 */
public class BasicExample {

    public static void main(String[] args) {
        // Initialize client
        SmartCampusClient client = SmartCampusClient.builder()
                .baseUrl("http://localhost:8080/api")
                .credentials("admin", "admin123")
                .build();

        try {
            // 1. List departments
            System.out.println("=== Departments ===");
            Page<Department> departments = client.departments().list(PageRequest.of(0, 5));
            for (Department dept : departments.getContent()) {
                System.out.printf("  [%d] %s (%s)%n", dept.getId(), dept.getName(), dept.getCode());
            }

            // 2. Create a department
            System.out.println("\n=== Create Department ===");
            Department newDept = client.departments().create(
                    Department.builder()
                            .name("Artificial Intelligence")
                            .code("AI")
                            .description("Department of AI and Machine Learning")
                            .build()
            );
            System.out.printf("  Created: [%d] %s%n", newDept.getId(), newDept.getName());

            // 3. Get department by ID
            System.out.println("\n=== Get Department ===");
            Department dept = client.departments().get(newDept.getId());
            System.out.printf("  Name: %s%n", dept.getName());

            // 4. Update department
            System.out.println("\n=== Update Department ===");
            client.departments().update(newDept.getId(),
                    Department.builder()
                            .description("Department of Artificial Intelligence and Data Science")
                            .build()
            );
            System.out.println("  Updated successfully");

            // 5. List programs
            System.out.println("\n=== Programs ===");
            Page<Program> programs = client.programs().list(
                    PageRequest.builder().departmentId(dept.getId()).build()
            );
            for (Program program : programs.getContent()) {
                System.out.printf("  [%d] %s%n", program.getId(), program.getName());
            }

            // 6. Dashboard stats
            System.out.println("\n=== Dashboard Stats ===");
            DashboardStats stats = client.dashboard().getStats();
            System.out.printf("  Departments: %d%n", stats.getTotalDepartments());
            System.out.printf("  Programs: %d%n", stats.getTotalPrograms());
            System.out.printf("  Modules: %d%n", stats.getTotalModules());
            System.out.printf("  Teachers: %d%n", stats.getTotalTeachers());

            // 7. Search
            System.out.println("\n=== Search ===");
            SearchResults results = client.search().query("computer science");
            System.out.printf("  Found %d results%n", results.getTotal());

            // 8. Export
            System.out.println("\n=== Export ===");
            byte[] pdf = client.export().departments(ExportFormat.PDF);
            System.out.printf("  Generated PDF: %d bytes%n", pdf.length);

            // 9. Cleanup
            System.out.println("\n=== Cleanup ===");
            client.departments().delete(newDept.getId());
            System.out.println("  Deleted department");

        } catch (NotFoundException e) {
            System.err.println("Not found: " + e.getMessage());
        } catch (ValidationException e) {
            e.getDetails().forEach(d ->
                    System.err.printf("  Validation: %s - %s%n", d.getField(), d.getMessage())
            );
        } catch (RateLimitException e) {
            System.err.println("Rate limited. Retry after: " + e.getRetryAfter() + "s");
        } catch (SmartCampusException e) {
            System.err.printf("API error: %d - %s%n", e.getStatus(), e.getMessage());
        }
    }
}
