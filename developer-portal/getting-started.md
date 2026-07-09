# Getting Started with SmartCampus API

This guide walks you through your first API integration in under 5 minutes.

## Prerequisites

- An active SmartCampus developer account
- API credentials (Client ID and Client Secret)
- An HTTP client (curl, Postman, or any SDK)

## Step 1: Obtain API Credentials

1. Log in to the SmartCampus Admin Dashboard
2. Navigate to **Settings > API Keys**
3. Click **Generate New API Key**
4. Save your `clientId` and `clientSecret`

## Step 2: Authenticate

All API requests require a valid JWT token. Exchange your credentials for one:

```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "your-username",
    "password": "your-password"
  }'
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

## Step 3: Make Your First Request

List all departments:

```bash
curl -X GET http://localhost:8080/api/departments \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

**Response:**
```json
{
  "content": [
    {
      "id": 1,
      "name": "Computer Science",
      "code": "CS",
      "description": "Department of Computer Science"
    }
  ],
  "totalElements": 12,
  "totalPages": 2,
  "size": 10,
  "number": 0
}
```

## Step 4: Create a Resource

```bash
curl -X POST http://localhost:8080/api/departments \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN" \
  -H "Content-Type: application/json" \
  -d '{
    "name": "Data Science",
    "code": "DS",
    "description": "Department of Data Science"
  }'
```

## Step 5: Set Up Pagination

All list endpoints support pagination:

```bash
curl -X GET "http://localhost:8080/api/departments?page=0&size=20&sort=name,asc" \
  -H "Authorization: Bearer YOUR_ACCESS_TOKEN"
```

## Next Steps

- [Authentication Guide](authentication.md) - Learn about token refresh and API keys
- [API Reference](api-reference.md) - Complete endpoint documentation
- [SDKs](sdks.md) - Use official SDKs for your language
- [Interactive Playground](playground/) - Try APIs in the browser
- [Tutorials](tutorials/) - Step-by-step integration guides

## Quick Reference

| Action | Method | Endpoint |
|--------|--------|----------|
| Login | POST | `/api/auth/login` |
| List departments | GET | `/api/departments` |
| Create department | POST | `/api/departments` |
| Get department | GET | `/api/departments/{id}` |
| Update department | PUT | `/api/departments/{id}` |
| Delete department | DELETE | `/api/departments/{id}` |
| List programs | GET | `/api/programs` |
| List modules | GET | `/api/modules` |
| List teachers | GET | `/api/teachers` |
| Search | GET | `/api/search?q={query}` |
| Dashboard stats | GET | `/api/dashboard/stats` |
