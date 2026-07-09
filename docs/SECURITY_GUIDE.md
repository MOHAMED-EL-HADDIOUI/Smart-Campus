# SmartCampus Security Guide

Comprehensive security documentation for SmartCampus Enterprise v2.0.

**Version:** 2.0  
**Last Updated:** July 2026  
**Audience:** Security Engineers, DevOps, Developers

---

## Table of Contents

1. [Authentication Flows](#1-authentication-flows)
2. [Authorization Model](#2-authorization-model)
3. [API Security](#3-api-security)
4. [Data Encryption](#4-data-encryption)
5. [Compliance](#5-compliance)
6. [Security Auditing](#6-security-auditing)

---

## 1. Authentication Flows

### 1.1 JWT-Based Authentication

SmartCampus uses JWT (JSON Web Tokens) for stateless authentication.

#### Login Flow

```
┌─────────┐                                    ┌─────────┐
│ Client  │                                    │ Server  │
└────┬────┘                                    └────┬────┘
     │                                              │
     │  POST /api/auth/login                        │
     │  { username, password }                      │
     │─────────────────────────────────────────────▶│
     │                                              │
     │                                    ┌─────────┴─────────┐
     │                                    │ 1. Load user      │
     │                                    │ 2. Verify BCrypt  │
     │                                    │ 3. Generate JWT   │
     │                                    └─────────┬─────────┘
     │                                              │
     │  200 OK                                      │
     │  { accessToken, refreshToken, user }         │
     │◀─────────────────────────────────────────────│
```

#### Token Refresh Flow

```
┌─────────┐                                    ┌─────────┐
│ Client  │                                    │ Server  │
└────┬────┘                                    └────┬────┘
     │                                              │
     │  POST /api/auth/refresh                      │
     │  { refreshToken }                            │
     │─────────────────────────────────────────────▶│
     │                                              │
     │                                    ┌─────────┴─────────┐
     │                                    │ 1. Validate token │
     │                                    │ 2. Check expiry   │
     │                                    │ 3. Generate new   │
     │                                    └─────────┬─────────┘
     │                                              │
     │  200 OK                                      │
     │  { accessToken, refreshToken }               │
     │◀─────────────────────────────────────────────│
```

### 1.2 JWT Token Structure

#### Access Token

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

#### Token Lifetime

| Token | Lifetime | Configurable Via |
|-------|----------|------------------|
| Access Token | 24 hours | `app.jwt.expiration-ms` |
| Refresh Token | 7 days | `app.jwt.refresh-expiration-ms` |

### 1.3 Password Hashing

#### BCrypt Configuration

```java
@Bean
public PasswordEncoder passwordEncoder() {
    return new BCryptPasswordEncoder(10); // 10 rounds
}
```

| Parameter | Value | Description |
|-----------|-------|-------------|
| Algorithm | BCrypt | Adaptive hashing algorithm |
| Rounds | 10 | Cost factor (2^10 = 1024 iterations) |
| Salt | Auto-generated | Per-password random salt |

### 1.4 Password Reset Flow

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

### 1.5 Session Management

| Aspect | Implementation |
|--------|---------------|
| Session Type | Stateless (JWT) |
| Storage | Client-side (localStorage) |
| Server-side | No session storage |
| Concurrency | Multiple sessions allowed |
| Revocation | Token blacklisting (optional) |

---

## 2. Authorization Model

### 2.1 Role-Based Access Control (RBAC)

#### Role Hierarchy

```
ADMIN
  └─→ HEAD_OF_DEPARTMENT
        └─→ COORDINATOR
              └─→ TEACHER
                    └─→ READ_ONLY
```

#### Role Descriptions

| Role | Description | Permissions |
|------|-------------|-------------|
| `ADMIN` | System administrator | Full access to all resources |
| `HEAD_OF_DEPARTMENT` | Department head | Manage department resources |
| `COORDINATOR` | Module coordinator | Manage assigned modules |
| `TEACHER` | Faculty member | View assignments, activities |
| `READ_ONLY` | Observer | View-only access |

### 2.2 Permission Matrix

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

### 2.3 Implementation

#### Controller-Level Authorization

```java
@RestController
@RequestMapping("api/departments")
public class DepartementController {

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT', 'READ_ONLY')")
    public ResponseEntity<List<DepartementResponse>> getAll() {
        // ...
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<DepartementResponse> create(@Valid @RequestBody DepartementRequest request) {
        // ...
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'HEAD_OF_DEPARTMENT')")
    public ResponseEntity<DepartementResponse> update(@PathVariable Long id,
                                                      @Valid @RequestBody DepartementRequest request) {
        // ...
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        // ...
    }
}
```

#### Custom Authorization

```java
@Component
public class CustomAuthorizationService {

    public boolean canAccessDepartment(User user, Long departmentId) {
        if (user.getRole() == Role.ADMIN) return true;
        if (user.getRole() == Role.HEAD_OF_DEPARTMENT) {
            return user.getDepartmentId().equals(departmentId);
        }
        return false;
    }

    public boolean canAccessModule(User user, Long moduleId) {
        if (user.getRole() == Role.ADMIN) return true;
        if (user.getRole() == Role.COORDINATOR) {
            return user.getAssignedModules().contains(moduleId);
        }
        return user.getRole() == Role.READ_ONLY;
    }
}
```

### 2.4 CORS Configuration

```java
@Configuration
public class CorsConfig {

    @Bean
    public CorsConfigurationSource corsConfigurationSource() {
        CorsConfiguration configuration = new CorsConfiguration();
        
        // Production: restrict to specific domain
        configuration.setAllowedOrigins(List.of(
            "https://campus.yourdomain.com"
        ));
        
        // Development: allow localhost
        // configuration.setAllowedOrigins(List.of(
        //     "http://localhost:3000",
        //     "http://localhost:5173"
        // ));
        
        configuration.setAllowedMethods(List.of(
            "GET", "POST", "PUT", "DELETE", "OPTIONS"
        ));
        
        configuration.setAllowedHeaders(List.of(
            "Authorization", "Content-Type", "X-Requested-With"
        ));
        
        configuration.setAllowCredentials(true);
        
        UrlBasedCorsConfigurationSource source = new UrlBasedCorsConfigurationSource();
        source.registerCorsConfiguration("/**", configuration);
        return source;
    }
}
```

---

## 3. API Security

### 3.1 Security Measures

| Measure | Implementation | Description |
|---------|---------------|-------------|
| JWT Authentication | JJWT 0.12.6 | Stateless token-based auth |
| Password Hashing | BCrypt (10 rounds) | Secure password storage |
| CORS | Spring Security | Restricted allowed origins |
| CSRF | Disabled | Stateless API (no sessions) |
| Input Validation | Bean Validation | `@Valid`, `@NotBlank`, `@Size` |
| SQL Injection | JPA/Hibernate | Parameterized queries |
| Rate Limiting | Nginx | Request throttling |
| Audit Logging | Spring AOP | Change tracking |
| Optimistic Locking | `@Version` | Concurrent update prevention |
| Soft Delete | `deleted` flag | Data preservation |
| Security Headers | Nginx | XSS, clickjacking prevention |

### 3.2 Security Headers (Nginx)

```nginx
# Prevent clickjacking
add_header X-Frame-Options "SAMEORIGIN" always;

# Prevent MIME type sniffing
add_header X-Content-Type-Options "nosniff" always;

# XSS protection
add_header X-XSS-Protection "1; mode=block" always;

# Referrer policy
add_header Referrer-Policy "strict-origin-when-cross-origin" always;

# Content Security Policy
add_header Content-Security-Policy "default-src 'self'; script-src 'self' 'unsafe-inline'; style-src 'self' 'unsafe-inline';" always;

# Strict Transport Security
add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;

# Permissions Policy
add_header Permissions-Policy "camera=(), microphone=(), geolocation=()" always;
```

### 3.3 Input Validation

#### Request DTO Validation

```java
@Data
public class DepartementRequest {
    @NotBlank(message = "Name is required")
    @Size(min = 2, max = 100, message = "Name must be between 2 and 100 characters")
    private String name;

    @NotBlank(message = "Code is required")
    @Size(min = 2, max = 20, message = "Code must be between 2 and 20 characters")
    @Pattern(regexp = "^[A-Z0-9]+$", message = "Code must contain only uppercase letters and numbers")
    private String code;
}
```

#### Global Exception Handler

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ErrorResponse> handleValidationExceptions(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        ex.getBindingResult().getAllErrors().forEach(error -> {
            String fieldName = ((FieldError) error).getField();
            String errorMessage = error.getDefaultMessage();
            errors.put(fieldName, errorMessage);
        });
        
        return ResponseEntity.badRequest().body(
            ErrorResponse.builder()
                .code("VALIDATION_ERROR")
                .message("Validation failed")
                .details(errors)
                .build()
        );
    }

    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            ErrorResponse.builder()
                .code("RESOURCE_NOT_FOUND")
                .message(ex.getMessage())
                .build()
        );
    }

    @ExceptionHandler(BadRequestException.class)
    public ResponseEntity<ErrorResponse> handleBadRequest(BadRequestException ex) {
        return ResponseEntity.badRequest().body(
            ErrorResponse.builder()
                .code("BAD_REQUEST")
                .message(ex.getMessage())
                .build()
        );
    }
}
```

### 3.4 Rate Limiting

#### Nginx Configuration

```nginx
# General API rate limiting
limit_req_zone $binary_remote_addr zone=api:10m rate=10r/s;

# Auth endpoints (stricter)
limit_req_zone $binary_remote_addr zone=auth:10m rate=5r/m;

# Export endpoints
limit_req_zone $binary_remote_addr zone=export:10m rate=1r/s;

server {
    location /api/ {
        limit_req zone=api burst=20 nodelay;
        # ...
    }

    location /api/auth/ {
        limit_req zone=auth burst=5 nodelay;
        # ...
    }

    location /api/export/ {
        limit_req zone=export burst=5 nodelay;
        # ...
    }
}
```

### 3.5 File Upload Security

#### Configuration

```yaml
spring:
  servlet:
    multipart:
      enabled: true
      max-file-size: 10MB
      max-request-size: 10MB

app:
  file:
    upload-dir: ./uploads
    max-size: 10MB
    allowed-types: image/jpeg,image/png,image/gif,application/pdf
```

#### Security Measures

```java
@Service
public class FileUploadService {

    public String uploadFile(MultipartFile file) {
        // Validate file type
        String contentType = file.getContentType();
        if (!isAllowedContentType(contentType)) {
            throw new BadRequestException("File type not allowed");
        }

        // Validate file size
        if (file.getSize() > 10 * 1024 * 1024) {
            throw new BadRequestException("File size exceeds limit");
        }

        // Generate safe filename
        String filename = generateSafeFilename(file.getOriginalFilename());

        // Validate path (prevent traversal)
        Path filePath = Paths.get(uploadDir).resolve(filename).normalize();
        if (!filePath.startsWith(Paths.get(uploadDir))) {
            throw new BadRequestException("Invalid file path");
        }

        // Store file
        Files.copy(file.getInputStream(), filePath);
        return filename;
    }

    private boolean isAllowedContentType(String contentType) {
        return ALLOWED_TYPES.contains(contentType);
    }

    private String generateSafeFilename(String originalFilename) {
        String extension = FilenameUtils.getExtension(originalFilename);
        return UUID.randomUUID() + "." + extension;
    }
}
```

---

## 4. Data Encryption

### 4.1 Encryption at Rest

#### Database Encryption

| Data Type | Encryption | Key Management |
|-----------|-----------|----------------|
| Passwords | BCrypt | N/A (hashing) |
| JWT Secret | HMAC-SHA256 | Environment variable |
| Sensitive Fields | AES-256 | AWS KMS / Azure Key Vault |
| Database | TDE | Cloud provider managed |

#### Application-Level Encryption

```java
@Service
public class EncryptionService {

    @Value("${app.encryption.secret}")
    private String secret;

    public String encrypt(String data) {
        // Use AES-256-GCM
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(), "AES");
        GCMParameterSpec gcmSpec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.ENCRYPT_MODE, keySpec, gcmSpec);
        return Base64.getEncoder().encodeToString(cipher.doFinal(data.getBytes()));
    }

    public String decrypt(String encryptedData) {
        // Decrypt AES-256-GCM
        Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
        SecretKeySpec keySpec = new SecretKeySpec(secret.getBytes(), "AES");
        GCMParameterSpec gcmSpec = new GCMParameterSpec(128, iv);
        cipher.init(Cipher.DECRYPT_MODE, keySpec, gcmSpec);
        return new String(cipher.doFinal(Base64.getDecoder().decode(encryptedData)));
    }
}
```

### 4.2 Encryption in Transit

#### TLS Configuration

```nginx
# Nginx TLS
ssl_protocols TLSv1.2 TLSv1.3;
ssl_ciphers HIGH:!aNULL:!MD5;
ssl_prefer_server_ciphers on;
ssl_session_cache shared:SSL:10m;
ssl_session_timeout 10m;

# HSTS
add_header Strict-Transport-Security "max-age=31536000; includeSubDomains" always;
```

#### Database SSL

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/smartcampus?ssl=true&sslmode=require
```

### 4.3 Key Management

| Key Type | Storage | Rotation |
|----------|---------|----------|
| JWT Secret | Environment Variable | Every 90 days |
| Database Password | AWS Secrets Manager | Every 90 days |
| API Keys | AWS Parameter Store | Every 90 days |
| TLS Certificates | AWS ACM / Let's Encrypt | Auto-renewal |

---

## 5. Compliance

### 5.1 GDPR Compliance

#### Data Processing

| Data Type | Purpose | Legal Basis | Retention |
|-----------|---------|-------------|-----------|
| User Account | Authentication | Contract | Account lifetime |
| Academic Data | University operations | Legitimate interest | 10 years |
| Audit Logs | Security | Legitimate interest | 1 year |
| Usage Analytics | Service improvement | Consent | 2 years |

#### Data Subject Rights

| Right | Implementation |
|-------|---------------|
| Right to Access | `GET /api/users/me` endpoint |
| Right to Rectification | `PUT /api/users/me` endpoint |
| Right to Erasure | Soft delete + data purge |
| Right to Portability | Export endpoints (JSON, CSV) |
| Right to Object | Opt-out mechanism |

#### Privacy by Design

1. **Data Minimization** - Collect only necessary data
2. **Purpose Limitation** - Use data only for stated purposes
3. **Storage Limitation** - Automated data retention
4. **Integrity & Confidentiality** - Encryption and access controls
5. **Accountability** - Audit logging and documentation

### 5.2 FERPA Compliance

#### Educational Records Protection

| Requirement | Implementation |
|-------------|---------------|
| Directory Information | Opt-out mechanism |
| Access Control | Role-based access |
| Audit Trail | All access logged |
| Consent | Explicit consent for sharing |

### 5.3 SOC 2 Compliance

#### Security Controls

| Control | Implementation | Evidence |
|---------|---------------|----------|
| Access Control | RBAC + JWT | Audit logs |
| Change Management | Git + PR reviews | Git history |
| Monitoring | Prometheus + Grafana | Dashboards |
| Incident Response | Runbook + on-call | Incident logs |
| Data Protection | Encryption + backup | Backup logs |

### 5.4 Security Checklist

- [ ] All passwords hashed with BCrypt
- [ ] JWT secrets rotated regularly
- [ ] TLS enabled for all connections
- [ ] CORS restricted to allowed origins
- [ ] Rate limiting configured
- [ ] Input validation on all endpoints
- [ ] SQL injection prevented (JPA)
- [ ] XSS prevention (security headers)
- [ ] CSRF protection disabled (stateless API)
- [ ] Audit logging enabled
- [ ] Backup encryption enabled
- [ ] Access logs retained
- [ ] Vulnerability scanning configured
- [ ] Dependency updates automated
- [ ] Security training completed

---

## 6. Security Auditing

### 6.1 Audit Logging

#### Audit Aspect

```java
@Aspect
@Component
@RequiredArgsConstructor
public class AuditAspect {

    private final AuditLogService auditLogService;

    @Around("execution(* fr.smartcampus.application.service.*.create*(..))")
    public Object auditCreate(ProceedingJoinPoint joinPoint) throws Throwable {
        Object result = joinPoint.proceed();
        
        auditLogService.log(AuditLog.builder()
            .action("CREATE")
            .entityName(extractEntityName(joinPoint))
            .entityId(extractEntityId(result))
            .newValues(toJson(result))
            .performedBy(getCurrentUser())
            .ipAddress(getClientIp())
            .timestamp(LocalDateTime.now())
            .build());
        
        return result;
    }

    @Around("execution(* fr.smartcampus.application.service.*.update*(..))")
    public Object auditUpdate(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        Object oldState = getOldState(args[0]);
        
        Object result = joinPoint.proceed();
        
        auditLogService.log(AuditLog.builder()
            .action("UPDATE")
            .entityName(extractEntityName(joinPoint))
            .entityId(extractEntityId(args[0]))
            .oldValues(toJson(oldState))
            .newValues(toJson(result))
            .performedBy(getCurrentUser())
            .ipAddress(getClientIp())
            .timestamp(LocalDateTime.now())
            .build());
        
        return result;
    }

    @Around("execution(* fr.smartcampus.application.service.*.delete*(..))")
    public Object auditDelete(ProceedingJoinPoint joinPoint) throws Throwable {
        Object[] args = joinPoint.getArgs();
        Object oldState = getOldState(args[0]);
        
        Object result = joinPoint.proceed();
        
        auditLogService.log(AuditLog.builder()
            .action("DELETE")
            .entityName(extractEntityName(joinPoint))
            .entityId(extractEntityId(args[0]))
            .oldValues(toJson(oldState))
            .performedBy(getCurrentUser())
            .ipAddress(getClientIp())
            .timestamp(LocalDateTime.now())
            .build());
        
        return result;
    }
}
```

### 6.2 Audit Log Fields

| Field | Type | Description |
|-------|------|-------------|
| `id` | Long | Primary key |
| `action` | String | CREATE, UPDATE, DELETE |
| `entity_name` | String | Entity class name |
| `entity_id` | Long | Entity primary key |
| `old_values` | JSON | Previous state |
| `new_values` | JSON | New state |
| `performed_by` | String | Username from JWT |
| `ip_address` | String | Client IP (X-Forwarded-For) |
| `user_agent` | String | Client user agent |
| `timestamp` | DateTime | Event timestamp |

### 6.3 Security Events

| Event | Description | Severity |
|-------|-------------|----------|
| `LOGIN_SUCCESS` | Successful login | INFO |
| `LOGIN_FAILED` | Failed login attempt | WARN |
| `LOGOUT` | User logout | INFO |
| `PASSWORD_RESET` | Password reset requested | INFO |
| `PASSWORD_CHANGED` | Password changed | INFO |
| `UNAUTHORIZED_ACCESS` | Unauthorized access attempt | WARN |
| `FORBIDDEN_ACCESS` | Forbidden access attempt | WARN |
| `DATA_EXPORT` | Data exported | INFO |
| `USER_CREATED` | New user created | INFO |
| `USER_DISABLED` | User disabled | WARN |

### 6.4 Security Monitoring

#### Failed Login Monitoring

```sql
-- Failed login attempts in last 24 hours
SELECT 
    performed_by,
    ip_address,
    COUNT(*) as attempts,
    MIN(timestamp) as first_attempt,
    MAX(timestamp) as last_attempt
FROM audit_log
WHERE action = 'LOGIN_FAILED'
AND timestamp > NOW() - INTERVAL '24 hours'
GROUP BY performed_by, ip_address
HAVING COUNT(*) > 3
ORDER BY attempts DESC;
```

#### Privilege Escalation Detection

```sql
-- Users with ADMIN role changes
SELECT 
    entity_id,
    old_values,
    new_values,
    performed_by,
    timestamp
FROM audit_log
WHERE entity_name = 'User'
AND new_values LIKE '%ADMIN%'
AND timestamp > NOW() - INTERVAL '30 days'
ORDER BY timestamp DESC;
```

### 6.5 Incident Response

#### Incident Severity Levels

| Level | Description | Response Time |
|-------|-------------|---------------|
| **P1 - Critical** | Data breach, system compromise | Immediate |
| **P2 - High** | Service outage, security vulnerability | 1 hour |
| **P3 - Medium** | Performance degradation, minor issue | 4 hours |
| **P4 - Low** | Cosmetic issue, enhancement request | Next sprint |

#### Incident Response Playbook

1. **Detection**
   - Monitor alerts and logs
   - Identify security events
   - Assess impact

2. **Containment**
   - Isolate affected systems
   - Preserve evidence
   - Notify stakeholders

3. **Eradication**
   - Remove threat
   - Patch vulnerabilities
   - Reset credentials

4. **Recovery**
   - Restore services
   - Verify integrity
   - Monitor for recurrence

5. **Lessons Learned**
   - Document incident
   - Update runbooks
   - Implement improvements

### 6.6 Vulnerability Management

| Activity | Frequency | Tool |
|----------|-----------|------|
| Dependency scanning | On commit | Dependabot |
| Container scanning | On build | Trivy |
| SAST | On commit | SonarQube |
| DAST | Weekly | OWASP ZAP |
| Penetration testing | Annually | Third-party |
| Security audit | Quarterly | Internal |

---

## Appendix A: Security Configuration

### application.yml

```yaml
app:
  jwt:
    secret: ${JWT_SECRET}
    expiration-ms: 86400000  # 24 hours
    refresh-expiration-ms: 604800000  # 7 days

spring:
  security:
    oauth2:
      resourceserver:
        jwt:
          issuer-uri: ${JWT_ISSUER:}

management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics
  endpoint:
    health:
      show-details: when_authorized
```

### Security Headers Summary

| Header | Value | Purpose |
|--------|-------|---------|
| `X-Frame-Options` | `SAMEORIGIN` | Prevent clickjacking |
| `X-Content-Type-Options` | `nosniff` | Prevent MIME sniffing |
| `X-XSS-Protection` | `1; mode=block` | XSS protection |
| `Referrer-Policy` | `strict-origin-when-cross-origin` | Referrer control |
| `Content-Security-Policy` | `default-src 'self'` | CSP |
| `Strict-Transport-Security` | `max-age=31536000` | HSTS |
| `Permissions-Policy` | `camera=(), microphone=()` | Feature control |

---

*SmartCampus Security Guide v2.0 — Confidential*
