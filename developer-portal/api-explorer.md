# API Explorer

Interactive documentation for exploring and testing the SmartCampus API.

## Overview

The API Explorer provides a comprehensive interface for discovering, testing, and understanding all SmartCampus API endpoints. Use it to:

- Browse available endpoints
- Test API calls in real-time
- View request/response examples
- Download SDKs and collections

## Base URL

```
Production: https://api.smartcampus.dev/api
Staging:    https://staging-api.smartcampus.dev/api
Local:      http://localhost:8080/api
```

## Authentication

All API requests require a valid JWT Bearer token in the `Authorization` header.

### Get Token

```http
POST /auth/login
Content-Type: application/json

{
  "username": "your_username",
  "password": "your_password"
}
```

**Response:**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000
}
```

### Use Token

```http
GET /departments
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

## API Endpoints

### Authentication

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/auth/login` | Authenticate user |
| POST | `/auth/register` | Register new user |
| POST | `/auth/refresh` | Refresh token |
| GET | `/auth/me` | Get current user |
| POST | `/auth/forgot-password` | Request password reset |
| POST | `/auth/reset-password` | Reset password |
| PUT | `/auth/change-password` | Change password |

### Departments

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/departements` | List all departments |
| GET | `/departements/{id}` | Get department by ID |
| POST | `/departements` | Create department |
| PUT | `/departements/{id}` | Update department |
| DELETE | `/departements/{id}` | Delete department |

### Programs (Filieres)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/filieres` | List all programs |
| GET | `/filieres/by-departement/{id}` | Get programs by department |
| POST | `/filieres` | Create program |
| PUT | `/filieres/{id}` | Update program |
| DELETE | `/filieres/{id}` | Delete program |

### Accreditations

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/accreditations` | List all accreditations |
| GET | `/accreditations/by-filiere/{id}` | Get accreditations by program |
| POST | `/accreditations` | Create accreditation |
| PUT | `/accreditations/{id}` | Update accreditation |
| DELETE | `/accreditations/{id}` | Delete accreditation |

### Stages (Etapes)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/etapes` | List all stages |
| GET | `/etapes/by-accreditation/{id}` | Get stages by accreditation |
| POST | `/etapes` | Create stage |
| PUT | `/etapes/{id}` | Update stage |
| DELETE | `/etapes/{id}` | Delete stage |

### Modules

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/modules` | List all modules |
| GET | `/modules/by-accreditation/{id}` | Get modules by accreditation |
| POST | `/modules` | Create module |
| PUT | `/modules/{id}` | Update module |
| DELETE | `/modules/{id}` | Delete module |

### Module Elements

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/elements` | List all elements |
| GET | `/elements/by-module/{id}` | Get elements by module |
| POST | `/elements` | Create element |
| PUT | `/elements/{id}` | Update element |
| DELETE | `/elements/{id}` | Delete element |

### Pedagogical Activities

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/activites` | List all activities |
| GET | `/activites/by-element/{id}` | Get activities by element |
| POST | `/activites` | Create activity |
| PUT | `/activites/{id}` | Update activity |
| DELETE | `/activites/{id}` | Delete activity |

### Teachers (Enseignants)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/enseignants` | List all teachers |
| GET | `/enseignants/permanent` | List permanent teachers |
| GET | `/enseignants/vacataire` | List adjunct teachers |
| GET | `/enseignants/search?q={query}` | Search teachers |
| POST | `/enseignants/permanent` | Create permanent teacher |
| POST | `/enseignants/vacataire` | Create adjunct teacher |
| PUT | `/enseignants/{id}` | Update teacher |
| DELETE | `/enseignants/{id}` | Delete teacher |

### Diplomas

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/diplomes` | List all diplomas |
| GET | `/diplomes/by-enseignant/{id}` | Get diplomas by teacher |
| POST | `/diplomes` | Create diploma |
| PUT | `/diplomes/{id}` | Update diploma |
| DELETE | `/diplomes/{id}` | Delete diploma |

### Academic Years

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/annees-universitaires` | List all academic years |
| GET | `/annees-universitaires/{id}` | Get academic year |
| POST | `/annees-universitaires` | Create academic year |
| PUT | `/annees-universitaires/{id}` | Update academic year |
| DELETE | `/annees-universitaires/{id}` | Delete academic year |

### Teaching Periods

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/periodes` | List all periods |
| GET | `/periodes/by-annee/{id}` | Get periods by academic year |
| POST | `/periodes` | Create period |
| PUT | `/periodes/{id}` | Update period |
| DELETE | `/periodes/{id}` | Delete period |

### Meetings (Reunions)

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/reunions` | List all meetings |
| POST | `/reunions` | Create meeting |
| POST | `/reunions/{id}/participants/{teacherId}` | Add participant |
| DELETE | `/reunions/{id}/participants/{teacherId}` | Remove participant |
| DELETE | `/reunions/{id}` | Delete meeting |

### Coordinations

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/coordinations` | List all coordinations |
| GET | `/coordinations/by-module/{id}` | Get by module |
| GET | `/coordinations/by-enseignant/{id}` | Get by teacher |
| POST | `/coordinations` | Create coordination |
| PUT | `/coordinations/{id}` | Update coordination |
| DELETE | `/coordinations/{id}` | Delete coordination |

### Teaching Assignments

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/affectations-enseignement` | List all assignments |
| GET | `/affectations-enseignement/by-enseignant/{id}` | Get by teacher |
| GET | `/affectations-enseignement/by-activite/{id}` | Get by activity |
| POST | `/affectations-enseignement` | Create assignment |
| PUT | `/affectations-enseignement/{id}` | Update assignment |
| DELETE | `/affectations-enseignement/{id}` | Delete assignment |

### Dashboard

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/dashboard/stats` | Get dashboard statistics |

### Search

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/search?q={query}` | Global search |

### Export

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/export/departments/pdf` | Export departments as PDF |
| GET | `/export/departments/excel` | Export departments as Excel |
| GET | `/export/departments/csv` | Export departments as CSV |
| GET | `/export/teachers/pdf` | Export teachers as PDF |
| GET | `/export/teachers/excel` | Export teachers as Excel |
| GET | `/export/modules/pdf` | Export modules as PDF |
| GET | `/export/modules/excel` | Export modules as Excel |

### Notifications

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/notifications/user/{userId}` | Get user notifications |
| GET | `/notifications/user/{userId}/unread-count` | Get unread count |
| PUT | `/notifications/{id}/read` | Mark as read |
| PUT | `/notifications/user/{userId}/read-all` | Mark all as read |
| DELETE | `/notifications/{id}` | Delete notification |

### Audit Logs

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/audit-logs` | List audit logs |

### File Upload

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/files/upload` | Upload file |
| GET | `/files/{directory}/{filename}` | Download file |
| DELETE | `/files/{directory}/{filename}` | Delete file |

## Postman Collection

Import the SmartCampus API collection into Postman:

1. Download the collection file from the portal
2. Open Postman and click **Import**
3. Select the downloaded file
4. Set up environment variables:
   - `baseUrl`: Your API base URL
   - `accessToken`: Your JWT token

## OpenAPI Specification

Download the OpenAPI 3.0 specification:

```bash
curl -o smartcampus-api.yaml https://api.smartcampus.dev/api-docs
```

### Generate Client Libraries

```bash
# TypeScript
openapi-generator-cli generate -i smartcampus-api.yaml -g typescript-axios -o ./sdk/typescript

# Python
openapi-generator-cli generate -i smartcampus-api.yaml -g python -o ./sdk/python

# Java
openapi-generator-cli generate -i smartcampus-api.yaml -g java -o ./sdk/java
```

## Rate Limits

| Tier | Requests per minute | Requests per day |
|------|---------------------|------------------|
| Free | 60 | 1,000 |
| Pro | 300 | 10,000 |
| Enterprise | 1,000 | 100,000 |

## Error Codes

| Code | Description |
|------|-------------|
| 400 | Bad Request - Invalid input |
| 401 | Unauthorized - Authentication required |
| 403 | Forbidden - Insufficient permissions |
| 404 | Not Found - Resource does not exist |
| 409 | Conflict - Resource already exists |
| 422 | Unprocessable Entity - Validation failed |
| 429 | Too Many Requests - Rate limit exceeded |
| 500 | Internal Server Error - Server error |

---

*Interactive API explorer available at https://api.smartcampus.dev/explorer*
