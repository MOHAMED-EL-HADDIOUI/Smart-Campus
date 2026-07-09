# SmartCampus Security Documentation

Security architecture, authentication flow, and hardening guidelines.

---

## Table of Contents

- [Authentication Flow](#authentication-flow)
- [Authorization Model (RBAC)](#authorization-model-rbac)
- [JWT Token Structure](#jwt-token-structure)
- [Password Policies](#password-policies)
- [File Upload Security](#file-upload-security)
- [API Security Measures](#api-security-measures)
- [Known Limitations](#known-limitations)
- [Security Hardening Checklist](#security-hardening-checklist)

---

## Authentication Flow

### Login Flow

```
1. Client sends POST /api/auth/login
   { username: "...", password: "..." }

2. AuthService.login()
   a. Load user by username from UserRepository
   b. Verify password with BCryptPasswordEncoder
   c. Generate access token (JWT, 24h expiry)
   d. Generate refresh token (JWT, 7d expiry)
   e. Return { accessToken, refreshToken, tokenType, expiresIn }

3. Client stores tokens in localStorage

4. Client sends authenticated requests
   Authorization: Bearer <accessToken>
```

### Token Refresh Flow

```
1. Access token expires (401 response)

2. Client interceptor detects 401
   a. Queue failed requests
   b. Send POST /api/auth/refresh { refreshToken }

3. Backend validates refresh token
   a. Verify JWT signature
   b. Check expiration
   c. Load user from database
   d. Generate new access token + refresh token

4. Client receives new tokens
   a. Update localStorage
   b. Retry queued requests with new token

5. If refresh token is also expired
   a. Clear all tokens from localStorage
   b. Redirect to /login
```

### JWT Validation

Every request passes through `JwtAuthenticationFilter`:

```
Request → Extract "Authorization: Bearer <token>"
  → JwtTokenProvider.validateToken()
    → Parse JWT with secret key
    → Verify signature (HMAC-SHA256)
    → Check expiration
  → JwtTokenProvider.getUsernameFromToken()
  → CustomUserDetailsService.loadUserByUsername()
  → Set SecurityContext authentication
  → Continue to controller
```

---

## Authorization Model (RBAC)

### Roles

| Role | Description | Level |
|------|-------------|-------|
| `ADMIN` | System administrator | Highest |
| `HEAD_OF_DEPARTMENT` | Department head | High |
| `COORDINATOR` | Module coordinator | Medium |
| `TEACHER` | Faculty member | Low |
| `READ_ONLY` | Observer | Lowest |

### Permission Matrix

| Resource | ADMIN | HEAD_OF_DEPT | COORDINATOR | TEACHER | READ_ONLY |
|----------|-------|--------------|-------------|---------|-----------|
| **Users** | CRUD | - | - | - | R |
| **Departments** | CRUD | RU | - | - | R |
| **Programs (Filiere)** | CRUD | CRU | - | - | R |
| **Accreditations** | CRUD | CRU | - | - | R |
| **Etapes** | CRUD | CRU | R | R | R |
| **Modules** | CRUD | CRU | RU | R | R |
| **Elements** | CRUD | CRU | RU | R | R |
| **Activities** | CRUD | CRU | CRU | R | R |
| **Teachers** | CRUD | CRU | R | - | R |
| **Diplomes** | CRUD | R | R | - | R |
| **Academic Years** | CRUD | R | R | R | R |
| **Periods** | CRUD | R | R | R | R |
| **Meetings** | CRUD | CRU | R | R | R |
| **Coordinations** | CRUD | CRU | RU | R | R |
| **Assignments** | CRUD | CRU | RU | R | R |
| **Export** | All | Departments | - | - | - |
| **Bulk Operations** | All | - | - | - | - |
| **Audit Logs** | R | - | - | - | - |
| **Dashboard** | R | R | R | R | R |

**Legend:** C=Create, R=Read, U=Update, D=Delete, -=No Access

### Implementation

Authorization is enforced via `@PreAuthorize` annotations on controller methods:

```java
@PreAuthorize("hasRole('ADMIN')")                              // Admin only
@PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")    // Multiple roles
@PreAuthorize("isAuthenticated()")                             // Any authenticated user
```

### CORS Configuration

```java
// Allowed origins (development)
configuration.setAllowedOrigins(List.of(
    "http://localhost:3000",
    "http://localhost:5173"
));

// Allowed methods
configuration.setAllowedMethods(List.of(
    "GET", "POST", "PUT", "DELETE", "OPTIONS"
));
```

---

## JWT Token Structure

### Access Token

```json
{
  "header": {
    "alg": "HS256",
    "typ": "JWT"
  },
  "payload": {
    "sub": "admin",
    "iat": 1700000000,
    "exp": 1700086400
  },
  "signature": "<HMAC-SHA256 signature>"
}
```

| Field | Description |
|-------|-------------|
| `sub` | Subject (username) |
| `iat` | Issued at (Unix timestamp) |
| `exp` | Expiration (Unix timestamp) |

### Token Lifetime

| Token | Lifetime | Configurable Via |
|-------|----------|------------------|
| Access Token | 24 hours | `app.jwt.expiration-ms` |
| Refresh Token | 7 days | `app.jwt.refresh-expiration-ms` |

### Secret Key

- Algorithm: HMAC-SHA256
- Key Format: Base64-encoded
- Minimum Length: 64 bytes (512 bits)
- Generation: `openssl rand -base64 64`

### Token Storage

- **Client-side:** `localStorage` (access token + refresh token)
- **Transmission:** `Authorization: Bearer <token>` header
- **Server-side:** Stateless (no session storage)

---

## Password Policies

### Current Implementation

| Policy | Requirement |
|--------|-------------|
| Minimum Length | 6 characters (validation) |
| Hashing Algorithm | BCrypt (10 rounds) |
| Storage | BCrypt hash in `users.password` |

### Password Reset Flow

```
1. User requests reset: POST /api/auth/forgot-password
   → Generate unique token (UUID)
   → Store in password_reset_tokens table
   → Set expiry (24 hours)
   → Send email with reset link

2. User clicks link: POST /api/auth/reset-password
   → Validate token exists and is not expired
   → Validate token is not used
   → Update password (BCrypt hash)
   → Mark token as used
```

### Recommendations for Production

- Enforce minimum 8 characters
- Require uppercase, lowercase, numbers, and special characters
- Implement password history (prevent reuse)
- Add account lockout after failed attempts
- Enable multi-factor authentication

---

## File Upload Security

### Configuration

```yaml
spring.servlet.multipart:
  enabled: true
  max-file-size: 10MB
  max-request-size: 10MB

app.file:
  upload-dir: ./uploads
  max-size: 10MB
  allowed-types: image/jpeg,image/png,image/gif,application/pdf
```

### Security Measures

1. **File Type Validation:** Only allowed MIME types are accepted
2. **File Size Limit:** Maximum 10MB per file
3. **Path Traversal Prevention:** Resolved path is validated against upload directory
4. **Filename Sanitization:** Original filenames are stored separately from stored names
5. **Storage Isolation:** Files are stored outside the application root

### Path Traversal Protection

```java
Path resolved = filePath.toRealPath();
if (!resolved.startsWith(Paths.get(uploadDir).toRealPath())) {
    throw new BadRequestException("Path traversal detected");
}
```

---

## API Security Measures

### Implemented

| Measure | Description |
|---------|-------------|
| JWT Authentication | Stateless token-based auth |
| CORS Configuration | Restricted allowed origins |
| CSRF Protection | Disabled (stateless API) |
| Session Management | Stateless (no server-side sessions) |
| Input Validation | Bean Validation (`@Valid`, `@NotBlank`) |
| SQL Injection Prevention | JPA/Hibernate parameterized queries |
| Rate Limiting | Configured at Nginx level |
| Audit Logging | AOP-based change tracking |
| Optimistic Locking | `@Version` field prevents concurrent updates |
| Soft Delete | Data is never physically deleted |

### Security Headers (Nginx)

```nginx
add_header X-Frame-Options "SAMEORIGIN" always;
add_header X-Content-Type-Options "nosniff" always;
add_header X-XSS-Protection "1; mode=block" always;
add_header Referrer-Policy "strict-origin-when-cross-origin" always;
```

### Actuator Security

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: when_authorized
```

- Only `health`, `info`, and `metrics` are exposed
- Health details require authentication
- Actuator endpoints are public (health check only)

---

## Known Limitations

### 1. No Rate Limiting on Backend

The backend does not implement rate limiting. Rate limiting is configured at the Nginx level in production. For direct backend access (development), no rate limiting is applied.

**Recommendation:** Add Spring Boot rate limiting (e.g., Bucket4j or custom filter) before production deployment.

### 2. No Account Lockout

There is no mechanism to lock accounts after failed login attempts.

**Recommendation:** Implement account lockout after 5 failed attempts with exponential backoff.

### 3. No Multi-Factor Authentication

The system does not support MFA.

**Recommendation:** Add TOTP-based MFA for admin accounts.

### 4. CORS Allows All Headers

```java
configuration.setAllowedHeaders(List.of("*"));
```

**Recommendation:** Restrict to specific headers in production.

### 5. Default JWT Secret

The application ships with a default JWT secret. If `JWT_SECRET` is not set, the default is used.

**Recommendation:** Always set `JWT_SECRET` in production. Consider failing startup if default is detected.

### 6. Swagger UI Public Access

Swagger UI is accessible without authentication.

**Recommendation:** Restrict to internal network or disable in production.

### 7. No HTTPS Enforcement

The backend does not enforce HTTPS. SSL termination is expected at the reverse proxy.

**Recommendation:** Configure `X-Forwarded-Proto` header check in production.

---

## Security Hardening Checklist

### Authentication
- [ ] Change default user passwords
- [ ] Set strong JWT secret (minimum 64 bytes)
- [ ] Configure appropriate token lifetimes
- [ ] Implement account lockout
- [ ] Add multi-factor authentication (optional)

### Authorization
- [ ] Review all `@PreAuthorize` annotations
- [ ] Test role-based access for all endpoints
- [ ] Verify no endpoints are accidentally public

### Network
- [ ] Enable HTTPS with valid certificates
- [ ] Configure CORS for production domain only
- [ ] Restrict Swagger UI to internal network
- [ ] Implement rate limiting at Nginx level
- [ ] Disable unnecessary HTTP methods

### Data
- [ ] Use strong database passwords
- [ ] Enable PostgreSQL SSL connections
- [ ] Configure database backup encryption
- [ ] Implement data retention policies

### Infrastructure
- [ ] Keep all dependencies updated
- [ ] Scan for vulnerabilities (OWASP Dependency Check)
- [ ] Enable container security scanning
- [ ] Configure Docker resource limits
- [ ] Implement logging and monitoring

### Code
- [ ] Run static analysis (SpotBugs, SonarQube)
- [ ] Conduct security code review
- [ ] Test for OWASP Top 10 vulnerabilities
- [ ] Validate all input at API boundaries
