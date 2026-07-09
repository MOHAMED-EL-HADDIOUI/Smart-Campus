# SmartCampus API Book

Complete API documentation for SmartCampus Enterprise v2.0.

**Version:** 2.0  
**Last Updated:** July 2026  
**Base URL:** `http://localhost:8080/api`

---

## Table of Contents

1. [Authentication](#1-authentication)
2. [API Endpoints](#2-api-endpoints)
3. [Request/Response Formats](#3-requestresponse-formats)
4. [Error Codes](#4-error-codes)
5. [Rate Limiting](#5-rate-limiting)
6. [WebSocket API](#6-websocket-api)
7. [Mobile API](#7-mobile-api)

---

## 1. Authentication

### 1.1 Login

**Endpoint:** `POST /api/auth/login`

**Request:**
```json
{
  "username": "admin",
  "password": "password123"
}
```

**Response (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 900000,
  "user": {
    "id": 1,
    "username": "admin",
    "email": "admin@university.edu",
    "role": "ADMIN"
  }
}
```

### 1.2 Register

**Endpoint:** `POST /api/auth/register`

**Request:**
```json
{
  "username": "newuser",
  "email": "user@university.edu",
  "password": "securePassword123",
  "role": "TEACHER"
}
```

**Response (201 Created):**
```json
{
  "id": 2,
  "username": "newuser",
  "email": "user@university.edu",
  "role": "TEACHER"
}
```

### 1.3 Refresh Token

**Endpoint:** `POST /api/auth/refresh`

**Request:**
```json
{
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9..."
}
```

**Response (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 900000
}
```

### 1.4 Logout

**Endpoint:** `POST /api/auth/logout`

**Headers:**
```
Authorization: Bearer <accessToken>
```

**Response (200 OK):**
```json
{
  "message": "Logged out successfully"
}
```

### 1.5 Forgot Password

**Endpoint:** `POST /api/auth/forgot-password`

**Request:**
```json
{
  "email": "user@university.edu"
}
```

**Response (200 OK):**
```json
{
  "message": "Password reset email sent"
}
```

### 1.6 Reset Password

**Endpoint:** `POST /api/auth/reset-password`

**Request:**
```json
{
  "token": "reset-token-uuid",
  "newPassword": "newSecurePassword123"
}
```

**Response (200 OK):**
```json
{
  "message": "Password reset successful"
}
```

---

## 2. API Endpoints

### 2.1 Authentication Endpoints

| Method | Endpoint | Description | Auth Required |
|--------|----------|-------------|---------------|
| POST | `/api/auth/login` | Authenticate user | No |
| POST | `/api/auth/register` | Register new user | No |
| POST | `/api/auth/refresh` | Refresh access token | No |
| POST | `/api/auth/logout` | Invalidate tokens | Yes |
| POST | `/api/auth/forgot-password` | Request password reset | No |
| POST | `/api/auth/reset-password` | Reset password | No |

### 2.2 Department Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/departments` | List all departments | ADMIN, HEAD_OF_DEPT, READ_ONLY |
| GET | `/api/departments/{id}` | Get department by ID | ADMIN, HEAD_OF_DEPT, READ_ONLY |
| POST | `/api/departments` | Create department | ADMIN |
| PUT | `/api/departments/{id}` | Update department | ADMIN, HEAD_OF_DEPT |
| DELETE | `/api/departments/{id}` | Delete department | ADMIN |

**List Departments Example:**
```bash
curl -X GET http://localhost:8080/api/departments?page=0&size=20 \
  -H "Authorization: Bearer <token>"
```

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "name": "Computer Science",
      "code": "CS",
      "createdAt": "2024-01-15T10:30:00",
      "updatedAt": "2024-01-15T10:30:00"
    }
  ],
  "page": 0,
  "size": 20,
  "totalElements": 1,
  "totalPages": 1
}
```

### 2.3 Filiere (Program) Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/filieres` | List all filieres | ADMIN, HEAD_OF_DEPT, READ_ONLY |
| GET | `/api/filieres/{id}` | Get filiere by ID | ADMIN, HEAD_OF_DEPT, READ_ONLY |
| GET | `/api/filieres/department/{deptId}` | List filieres by department | ADMIN, HEAD_OF_DEPT, READ_ONLY |
| POST | `/api/filieres` | Create filiere | ADMIN, HEAD_OF_DEPT |
| PUT | `/api/filieres/{id}` | Update filiere | ADMIN, HEAD_OF_DEPT |
| DELETE | `/api/filieres/{id}` | Delete filiere | ADMIN |

### 2.4 Accreditation Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/accreditations` | List all accreditations | ADMIN, HEAD_OF_DEPT, READ_ONLY |
| GET | `/api/accreditations/{id}` | Get accreditation by ID | ADMIN, HEAD_OF_DEPT, READ_ONLY |
| POST | `/api/accreditations` | Create accreditation | ADMIN, HEAD_OF_DEPT |
| PUT | `/api/accreditations/{id}` | Update accreditation | ADMIN, HEAD_OF_DEPT |
| DELETE | `/api/accreditations/{id}` | Delete accreditation | ADMIN |

### 2.5 Etape (Level) Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/etapes` | List all etapes | ADMIN, HEAD_OF_DEPT, COORDINATOR, TEACHER, READ_ONLY |
| GET | `/api/etapes/{id}` | Get etape by ID | ADMIN, HEAD_OF_DEPT, COORDINATOR, TEACHER, READ_ONLY |
| GET | `/api/etapes/accreditation/{accId}` | List etapes by accreditation | ADMIN, HEAD_OF_DEPT, COORDINATOR, TEACHER, READ_ONLY |
| POST | `/api/etapes` | Create etape | ADMIN, HEAD_OF_DEPT |
| PUT | `/api/etapes/{id}` | Update etape | ADMIN, HEAD_OF_DEPT |
| DELETE | `/api/etapes/{id}` | Delete etape | ADMIN |

### 2.6 Module Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/modules` | List all modules | ALL ROLES |
| GET | `/api/modules/{id}` | Get module by ID | ALL ROLES |
| GET | `/api/modules/accreditation/{accId}` | List modules by accreditation | ALL ROLES |
| POST | `/api/modules` | Create module | ADMIN, HEAD_OF_DEPT |
| PUT | `/api/modules/{id}` | Update module | ADMIN, HEAD_OF_DEPT, COORDINATOR |
| DELETE | `/api/modules/{id}` | Delete module | ADMIN |

### 2.7 Element de Module Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/elements` | List all elements | ALL ROLES |
| GET | `/api/elements/{id}` | Get element by ID | ALL ROLES |
| GET | `/api/elements/module/{moduleId}` | List elements by module | ALL ROLES |
| POST | `/api/elements` | Create element | ADMIN, HEAD_OF_DEPT, COORDINATOR |
| PUT | `/api/elements/{id}` | Update element | ADMIN, HEAD_OF_DEPT, COORDINATOR |
| DELETE | `/api/elements/{id}` | Delete element | ADMIN |

### 2.8 Activite Pedagogique Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/activities` | List all activities | ALL ROLES |
| GET | `/api/activities/{id}` | Get activity by ID | ALL ROLES |
| GET | `/api/activities/element/{elementId}` | List activities by element | ALL ROLES |
| POST | `/api/activities` | Create activity | ADMIN, HEAD_OF_DEPT, COORDINATOR |
| PUT | `/api/activities/{id}` | Update activity | ADMIN, HEAD_OF_DEPT, COORDINATOR |
| DELETE | `/api/activities/{id}` | Delete activity | ADMIN |

### 2.9 Enseignant (Teacher) Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/teachers` | List all teachers | ADMIN, HEAD_OF_DEPT, COORDINATOR, READ_ONLY |
| GET | `/api/teachers/{id}` | Get teacher by ID | ADMIN, HEAD_OF_DEPT, COORDINATOR, READ_ONLY |
| GET | `/api/teachers/permanent` | List permanent teachers | ADMIN, HEAD_OF_DEPT, READ_ONLY |
| GET | `/api/teachers/vacataire` | List adjunct teachers | ADMIN, HEAD_OF_DEPT, READ_ONLY |
| POST | `/api/teachers` | Create teacher | ADMIN, HEAD_OF_DEPT |
| PUT | `/api/teachers/{id}` | Update teacher | ADMIN, HEAD_OF_DEPT |
| DELETE | `/api/teachers/{id}` | Delete teacher | ADMIN |

### 2.10 Annee Universitaire Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/academic-years` | List all academic years | ALL ROLES |
| GET | `/api/academic-years/{id}` | Get academic year by ID | ALL ROLES |
| GET | `/api/academic-years/active` | Get active academic year | ALL ROLES |
| POST | `/api/academic-years` | Create academic year | ADMIN |
| PUT | `/api/academic-years/{id}` | Update academic year | ADMIN |
| DELETE | `/api/academic-years/{id}` | Delete academic year | ADMIN |

### 2.11 Periode Enseignement Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/periods` | List all periods | ALL ROLES |
| GET | `/api/periods/{id}` | Get period by ID | ALL ROLES |
| GET | `/api/periods/academic-year/{yearId}` | List periods by year | ALL ROLES |
| POST | `/api/periods` | Create period | ADMIN |
| PUT | `/api/periods/{id}` | Update period | ADMIN |
| DELETE | `/api/periods/{id}` | Delete period | ADMIN |

### 2.12 Coordination Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/coordinations` | List all coordinations | ALL ROLES |
| GET | `/api/coordinations/{id}` | Get coordination by ID | ALL ROLES |
| POST | `/api/coordinations` | Create coordination | ADMIN, HEAD_OF_DEPT |
| PUT | `/api/coordinations/{id}` | Update coordination | ADMIN, HEAD_OF_DEPT, COORDINATOR |
| DELETE | `/api/coordinations/{id}` | Delete coordination | ADMIN |

### 2.13 Affectation Enseignement Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/assignments` | List all assignments | ALL ROLES |
| GET | `/api/assignments/{id}` | Get assignment by ID | ALL ROLES |
| POST | `/api/assignments` | Create assignment | ADMIN, HEAD_OF_DEPT |
| PUT | `/api/assignments/{id}` | Update assignment | ADMIN, HEAD_OF_DEPT, COORDINATOR |
| DELETE | `/api/assignments/{id}` | Delete assignment | ADMIN |

### 2.14 Reunion Annuelle Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/meetings` | List all meetings | ALL ROLES |
| GET | `/api/meetings/{id}` | Get meeting by ID | ALL ROLES |
| POST | `/api/meetings` | Create meeting | ADMIN, HEAD_OF_DEPT |
| PUT | `/api/meetings/{id}` | Update meeting | ADMIN, HEAD_OF_DEPT |
| DELETE | `/api/meetings/{id}` | Delete meeting | ADMIN |

### 2.15 Export Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/export/departments/pdf` | Export departments as PDF | ADMIN, HEAD_OF_DEPT |
| GET | `/api/export/departments/excel` | Export departments as Excel | ADMIN, HEAD_OF_DEPT |
| GET | `/api/export/departments/csv` | Export departments as CSV | ADMIN, HEAD_OF_DEPT |
| GET | `/api/export/teachers/pdf` | Export teachers as PDF | ADMIN, HEAD_OF_DEPT |
| GET | `/api/export/teachers/excel` | Export teachers as Excel | ADMIN, HEAD_OF_DEPT |
| GET | `/api/export/modules/pdf` | Export modules as PDF | ADMIN, HEAD_OF_DEPT |
| GET | `/api/export/modules/excel` | Export modules as Excel | ADMIN, HEAD_OF_DEPT |

### 2.16 Dashboard Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/dashboard` | Get dashboard statistics | ALL ROLES |
| GET | `/api/dashboard/summary` | Get summary statistics | ALL ROLES |

### 2.17 Search Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/search` | Search across all entities | ALL ROLES |
| GET | `/api/search/departments` | Search departments | ALL ROLES |
| GET | `/api/search/modules` | Search modules | ALL ROLES |
| GET | `/api/search/teachers` | Search teachers | ALL ROLES |

### 2.18 Audit Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/audit` | List audit logs | ADMIN |
| GET | `/api/audit/{id}` | Get audit log by ID | ADMIN |
| GET | `/api/audit/entity/{entityName}` | Get audit logs for entity | ADMIN |
| GET | `/api/audit/user/{username}` | Get audit logs for user | ADMIN |

### 2.19 User Endpoints

| Method | Endpoint | Description | Roles |
|--------|----------|-------------|-------|
| GET | `/api/users` | List all users | ADMIN |
| GET | `/api/users/{id}` | Get user by ID | ADMIN |
| PUT | `/api/users/{id}` | Update user | ADMIN |
| DELETE | `/api/users/{id}` | Delete user | ADMIN |
| GET | `/api/users/me` | Get current user profile | ALL ROLES |
| PUT | `/api/users/me` | Update current user profile | ALL ROLES |

---

## 3. Request/Response Formats

### 3.1 Standard Response Format

**Success Response:**
```json
{
  "success": true,
  "data": { ... },
  "message": "Operation completed successfully"
}
```

**Error Response:**
```json
{
  "success": false,
  "error": {
    "code": "RESOURCE_NOT_FOUND",
    "message": "Resource not found with id: 123",
    "details": { ... }
  }
}
```

### 3.2 Paginated Response Format

```json
{
  "content": [ ... ],
  "page": 0,
  "size": 20,
  "totalElements": 150,
  "totalPages": 8
}
```

**Pagination Parameters:**

| Parameter | Default | Description |
|-----------|---------|-------------|
| `page` | 0 | Page number (0-indexed) |
| `size` | 20 | Items per page |
| `sortBy` | `id` | Sort field |
| `sortDir` | `asc` | Sort direction (asc/desc) |

### 3.3 Request Body Examples

**Create Department:**
```json
{
  "name": "Computer Science",
  "code": "CS"
}
```

**Create Module:**
```json
{
  "name": "Database Systems",
  "code": "DBS",
  "volumeHoraire": 48,
  "accreditationId": 1
}
```

**Create Teacher:**
```json
{
  "nom": "Smith",
  "prenom": "John",
  "email": "john.smith@university.edu",
  "type": "PERMANENT",
  "grade": "PROFESSEUR"
}
```

### 3.4 Response Body Examples

**Department Response:**
```json
{
  "id": 1,
  "name": "Computer Science",
  "code": "CS",
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

**Module Response:**
```json
{
  "id": 1,
  "name": "Database Systems",
  "code": "DBS",
  "volumeHoraire": 48,
  "accreditation": {
    "id": 1,
    "dateDebut": "2024-09-01",
    "dateFin": "2025-06-30"
  },
  "createdAt": "2024-01-15T10:30:00",
  "updatedAt": "2024-01-15T10:30:00"
}
```

---

## 4. Error Codes

### 4.1 HTTP Status Codes

| Code | Description |
|------|-------------|
| `200` | OK - Request successful |
| `201` | Created - Resource created |
| `204` | No Content - Successful deletion |
| `400` | Bad Request - Invalid input |
| `401` | Unauthorized - Authentication required |
| `403` | Forbidden - Insufficient permissions |
| `404` | Not Found - Resource not found |
| `409` | Conflict - Resource already exists |
| `422` | Unprocessable Entity - Validation error |
| `429` | Too Many Requests - Rate limit exceeded |
| `500` | Internal Server Error - Server error |

### 4.2 Application Error Codes

| Code | Message | Description |
|------|---------|-------------|
| `RESOURCE_NOT_FOUND` | Resource not found | Requested entity does not exist |
| `VALIDATION_ERROR` | Validation failed | Request body validation failed |
| `DUPLICATE_RESOURCE` | Resource already exists | Unique constraint violation |
| `UNAUTHORIZED` | Authentication required | Valid JWT token required |
| `FORBIDDEN` | Insufficient permissions | User role lacks required permission |
| `INVALID_TOKEN` | Invalid token | JWT token is invalid or expired |
| `DATABASE_ERROR` | Database error | Database operation failed |
| `EXTERNAL_SERVICE_ERROR` | External service error | Third-party service unavailable |

### 4.3 Validation Error Format

```json
{
  "success": false,
  "error": {
    "code": "VALIDATION_ERROR",
    "message": "Validation failed",
    "details": {
      "fieldErrors": [
        {
          "field": "name",
          "message": "Name is required",
          "rejectedValue": ""
        },
        {
          "field": "email",
          "message": "Invalid email format",
          "rejectedValue": "invalid-email"
        }
      ]
    }
  }
}
```

---

## 5. Rate Limiting

### 5.1 Rate Limits

| Endpoint Category | Rate Limit | Burst |
|-------------------|------------|-------|
| General API | 10 requests/second | 20 |
| Authentication | 5 requests/minute | 5 |
| Export | 1 request/second | 5 |

### 5.2 Rate Limit Headers

```http
X-RateLimit-Limit: 10
X-RateLimit-Remaining: 7
X-RateLimit-Reset: 1700000060
```

### 5.3 Rate Limit Response

**429 Too Many Requests:**
```json
{
  "success": false,
  "error": {
    "code": "RATE_LIMIT_EXCEEDED",
    "message": "Too many requests. Please try again later.",
    "retryAfter": 60
  }
}
```

---

## 6. WebSocket API

### 6.1 Connection

**Endpoint:** `ws://localhost:8080/ws`

**Protocol:** STOMP over WebSocket

**Connection URL:**
```javascript
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);
```

### 6.2 Authentication

WebSocket connections require JWT authentication:

```javascript
stompClient.connect({
  'Authorization': 'Bearer <accessToken>'
}, () => {
  console.log('Connected');
});
```

### 6.3 Subscriptions

| Topic | Description | Payload |
|-------|-------------|---------|
| `/topic/notifications/{userId}` | User notifications | `Notification` |
| `/topic/dashboard` | Dashboard updates | `DashboardUpdate` |
| `/topic/activities` | Activity feed | `ActivityEvent` |

### 6.4 Messages

| Destination | Description | Payload |
|-------------|-------------|---------|
| `/app/notifications` | Send notification | `NotificationRequest` |
| `/app/dashboard/refresh` | Refresh dashboard | - |

### 6.5 Example Usage

```javascript
// Connect
const socket = new SockJS('http://localhost:8080/ws');
const stompClient = Stomp.over(socket);

stompClient.connect({
  'Authorization': 'Bearer ' + token
}, () => {
  // Subscribe to notifications
  stompClient.subscribe('/topic/notifications/' + userId, (message) => {
    const notification = JSON.parse(message.body);
    console.log('New notification:', notification);
  });

  // Subscribe to dashboard updates
  stompClient.subscribe('/topic/dashboard', (message) => {
    const update = JSON.parse(message.body);
    console.log('Dashboard update:', update);
  });
});
```

---

## 7. Mobile API

### 7.1 Mobile API Differences

The Mobile API provides optimized endpoints for mobile applications:

| Feature | Web API | Mobile API |
|---------|---------|------------|
| Response Size | Full objects | Compact objects |
| Pagination | Default 20 | Default 50 |
| Compression | Optional | Gzip required |
| Authentication | Bearer token | Bearer token |
| Cache Control | Optional | Aggressive caching |

### 7.2 Mobile-Specific Endpoints

| Method | Endpoint | Description |
|--------|----------|-------------|
| GET | `/api/mobile/dashboard` | Optimized dashboard data |
| GET | `/api/mobile/schedule` | Today's schedule |
| GET | `/api/mobile/modules` | Simplified module list |
| GET | `/api/mobile/notifications` | Unread notifications |

### 7.3 Mobile Response Format

**Compact Response:**
```json
{
  "id": 1,
  "name": "Database Systems",
  "code": "DBS",
  "vh": 48
}
```

### 7.4 Mobile Authentication

Same as web API, but with additional device registration:

```bash
# Register device
POST /api/mobile/register
{
  "deviceId": "device-uuid",
  "platform": "ios",
  "version": "1.0.0"
}
```

---

## Appendix A: API Versioning

### Version Strategy

- API versions are embedded in the URL: `/api/v1/...`
- Current version: `/api/...` (implicitly v1)
- Future versions: `/api/v2/...`
- Deprecation notice: 6 months before removal

### Version Headers

```http
API-Version: 1.0
Deprecation: true
Sunset: 2025-12-31
```

---

## Appendix B: OpenAPI Specification

The full OpenAPI specification is available at:

- **Swagger UI:** `http://localhost:8080/swagger-ui.html`
- **OpenAPI JSON:** `http://localhost:8080/v3/api-docs`
- **OpenAPI YAML:** `http://localhost:8080/v3/api-docs.yaml`

---

## Appendix C: SDK and Client Libraries

### JavaScript/TypeScript

```bash
npm install @smartcampus/api-client
```

```typescript
import { SmartCampusClient } from '@smartcampus/api-client';

const client = new SmartCampusClient({
  baseUrl: 'http://localhost:8080',
  token: 'your-jwt-token'
});

const departments = await client.departments.getAll();
```

### Python

```bash
pip install smartcampus-api
```

```python
from smartcampus import SmartCampusClient

client = SmartCampusClient(
    base_url='http://localhost:8080',
    token='your-jwt-token'
)

departments = client.departments.get_all()
```

---

*SmartCampus API Book v2.0 — Internal Use Only*
