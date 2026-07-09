"""
Basic SmartCampus SDK example.

Run: python basic_example.py
"""

from smartcampus import SmartCampusClient
from smartcampus.exceptions import (
    NotFoundError,
    ValidationError,
    RateLimitError,
    SmartCampusError,
)


def main():
    client = SmartCampusClient(
        base_url="http://localhost:8080/api",
        client_id="your-client-id",
        client_secret="your-client-secret",
    )

    try:
        # 1. List departments
        print("=== Departments ===")
        departments = client.departments.list(page=0, size=5)
        for dept in departments.content:
            print(f"  [{dept.id}] {dept.name} ({dept.code})")

        # 2. Create a department
        print("\n=== Create Department ===")
        new_dept = client.departments.create(
            name="Artificial Intelligence",
            code="AI",
            description="Department of AI and Machine Learning",
        )
        print(f"  Created: [{new_dept.id}] {new_dept.name}")

        # 3. Get department by ID
        print("\n=== Get Department ===")
        dept = client.departments.get(new_dept.id)
        print(f"  Name: {dept.name}")

        # 4. Update department
        print("\n=== Update Department ===")
        client.departments.update(
            new_dept.id,
            description="Department of Artificial Intelligence and Data Science",
        )
        print("  Updated successfully")

        # 5. List programs
        print("\n=== Programs ===")
        programs = client.programs.list(department_id=dept.id)
        for program in programs.content:
            print(f"  [{program.id}] {program.name}")

        # 6. Dashboard stats
        print("\n=== Dashboard Stats ===")
        stats = client.dashboard.get_stats()
        print(f"  Departments: {stats.total_departments}")
        print(f"  Programs: {stats.total_programs}")
        print(f"  Modules: {stats.total_modules}")
        print(f"  Teachers: {stats.total_teachers}")

        # 7. Search
        print("\n=== Search ===")
        results = client.search.query("computer science")
        print(f"  Found {results.total} results")

        # 8. Export
        print("\n=== Export ===")
        pdf = client.export.departments(format="pdf")
        print(f"  Generated PDF: {len(pdf)} bytes")

        # 9. Cleanup
        print("\n=== Cleanup ===")
        client.departments.delete(new_dept.id)
        print("  Deleted department")

    except NotFoundError:
        print("Not found")
    except ValidationError as e:
        for detail in e.details:
            print(f"  Validation: {detail['field']} - {detail['message']}")
    except RateLimitError as e:
        print(f"Rate limited. Retry after: {e.retry_after}s")
    except SmartCampusError as e:
        print(f"API error: {e.status} - {e.message}")


if __name__ == "__main__":
    main()
