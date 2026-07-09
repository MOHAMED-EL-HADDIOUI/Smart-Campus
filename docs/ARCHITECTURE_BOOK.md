# SmartCampus Architecture Book

Complete architecture documentation for SmartCampus Enterprise v2.0.

**Version:** 2.0  
**Last Updated:** July 2026  
**Classification:** Internal

---

## Table of Contents

1. [System Overview](#1-system-overview)
2. [Clean Architecture Layers](#2-clean-architecture-layers)
3. [Domain-Driven Design Patterns](#3-domain-driven-design-patterns)
4. [Entity Relationships](#4-entity-relationships)
5. [Security Architecture](#5-security-architecture)
6. [Caching Strategy](#6-caching-strategy)
7. [Real-Time Architecture](#7-real-time-architecture)
8. [AI Architecture](#8-ai-architecture)
9. [Multi-Tenant Architecture](#9-multi-tenant-architecture)
10. [Deployment Architecture](#10-deployment-architecture)

---

## 1. System Overview

### 1.1 Purpose

SmartCampus is a comprehensive university academic management platform built for higher education institutions to manage departments, programs (filières), modules, teachers, pedagogical activities, and academic operations. The platform provides a modern, secure, and scalable solution for university administration.

### 1.2 High-Level Architecture

```
┌─────────────────────────────────────────────────────────────────────────┐
│                            CLIENTS                                       │
│  ┌──────────────┐  ┌──────────────┐  ┌──────────────┐  ┌────────────┐ │
│  │   Web App     │  │   Mobile App │  │   Admin      │  │   External │ │
│  │   (React)     │  │   (Future)   │  │   Portal     │  │   APIs     │ │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘  └──────┬─────┘ │
│         │                  │                  │                  │        │
│         └──────────────────┼──────────────────┼──────────────────┘        │
│                            │ HTTPS/TLS 1.3                               │
├────────────────────────────┼─────────────────────────────────────────────┤
│                     ┌──────┴───────┐                                     │
│                     │    Nginx     │                                     │
│                     │  (Reverse    │                                     │
│                     │   Proxy +    │                                     │
│                     │   WAF)       │                                     │
│                     └──────┬───────┘                                     │
├────────────────────────────┼─────────────────────────────────────────────┤
│                     API GATEWAY LAYER                                     │
│         ┌──────────────────┼──────────────────┐                          │
│         │ Rate Limiting    │ Load Balancing   │ SSL Termination          │
│         └──────────────────┼──────────────────┘                          │
├────────────────────────────┼─────────────────────────────────────────────┤
│                    APPLICATION LAYER                                       │
│         ┌──────────────────┼──────────────────┐                          │
│  ┌──────┴───────┐  ┌──────┴───────┐  ┌──────┴───────┐                 │
│  │  Spring Boot │  │  Spring Boot │  │  WebSocket   │                 │
│  │  REST API    │  │  REST API    │  │  Server      │                 │
│  │  (Primary)   │  │  (Replica)   │  │              │                 │
│  │  Port: 8080  │  │  Port: 8081  │  │  Port: 8080  │                 │
│  └──────┬───────┘  └──────┬───────┘  └──────┬───────┘                 │
│         │                  │                  │                          │
├─────────┼──────────────────┼──────────────────┼──────────────────────────┤
│         │          DATA LAYER                  │                          │
│  ┌──────┴───────┐  ┌──────┴───────┐  ┌──────┴───────┐                 │
│  │  PostgreSQL  │  │   Caffeine   │  │    Redis     │                 │
│  │  (Primary DB)│  │   (L1 Cache) │  │   (L2 Cache) │                 │
│  │  Port: 5432  │  │   (In-Memory)│  │   (Shared)   │                 │
│  └──────────────┘  └──────────────┘  └──────────────┘                 │
└─────────────────────────────────────────────────────────────────────────┘
```

### 1.3 Technology Stack

| Layer | Technology | Version | Purpose |
|-------|-----------|---------|---------|
| **Frontend** | React | 18.x | UI framework |
| | TypeScript | 5.4 | Type safety |
| | Vite | 5.4 | Build tool & dev server |
| | Material-UI (MUI) | 5.x | Component library |
| | React Router | 6.x | Client-side routing |
| | React Query | 5.x | Server state management |
| | Axios | 1.x | HTTP client |
| | React Hook Form | 7.x | Form management |
| | Zod | 3.x | Schema validation |
| | Recharts | 2.x | Charts & data visualization |
| **Backend** | Java | 21 | Programming language |
| | Spring Boot | 3.3.3 | Application framework |
| | Spring Security | 6.x | Authentication & authorization |
| | Spring Data JPA | 3.x | Database access |
| | Spring WebSocket | 6.x | Real-time communication |
| | Spring AOP | 6.x | Cross-cutting concerns |
| **Database** | PostgreSQL | 16 | Relational database |
| | Flyway | 10.x | Database migrations |
| | HikariCP | - | Connection pooling |
| **Cache** | Caffeine | 3.x | In-memory L1 cache |
| | Redis | 7.x | Distributed L2 cache (production) |
| **Auth** | JJWT | 0.12.6 | JWT token generation/validation |
| | BCrypt | - | Password hashing |
| **Export** | iText | 7.2.5 | PDF generation |
| | Apache POI | 5.2.5 | Excel generation |
| | OpenCSV | 5.9 | CSV generation |
| **API Docs** | SpringDoc | 2.6.0 | OpenAPI/Swagger |
| **Monitoring** | Spring Actuator | 3.x | Health checks & metrics |
| | Micrometer | 1.x | Metrics export |
| | Prometheus | 2.x | Metrics collection |
| **Build** | Maven | 3.9+ | Backend build tool |
| | npm | 10+ | Frontend package manager |
| **Container** | Docker | 24+ | Containerization |
| | Docker Compose | 2.x | Multi-container orchestration |
| **Web Server** | Nginx | 1.25+ | Reverse proxy & static serving |

### 1.4 Design Principles

1. **Clean Architecture**: Strict layer separation with inward dependency flow
2. **Domain-Driven Design**: Business logic modeled around university academic concepts
3. **SOLID Principles**: Single responsibility, open-closed, dependency inversion
4. **12-Factor App**: Configuration via environment, stateless processes, port binding
5. **Defense in Depth**: Multiple security layers from network to application
6. **Convention over Configuration**: Sensible defaults with override capability

---

## 2. Clean Architecture Layers

### 2.1 Layer Diagram

```
┌─────────────────────────────────────────────────────────────┐
│                    PRESENTATION LAYER                        │
│              Controllers, DTOs, Request/Response            │
│              (fr.smartcampus.presentation)                  │
├─────────────────────────────────────────────────────────────┤
│                   APPLICATION LAYER                          │
│              Services, Use Cases, Business Logic            │
│              (fr.smartcampus.application)                   │
├─────────────────────────────────────────────────────────────┤
│                     DOMAIN LAYER                             │
│              Entities, Value Objects, Aggregates            │
│              (fr.smartcampus.domain)                        │
├─────────────────────────────────────────────────────────────┤
│                  INFRASTRUCTURE LAYER                        │
│           Repositories, Security, External Services         │
│              (fr.smartcampus.infrastructure)                │
├─────────────────────────────────────────────────────────────┤
│                     SHARED LAYER                             │
│           DTOs, Enums, Exceptions, Mappers, Export          │
│              (fr.smartcampus.shared)                        │
└─────────────────────────────────────────────────────────────┘
```

### 2.2 Presentation Layer

**Package:** `fr.smartcampus.presentation`

**Responsibility:** Handle HTTP requests, input validation, and response formatting.

**Components:**
- `controller/` — 25 REST controllers mapping to API endpoints
- `dto/auth/` — Authentication-specific DTOs (LoginRequest, RegisterRequest)
- `BaseApiController` — Common pagination helper for consistent response formatting

**Design Rules:**
- Controllers are thin — all business logic delegates to services
- Each controller maps to a single entity or concern
- `@PreAuthorize` annotations enforce role-based access at the endpoint level
- Swagger/OpenAPI annotations (`@Operation`, `@Tag`) provide interactive documentation
- Controllers never access repositories directly

### 2.3 Application Layer

**Package:** `fr.smartcampus.application`

**Responsibility:** Business logic, use case orchestration, and transaction management.

**Components:**
- `service/` — 26 service classes implementing business operations

**Design Rules:**
- Services are stateless — all state lives in the database
- `@Transactional` manages database transactions
- `@Transactional(readOnly = true)` optimizes read operations
- Services throw domain exceptions (`ResourceNotFoundException`, `BadRequestException`)
- No framework annotations leak into the domain layer
- Services coordinate between multiple repositories when needed

### 2.4 Domain Layer

**Package:** `fr.smartcampus.domain`

**Responsibility:** Core business entities, value objects, and domain rules.

**Components:**
- `entity/` — 22 JPA entity classes representing domain objects
- `enums/` — Domain enumerations (UserRole, GradeEnum, TypeActivite, etc.)

**Design Rules:**
- `BaseEntity` provides common fields: `createdAt`, `updatedAt`, `deleted`, `version`
- Entities use Lombok for boilerplate reduction
- `@Builder` pattern for entity construction
- `@BatchSize` for lazy collection loading (N+1 prevention)
- Soft delete via `deleted` flag (entities are never physically removed)
- Optimistic locking via `version` field
- Domain layer has no dependencies on other layers

### 2.5 Infrastructure Layer

**Package:** `fr.smartcampus.infrastructure`

**Responsibility:** External integrations, data persistence, and cross-cutting concerns.

**Components:**
- `persistence/repository/` — 23 Spring Data JPA repositories
- `security/` — JWT authentication, security configuration
- `audit/` — AOP-based audit logging
- `cache/` — Caffeine cache configuration

**Design Rules:**
- Repositories extend `JpaRepository` for standard CRUD
- `SoftDeleteRepository` provides custom soft-delete queries
- Security is JWT-based with stateless sessions
- Audit logging uses AOP aspects — non-invasive code

### 2.6 Shared Layer

**Package:** `fr.smartcampus.shared`

**Responsibility:** Cross-cutting concerns shared across all layers.

**Components:**
- `dto/request/` — 20 request DTOs with validation annotations
- `dto/response/` — 23 response DTOs for API responses
- `dto/PaginatedResponse.java` — Generic paginated response wrapper
- `enums/` — Shared enumerations
- `exception/` — Custom exceptions and global exception handler
- `export/` — PDF, Excel, CSV export utilities
- `mapper/` — 15 MapStruct mappers for Entity ↔ DTO conversion

### 2.7 Dependency Rule

Dependencies always point **inward** toward the domain layer:

```
presentation → application → domain
infrastructure → domain
shared → domain
domain → (nothing)
```

This ensures the domain layer remains pure and testable, with no framework dependencies.

---

## 3. Domain-Driven Design Patterns

### 3.1 Entities

Entities are objects defined by their identity rather than their attributes. Each entity has a unique identifier and a lifecycle.

| Entity | Identity | Lifecycle |
|--------|----------|-----------|
| `Departement` | Auto-generated ID | Created → Active → Soft Deleted |
| `Filiere` | Auto-generated ID | Created → Accredited → Soft Deleted |
| `Module` | Auto-generated ID | Created → Active → Soft Deleted |
| `Enseignant` | Auto-generated ID | Created → Active → Soft Deleted |
| `User` | Auto-generated ID | Created → Active → Soft Deleted |

### 3.2 Value Objects

Value objects are immutable and defined by their attributes, not identity.

| Value Object | Attributes | Usage |
|-------------|------------|-------|
| `PaginatedResponse<T>` | content, page, size, totalElements, totalPages | API pagination |
| `JwtAuthenticationResponse` | accessToken, refreshToken, tokenType, expiresIn | Auth responses |

### 3.3 Aggregates

Aggregates are clusters of entities treated as a single unit for data changes.

```
┌─────────────────────────────────────────────┐
│              Aggregate: Departement          │
│  ┌──────────────┐  ┌──────────────────┐     │
│  │ Departement   │  │ Filiere (1..*)   │     │
│  └──────────────┘  └──────────────────┘     │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│              Aggregate: Accreditation        │
│  ┌──────────────┐  ┌──────────────────┐     │
│  │ Accreditation │  │ Etape (1..*)     │     │
│  └──────────────┘  │ Module (1..*)    │     │
│                     └──────────────────┘     │
└─────────────────────────────────────────────┘

┌─────────────────────────────────────────────┐
│              Aggregate: Module               │
│  ┌──────────────┐  ┌──────────────────┐     │
│  │ Module        │  │ ElementDeModule  │     │
│  └──────────────┘  │ (1..*)           │     │
│                     └──────────────────┘     │
└─────────────────────────────────────────────┘
```

### 3.4 Bounded Contexts

| Context | Domain | Entities |
|---------|--------|----------|
| **Academic Structure** | University organization | Departement, Filiere, Accreditation, Etape, Module, ElementDeModule |
| **Teaching** | Teacher management | Enseignant, EnseignantPermanent, EnseignantVacataire, Diplome |
| **Pedagogy** | Academic activities | ActivitePedagogique, Coordination, AffectationEnseignement |
| **Temporal** | Time-based concepts | AnneeUniversitaire, PeriodeEnseignement, ReunionAnnuelle |
| **Identity** | User management | User, AuditLog, Notification, PasswordResetToken |

### 3.5 Domain Events

Domain events represent significant occurrences within the system:

| Event | Trigger | Side Effects |
|-------|---------|-------------|
| `TeacherCreated` | New teacher registered | Audit log entry |
| `ModuleUpdated` | Module details changed | Cache invalidation |
| `AssignmentCreated` | Teaching assignment created | Notification to teacher |
| `PasswordResetRequested` | User requests password reset | Email with reset token |

---

## 4. Entity Relationships

### 4.1 Academic Hierarchy

```
Departement (1) ──→ (N) Filiere
Filiere (1) ──→ (N) Accreditation
Accreditation (1) ──→ (N) Etape
Accreditation (1) ──→ (N) Module
Module (1) ──→ (N) ElementDeModule
ElementDeModule (1) ──→ (N) ActivitePedagogique
```

### 4.2 Teacher Relationships

```
Enseignant (1) ──→ (N) Coordination
Enseignant (1) ──→ (N) AffectationEnseignement
Enseignant (N) ←──→ (N) ReunionAnnuelle  [M2M via reunion_annuelle_participants]
EnseignantPermanent (1) ──→ (N) AffectationDept
EnseignantVacataire (1) ──→ (N) Diplome
```

### 4.3 Temporal Relationships

```
AnneeUniversitaire (1) ──→ (N) PeriodeEnseignement
AnneeUniversitaire (1) ──→ (N) ReunionAnnuelle
AnneeUniversitaire (1) ──→ (N) Coordination
AnneeUniversitaire (1) ──→ (N) AffectationEnseignement
```

### 4.4 Inheritance Model

```
                    Enseignant (SINGLE_TABLE)
                   /                         \
    EnseignantPermanent              EnseignantVacataire
    (grade: FULL)                   (diplome: FK)
```

### 4.5 Complete Entity Reference

| Entity | Table | Key Fields | Relationships |
|--------|-------|------------|---------------|
| `Departement` | `departement` | id, name, code | 1:N Filiere |
| `Filiere` | `filiere` | id, name, code, departement_id | N:1 Departement, 1:N Accreditation |
| `Accreditation` | `accreditation` | id, filiere_id, dateDebut, dateFin | N:1 Filiere, 1:N Etape, 1:N Module |
| `Etape` | `etape` | id, name, niveau, accreditation_id | N:1 Accreditation |
| `Module` | `module` | id, name, code, volumeHoraire, accreditation_id | N:1 Accreditation, 1:N ElementDeModule |
| `ElementDeModule` | `element_de_module` | id, name, type, volumeHoraire, moduleId | N:1 Module, 1:N ActivitePedagogique |
| `ActivitePedagogique` | `activite_pedagogique` | id, type, jour, heureDebut, heureFin, elementId | N:1 ElementDeModule |
| `Enseignant` | `enseignant` | id, nom, prenom, email, type | SINGLE_TABLE inheritance |
| `EnseignantPermanent` | `enseignant` | id, grade, matricule | Extends Enseignant |
| `EnseignantVacataire` | `enseignant` | id, structure_rattachee, diplome_id | Extends Enseignant |
| `Diplome` | `diplome` | id, intitule, specialite | Referenced by EnseignantVacataire |
| `AnneeUniversitaire` | `annee_universitaire` | id, libelle, dateDebut, dateFin, active | 1:N PeriodeEnseignement |
| `PeriodeEnseignement` | `periode_enseignement` | id, dateDebut, dateFin, anneeUniversitaireId | N:1 AnneeUniversitaire |
| `ReunionAnnuelle` | `reunion_annuelle` | id, date, lieu, anneeUniversitaireId | N:1 AnneeUniversitaire, M:N Enseignant |
| `Coordination` | `coordination` | id, moduleId, enseignantId, anneeUniversitaireId | N:1 Module, N:1 Enseignant |
| `AffectationEnseignement` | `affectation_enseignement` | id, moduleId, enseignantId, anneeUniversitaireId | N:1 Module, N:1 Enseignant |
| `AffectationDept` | `affectation_dept` | id, departementId, enseignantPermanentId | N:1 Departement, N:1 EnseignantPermanent |
| `User` | `users` | id, username, email, password, role | Referenced by AuditLog |
| `AuditLog` | `audit_log` | id, action, entityName, entityId, oldValues, newValues, performedBy, ipAddress | N:1 User |
| `Notification` | `notification` | id, userId, message, type, read | N:1 User |
| `PasswordResetToken` | `password_reset_tokens` | id, token, userId, expiryDate, used | N:1 User |

---

## 5. Security Architecture

### 5.1 Authentication Flow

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
     │                                    │ 1. Load user by   │
     │                                    │    username        │
     │                                    │ 2. Verify BCrypt  │
     │                                    │ 3. Generate JWT   │
     │                                    └─────────┬─────────┘
     │                                              │
     │  200 OK                                      │
     │  { accessToken, refreshToken, user }         │
     │◀─────────────────────────────────────────────│
     │                                              │
     │  GET /api/resource                           │
     │  Authorization: Bearer <accessToken>         │
     │─────────────────────────────────────────────▶│
     │                                              │
     │                                    ┌─────────┴─────────┐
     │                                    │ 1. Extract token  │
     │                                    │ 2. Validate JWT   │
     │                                    │ 3. Load UserDetails│
     │                                    │ 4. Check @PreAuth │
     │                                    └─────────┬─────────┘
     │                                              │
     │  200 OK / 401 / 403                          │
     │◀─────────────────────────────────────────────│
```

### 5.2 JWT Token Structure

**Access Token:**
```json
{
  "header": { "alg": "HS256", "typ": "JWT" },
  "payload": {
    "sub": "admin",
    "iat": 1700000000,
    "exp": 1700086400
  },
  "signature": "<HMAC-SHA256 signature>"
}
```

| Token | Lifetime | Purpose |
|-------|----------|---------|
| Access Token | 24 hours | API authentication |
| Refresh Token | 7 days | Obtain new access tokens |

### 5.3 Role Hierarchy

```
ADMIN
  └─→ HEAD_OF_DEPARTMENT
        └─→ COORDINATOR
              └─→ TEACHER
                    └─→ READ_ONLY
```

### 5.4 Permission Matrix

| Resource | ADMIN | HEAD_OF_DEPT | COORDINATOR | TEACHER | READ_ONLY |
|----------|-------|--------------|-------------|---------|-----------|
| Users | CRUD | - | - | - | R |
| Departments | CRUD | RU | - | - | R |
| Programs (Filiere) | CRUD | CRU | - | - | R |
| Modules | CRUD | CRU | RU | R | R |
| Activities | CRUD | CRU | CRU | R | R |
| Teachers | CRUD | CRU | R | - | R |
| Assignments | CRUD | CRU | RU | R | R |
| Export | All | Departments | - | - | - |
| Audit Logs | R | - | - | - | - |

### 5.5 Security Measures

| Measure | Implementation |
|---------|---------------|
| JWT Authentication | Stateless token-based auth via JJWT |
| Password Hashing | BCrypt with 10 rounds |
| CORS Configuration | Restricted allowed origins |
| CSRF Protection | Disabled (stateless API) |
| Input Validation | Bean Validation (`@Valid`, `@NotBlank`) |
| SQL Injection Prevention | JPA/Hibernate parameterized queries |
| Rate Limiting | Nginx-level rate limiting |
| Audit Logging | AOP-based change tracking |
| Optimistic Locking | `@Version` field prevents concurrent updates |
| Soft Delete | Data is never physically removed |
| Security Headers | X-Frame-Options, X-Content-Type-Options, X-XSS-Protection |

### 5.6 Endpoint Protection

| Endpoint Pattern | Authentication | Authorization |
|-----------------|----------------|---------------|
| `/auth/**` | Not required | Public |
| `/swagger-ui/**` | Not required | Public |
| `/v3/api-docs/**` | Not required | Public |
| `/actuator/**` | Not required | Public |
| `/files/**` | Not required | Public |
| All other `/api/**` | Required | Role-based |

---

## 6. Caching Strategy

### 6.1 Two-Level Cache Architecture

```
┌─────────────────────────────────────────────────┐
│                  Application                     │
│  ┌───────────────────────────────────────────┐  │
│  │            Cache Manager                   │  │
│  │  ┌─────────────┐  ┌────────────────────┐ │  │
│  │  │  L1 Cache    │  │  L2 Cache          │ │  │
│  │  │  (Caffeine)  │  │  (Redis)           │ │  │
│  │  │  JVM-local   │  │  Shared across     │ │  │
│  │  │  ~1ms access │  │  instances ~5ms    │ │  │
│  │  └─────────────┘  └────────────────────┘ │  │
│  └───────────────────────────────────────────┘  │
└─────────────────────────────────────────────────┘
```

### 6.2 L1 Cache (Caffeine)

**Configuration:**
- **TTL:** 30 minutes (write-based expiration)
- **Max Size:** 100 entries per cache
- **Initial Capacity:** 10 entries

**Cached Entities:**

| Cache Name | Entity | Eviction Strategy |
|------------|--------|-------------------|
| `departments` | Departement | Time-based (30min) + `@CacheEvict` on update |
| `filieres` | Filiere | Time-based (30min) + `@CacheEvict` on update |
| `modules` | Module | Time-based (30min) + `@CacheEvict` on update |
| `enseignants` | Enseignant | Time-based (30min) + `@CacheEvict` on update |
| `anneesUniversitaires` | AnneeUniversitaire | Time-based (30min) + `@CacheEvict` on update |
| `diplomes` | Diplome | Time-based (30min) + `@CacheEvict` on update |
| `etapes` | Etape | Time-based (30min) + `@CacheEvict` on update |
| `accreditations` | Accreditation | Time-based (30min) + `@CacheEvict` on update |

**Cache Invalidation:**
```java
@CacheEvict(value = "departments", key = "#id")
public void update(Long id, Departement updated) { ... }
```

### 6.3 L2 Cache (Redis) — Production

For multi-instance deployments, Redis provides shared caching:
- Each instance reads/writes to the same Redis cache
- Consistency is maintained across all instances
- TTL configured in Redis (30 minutes)
- Connection pooling via Lettuce

### 6.4 Cache Monitoring

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,info,metrics,caches
  metrics:
    tags:
      application: smartcampus
```

Cache hit/miss ratios are exposed via Micrometer metrics for Grafana dashboards.

---

## 7. Real-Time Architecture

### 7.1 WebSocket Configuration

SmartCampus uses Spring WebSocket for real-time features:

```java
@Configuration
@EnableWebSocketMessageBroker
public class WebSocketConfig implements WebSocketMessageBrokerConfigurer {

    @Override
    public void configureMessageBroker(MessageBrokerRegistry config) {
        config.enableSimpleBroker("/topic", "/queue");
        config.setApplicationDestinationPrefixes("/app");
    }

    @Override
    public void registerStompEndpoints(StompEndpointRegistry registry) {
        registry.addEndpoint("/ws")
                .setAllowedOrigins("http://localhost:3000", "http://localhost:5173")
                .withSockJS();
    }
}
```

### 7.2 Real-Time Features

| Feature | Channel | Description |
|---------|---------|-------------|
| Notifications | `/topic/notifications/{userId}` | Push notifications to users |
| Dashboard Updates | `/topic/dashboard` | Real-time dashboard data |
| Activity Feed | `/topic/activities` | Live activity stream |
| Presence | `/topic/presence` | Online user status |

### 7.3 Message Flow

```
┌──────────┐     STOMP      ┌──────────────┐     JMS      ┌──────────┐
│  Client   │ ─────────────▶ │  WebSocket   │ ────────────▶ │  Broker  │
│ (Browser) │ ◀───────────── │  Server      │ ◀──────────── │ (Redis)  │
└──────────┘                 └──────────────┘               └──────────┘
```

### 7.4 Connection Management

- **Heartbeat:** Client sends heartbeat every 30 seconds
- **Reconnection:** Automatic reconnection with exponential backoff
- **Session:** WebSocket sessions tied to JWT authentication
- **Scaling:** Redis-backed message broker for multi-instance support

---

## 8. AI Architecture

### 8.1 AI Integration Points

SmartCampus v2.0 integrates AI capabilities at key decision points:

| Feature | AI Model | Purpose |
|---------|----------|---------|
| Smart Search | NLP-based | Natural language queries for academic data |
| Schedule Optimization | Constraint solver | Optimal class scheduling |
| Anomaly Detection | Statistical ML | Detect unusual patterns in academic data |
| Recommendation | Collaborative filtering | Course recommendations for students |

### 8.2 AI Service Architecture

```
┌─────────────────────────────────────────────────┐
│                  AI Gateway                      │
│  ┌─────────────┐  ┌──────────────────────────┐ │
│  │  Request     │  │  Model Registry          │ │
│  │  Router      │  │  - Search Model          │ │
│  │              │  │  - Optimization Model    │ │
│  │              │  │  - Detection Model       │ │
│  └──────┬──────┘  └──────────────────────────┘ │
│         │                                        │
│  ┌──────┴──────────────────────────────────────┐│
│  │           Inference Engine                   ││
│  │  - ONNX Runtime                             ││
│  │  - TensorFlow Lite                          ││
│  │  - Custom Java ML Pipeline                  ││
│  └─────────────────────────────────────────────┘│
└─────────────────────────────────────────────────┘
```

### 8.3 Search Intelligence

The SearchService provides intelligent search across all entities:
- **Fuzzy matching** for approximate entity names
- **Full-text search** via PostgreSQL `tsvector` columns
- **Weighted ranking** based on relevance and recency
- **Autocomplete** for form inputs

### 8.4 Data Pipeline

```
┌──────────┐    ┌──────────┐    ┌──────────┐    ┌──────────┐
│  Collect  │───▶│  Process │───▶│  Analyze │───▶│  Report  │
│  (Audit   │    │  (ETL)   │    │  (ML)    │    │  (Dash)  │
│   Logs)   │    │          │    │          │    │          │
└──────────┘    └──────────┘    └──────────┘    └──────────┘
```

---

## 9. Multi-Tenant Architecture

### 9.1 Tenant Isolation Models

SmartCampus supports three isolation levels:

| Model | Isolation | Cost | Use Case |
|-------|-----------|------|----------|
| **Shared Database, Shared Schema** | Logical | Low | Single university |
| **Shared Database, Separate Schema** | Schema-level | Medium | Multi-campus |
| **Separate Database** | Physical | High | Multi-tenant SaaS |

### 9.2 Current Implementation

The current deployment uses a **shared database, shared schema** model with row-level tenant isolation:

```java
@Entity
@Table(name = "departement")
public class Departement extends BaseEntity {
    @Column(name = "tenant_id")
    private String tenantId;
    
    // ... other fields
}
```

### 9.3 Tenant Resolution

```java
@Component
public class TenantFilter implements Filter {
    @Override
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) {
        String tenantId = extractTenantFromJwt(request);
        TenantContext.setCurrentTenant(tenantId);
        chain.doFilter(request, response);
        TenantContext.clear();
    }
}
```

### 9.4 Tenant-Aware Queries

```java
@Repository
public interface DepartementRepository extends JpaRepository<Departement, Long> {
    @Query("SELECT d FROM Departement d WHERE d.tenantId = :tenantId AND d.deleted = false")
    List<Departement> findAllByTenantId(@Param("tenantId") String tenantId);
}
```

### 9.5 Future: Schema-Based Isolation

For multi-campus deployments:
- Each tenant gets a dedicated PostgreSQL schema
- Schema switching via `SET search_path`
- Shared connection pool with schema routing
- Independent migration per tenant

---

## 10. Deployment Architecture

### 10.1 Docker Compose (Development)

```
┌─────────────┐  ┌─────────────┐  ┌─────────────┐  ┌─────────────┐
│  Frontend   │  │   Backend   │  │  PostgreSQL  │  │   pgAdmin   │
│  (Nginx)    │  │ (Spring Boot│  │  (Port 5432) │  │  (Port 5050)│
│  Port: 3000 │  │  Port: 8080)│  │              │  │             │
└─────────────┘  └─────────────┘  └─────────────┘  └─────────────┘
        │               │               │               │
        └───────────────┴───────────────┴───────────────┘
                        smartcampus-network
```

### 10.2 Production Deployment

```
                    Internet
                       │
                  ┌────┴────┐
                  │  Cloud  │
                  │  Load   │
                  │Balancer │
                  └────┬────┘
                       │
            ┌──────────┼──────────┐
            │          │          │
      ┌─────┴──┐ ┌─────┴──┐ ┌────┴───┐
      │ Nginx  │ │ Nginx  │ │ Nginx  │
      │ (SSL)  │ │ (SSL)  │ │ (SSL)  │
      └─────┬──┘ └─────┬──┘ └────┬───┘
            │          │          │
      ┌─────┴──────────┴──────────┴───┐
      │        Application Layer       │
      │  ┌─────────┐  ┌─────────┐     │
      │  │ Backend  │  │ Backend │     │
      │  │ Node 1   │  │ Node 2  │     │
      │  └────┬────┘  └────┬────┘     │
      └───────┼────────────┼──────────┘
              │            │
      ┌───────┴────────────┴──────────┐
      │          Data Layer            │
      │  ┌──────────┐  ┌──────────┐   │
      │  │ PostgreSQL│  │  Redis   │   │
      │  │ Primary   │  │ (Cache)  │   │
      │  └────┬─────┘  └──────────┘   │
      │       │                        │
      │  ┌────┴─────┐                  │
      │  │ PostgreSQL│                  │
      │  │ Replica   │                  │
      │  └──────────┘                  │
      └────────────────────────────────┘
```

### 10.3 Kubernetes Deployment

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: smartcampus-backend
spec:
  replicas: 3
  selector:
    matchLabels:
      app: smartcampus-backend
  template:
    metadata:
      labels:
        app: smartcampus-backend
    spec:
      containers:
      - name: backend
        image: smartcampus/backend:latest
        ports:
        - containerPort: 8080
        env:
        - name: SPRING_DATASOURCE_URL
          valueFrom:
            secretKeyRef:
              name: smartcampus-secrets
              key: db-url
        resources:
          requests:
            memory: "512Mi"
            cpu: "250m"
          limits:
            memory: "1Gi"
            cpu: "500m"
        livenessProbe:
          httpGet:
            path: /api/actuator/health
            port: 8080
          initialDelaySeconds: 30
          periodSeconds: 10
        readinessProbe:
          httpGet:
            path: /api/actuator/health
            port: 8080
          initialDelaySeconds: 5
          periodSeconds: 5
```

### 10.4 CI/CD Pipeline

```
┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐    ┌─────────┐
│  Push   │───▶│  Build  │───▶│  Test   │───▶│  Docker │───▶│  Deploy │
│  Code   │    │         │    │         │    │  Build  │    │         │
└─────────┘    └─────────┘    └─────────┘    └─────────┘    └─────────┘
                   │              │              │              │
              ┌────┴────┐   ┌────┴────┐   ┌────┴────┐   ┌────┴────┐
              │Java 21  │   │JUnit 5  │   │Backend  │   │Docker   │
              │Node 20  │   │Vitest   │   │Frontend │   │Compose  │
              │Maven    │   │H2 DB    │   │Nginx    │   │K8s      │
              └─────────┘   └─────────┘   └─────────┘   └─────────┘
```

### 10.5 Environment Matrix

| Environment | Backend | Database | Cache | SSL | Replicas |
|------------|---------|----------|-------|-----|----------|
| **Development** | localhost:8080 | localhost:5432 | Local Caffeine | No | 1 |
| **Staging** | Docker Compose | Docker PostgreSQL | Docker Redis | Self-signed | 1 |
| **Production** | Kubernetes | Managed PostgreSQL | Managed Redis | Let's Encrypt | 2+ |
| **DR** | Kubernetes (DR region) | Read Replica | Redis Replica | Let's Encrypt | 1 |

### 10.6 Resource Requirements

| Component | CPU (Request/Limit) | Memory (Request/Limit) | Storage |
|-----------|--------------------|-----------------------|---------|
| Backend | 250m / 500m | 512Mi / 1Gi | - |
| Frontend | 100m / 200m | 128Mi / 256Mi | - |
| PostgreSQL | 500m / 1000m | 1Gi / 2Gi | 10Gi SSD |
| Redis | 100m / 250m | 128Mi / 256Mi | - |
| Nginx | 100m / 200m | 128Mi / 256Mi | - |

---

## Appendix A: Glossary

| Term | Definition |
|------|-----------|
| **Filière** | Study program or specialization within a department |
| **Étape** | Academic level (L1, L2, L3, M1, M2) |
| **Element de Module** | Component of a module (CM, TD, TP) |
| **Activité Pédagogique** | Teaching activity (lecture, lab, exam) |
| **Coordination** | Module coordination assignment |
| **Affectation** | Teaching assignment to a module |
| **Vacataire** | Adjunct/part-time faculty |
| **Permanent** | Full-time permanent faculty |

## Appendix B: API Summary

| Method | Endpoint | Description |
|--------|----------|-------------|
| POST | `/api/auth/login` | Authenticate user |
| POST | `/api/auth/register` | Register new user |
| POST | `/api/auth/refresh` | Refresh access token |
| GET | `/api/departments` | List all departments |
| POST | `/api/departments` | Create department |
| GET | `/api/departments/{id}` | Get department by ID |
| PUT | `/api/departments/{id}` | Update department |
| DELETE | `/api/departments/{id}` | Delete department |
| GET | `/api/modules` | List all modules |
| POST | `/api/modules` | Create module |
| GET | `/api/teachers` | List all teachers |
| POST | `/api/teachers` | Create teacher |
| GET | `/api/activities` | List all activities |
| POST | `/api/activities` | Create activity |
| GET | `/api/export/departments/{format}` | Export departments |
| GET | `/api/dashboard` | Get dashboard data |

---

*SmartCampus Architecture Book v2.0 — Confidential*
