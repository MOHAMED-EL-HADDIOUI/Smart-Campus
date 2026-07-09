# API Reference

Base URL: `http://localhost:8080/api`

All endpoints (except authentication) require a valid JWT Bearer token in the `Authorization` header.

## Table of Contents

- [Authentication](#authentication)
- [Departments](#departments)
- [Programs](#programs)
- [Modules](#modules)
- [Teachers](#teachers)
- [Academic Years](#academic-years)
- [Teaching Assignments](#teaching-assignments)
- [Dashboard](#dashboard)
- [Export](#export)
- [Search](#search)
- [Bulk Operations](#bulk-operations)

---

## Authentication

### POST /auth/login
Authenticate and receive JWT tokens.

### POST /auth/register
Create a new user account.

### POST /auth/refresh
Refresh an access token.

---

## Departments

### GET /departments
List all departments with pagination.

**Query Parameters:**
| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| page | int | 0 | Page number |
| size | int | 10 | Items per page |
| sort | string | id,asc | Sort field and direction |
| search | string | - | Filter by name/code |

### POST /departments
Create a new department.

**Request Body:**
```json
{
  "name": "Computer Science",
  "code": "CS",
  "description": "Department of Computer Science"
}
```

### GET /departments/{id}
Get a department by ID.

### PUT /departments/{id}
Update a department.

### DELETE /departments/{id}
Delete a department.

### GET /departments/{id}/programs
List programs in a department.

---

## Programs

### GET /programs
List all programs.

### POST /programs
Create a program.

**Request Body:**
```json
{
  "name": "License Informatique",
  "code": "LI",
  "departmentId": 1,
  "level": "LICENCE"
}
```

### GET /programs/{id}
Get a program by ID.

### PUT /programs/{id}
Update a program.

### DELETE /programs/{id}
Delete a program.

### GET /programs/{id}/modules
List modules in a program.

---

## Modules

### GET /modules
List all modules.

### POST /modules
Create a module.

### GET /modules/{id}
Get a module by ID.

### PUT /modules/{id}
Update a module.

### DELETE /modules/{id}
Delete a module.

### GET /modules/{id}/elements
List module elements (CM, TD, TP).

---

## Teachers

### GET /teachers
List all teachers.

**Query Parameters:**
| Parameter | Type | Default | Description |
|-----------|------|---------|-------------|
| type | string | - | Filter: PERMANENT, VACATAIRE |
| departmentId | long | - | Filter by department |

### POST /teachers
Create a teacher.

### GET /teachers/{id}
Get a teacher by ID.

### PUT /teachers/{id}
Update a teacher.

### DELETE /teachers/{id}
Delete a teacher.

### GET /teachers/{id}/assignments
List teaching assignments.

---

## Academic Years

### GET /academic-years
List academic years.

### POST /academic-years
Create an academic year.

### GET /academic-years/{id}
Get an academic year.

### PUT /academic-years/{id}
Update an academic year.

### GET /academic-years/{id}/periods
List teaching periods.

---

## Teaching Assignments

### GET /assignments
List all assignments.

### POST /assignments
Create an assignment.

### GET /assignments/{id}
Get an assignment.

### PUT /assignments/{id}
Update an assignment.

### DELETE /assignments/{id}
Delete an assignment.

---

## Dashboard

### GET /dashboard/stats
Get aggregate statistics.

**Response:**
```json
{
  "totalDepartments": 12,
  "totalPrograms": 48,
  "totalModules": 320,
  "totalTeachers": 156,
  "totalStudents": 8500
}
```

### GET /dashboard/department-stats
Get per-department statistics.

### GET /dashboard/trends
Get monthly activity trends.

---

## Export

### GET /export/departments?format=pdf
Export departments as PDF, Excel, or CSV.

**Supported formats:** `pdf`, `xlsx`, `csv`

### GET /export/modules?format=xlsx
Export modules report.

---

## Search

### GET /search?q={query}
Global search across all entities.

**Query Parameters:**
| Parameter | Type | Description |
|-----------|------|-------------|
| q | string | Search query (required) |
| type | string | Filter by entity type |
| limit | int | Max results (default 20) |

---

## Bulk Operations

### POST /bulk/departments
Bulk create/update departments.

### POST /bulk/modules
Bulk create/update modules.

### POST /bulk/assignments
Bulk create/update assignments.

**Request Body:**
```json
{
  "operation": "create",
  "items": [
    { "name": "Dept 1", "code": "D1" },
    { "name": "Dept 2", "code": "D2" }
  ]
}
```

---

## Common Response Formats

### Paginated Response
```json
{
  "content": [...],
  "totalElements": 100,
  "totalPages": 10,
  "size": 10,
  "number": 0
}
```

### Error Response
```json
{
  "status": 400,
  "error": "Bad Request",
  "message": "Validation failed",
  "timestamp": "2026-07-07T12:00:00Z"
}
```
