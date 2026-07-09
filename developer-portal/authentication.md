# Authentication Guide

SmartCampus uses JWT (JSON Web Token) for API authentication. This guide covers all authentication flows.

## Overview

| Method | Use Case | Token Lifetime |
|--------|----------|----------------|
| Username/Password | Initial login | 24 hours |
| Refresh Token | Extend session | 7 days |
| API Key | Service-to-service | Persistent |

## Authentication Flow

```
┌──────────┐     ┌──────────┐     ┌──────────┐
│  Client   │────▶│  /auth   │────▶│  JWT     │
│           │     │  /login  │     │  Token   │
└──────────┘     └──────────┘     └──────────┘
                       │                │
                       ▼                ▼
                  ┌──────────┐    ┌──────────┐
                  │ Validate │    │ Use in   │
                  │ Creds    │    │ requests │
                  └──────────┘    └──────────┘
```

## Login

### POST /auth/login

Authenticate with username and password.

**Request:**
```json
{
  "username": "admin",
  "password": "admin123"
}
```

**Response (200 OK):**
```json
{
  "accessToken": "eyJhbGciOiJIUzI1NiJ9...",
  "refreshToken": "eyJhbGciOiJIUzI1NiJ9...",
  "tokenType": "Bearer",
  "expiresIn": 86400000
}
```

### Using the Token

Include the token in all subsequent requests:

```
Authorization: Bearer eyJhbGciOiJIUzI1NiJ9...
```

## Token Refresh

Access tokens expire after 24 hours. Use the refresh token to obtain a new pair:

### POST /auth/refresh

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
  "expiresIn": 86400000
}
```

## User Registration

### POST /auth/register

```json
{
  "username": "newuser",
  "password": "securePassword123",
  "email": "user@univ.ma",
  "firstName": "John",
  "lastName": "Doe",
  "role": "TEACHER"
}
```

**Response:** `201 Created`

## Roles & Permissions

| Role | Description | API Access |
|------|-------------|------------|
| `ADMIN` | Full platform access | All endpoints |
| `HEAD_OF_DEPARTMENT` | Department management | Department-scoped + read |
| `COORDINATOR` | Module coordination | Module-scoped + read |
| `TEACHER` | Teaching activities | Own activities + read |
| `READ_ONLY` | View-only access | All GET endpoints |

## Security Best Practices

1. **Store tokens securely** - Never store in localStorage; use httpOnly cookies or secure storage
2. **Rotate API keys** - Regenerate keys every 90 days
3. **Use HTTPS** - Always use TLS in production
4. **Validate tokens** - Check expiration before use
5. **Implement token refresh** - Don't let tokens expire silently

## Error Responses

### 401 Unauthorized - Missing Token
```json
{
  "status": 401,
  "error": "Unauthorized",
  "message": "Missing or invalid Authorization header"
}
```

### 401 Unauthorized - Expired Token
```json
{
  "status": 401,
  "error": "Token Expired",
  "message": "Access token has expired. Please refresh."
}
```

### 403 Forbidden - Insufficient Permissions
```json
{
  "status": 403,
  "error": "Forbidden",
  "message": "You do not have permission to perform this action"
}
```
