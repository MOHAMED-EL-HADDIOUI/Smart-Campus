# SmartCampus Changelog

All notable changes to the SmartCampus platform are documented in this file.

---

## [1.0.0] - 2024-01-01

### Initial Release

First production release of the SmartCampus University Academic Management Platform.

---

### Features

#### Core Academic Management

- **Departments** - Full CRUD operations for academic departments
- **Programs (Filiere)** - Study program management with department association
- **Accreditations** - Program accreditation period tracking
- **Etapes** - Academic level management (L1-L3, M1-M2)
- **Modules** - Course module management with descriptions
- **Elements de Module** - Module component management (CM, TD, TP)
- **Activites Pedagogiques** - Teaching activity tracking with volume horaire

#### Teacher Management

- **Enseignants** - Teacher management with SINGLE_TABLE inheritance
- **Enseignant Permanent** - Permanent faculty with grade tracking
- **Enseignant Vacataire** - Adjunct faculty with CIN code tracking
- **Diplomes** - Diploma management for adjunct teachers

#### Temporal Management

- **Annees Universitaires** - Academic year management
- **Periodes d'Enseignement** - Teaching period (semester) management
- **Reunions Annuelles** - Annual meeting management with participant tracking

#### Assignments & Coordination

- **Affectations Departement** - Teacher-department assignment tracking
- **Coordinations** - Module coordination assignment management
- **Affectations Enseignement** - Teaching activity assignment management

#### Authentication & Authorization

- **JWT Authentication** - Token-based authentication with access and refresh tokens
- **Role-Based Access Control** - 5-role system (ADMIN, HEAD_OF_DEPARTMENT, COORDINATOR, TEACHER, READ_ONLY)
- **Password Management** - Forgot password, reset password, change password flows
- **User Profile** - Current user profile endpoint

#### Dashboard & Analytics

- **Dashboard Statistics** - Aggregate counts across all entities
- **Department Statistics** - Entity counts per department
- **Monthly Trends** - Activity and meeting trends over time

#### Data Export

- **PDF Export** - Departments, teachers, and modules export to PDF
- **Excel Export** - Departments, teachers, and modules export to Excel
- **CSV Export** - Departments export to CSV

#### Search & Bulk Operations

- **Global Search** - Cross-entity search functionality
- **Bulk Delete** - Mass soft-delete of entities by type and IDs
- **Bulk Update** - Mass update of entity fields

#### File Management

- **File Upload** - Secure file upload with type and size validation
- **File Serving** - Secure file serving with path traversal protection
- **File Deletion** - Authenticated file removal

#### Notifications

- **User Notifications** - Per-user notification management
- **Unread Count** - Unread notification count endpoint
- **Mark as Read** - Individual and batch mark-as-read operations

#### Audit & Compliance

- **Audit Logging** - AOP-based automatic change tracking
- **Audit Log Viewer** - Admin-only audit log querying
- **Soft Delete** - Data preservation with soft delete across all entities
- **Optimistic Locking** - Concurrent update protection via version fields

#### Frontend

- **Login Page** - Secure authentication interface
- **Dashboard** - Overview with statistics and charts
- **16 Entity Pages** - Full CRUD interfaces for all entities
- **Calendar View** - Visual calendar for academic scheduling
- **Profile Page** - User profile management
- **Settings Page** - Application settings
- **Responsive Layout** - Sidebar navigation with app bar
- **Dark/Light Theme** - Theme switching support

---

### Security Fixes

- **Path Traversal Prevention** - File upload endpoint validates resolved paths against upload directory
- **BCrypt Password Hashing** - All passwords stored with BCrypt (10 rounds)
- **CORS Configuration** - Restricted allowed origins to development defaults
- **Input Validation** - Bean Validation on all request DTOs
- **SQL Injection Prevention** - JPA/Hibernate parameterized queries throughout
- **JWT Token Validation** - Signature and expiration verification on every request
- **CSRF Disabled** - Stateless API design eliminates CSRF vulnerability

---

### Performance Optimizations

- **Caffeine Caching** - In-memory caching for 8 entity types with 30-minute TTL
- **Pagination** - Server-side pagination on all list endpoints
- **Batch Loading** - `@BatchSize` on collection associations to prevent N+1 queries
- **Connection Pooling** - HikariCP with configurable pool sizes
- **Flyway Migrations** - Automated schema management with versioned migrations
- **Gzip Compression** - Enabled in Nginx for static assets
- **Index Optimization** - Comprehensive indexes for search and foreign key queries

---

### Infrastructure

- **Docker Compose** - Multi-container setup (PostgreSQL, Backend, Frontend, pgAdmin)
- **Backend Dockerfile** - Multi-stage build (JDK 21 build → JRE 21 runtime)
- **Frontend Dockerfile** - Multi-stage build (Node 20 build → Nginx runtime)
- **Nginx Configuration** - Reverse proxy with static file serving and API proxying
- **Health Checks** - Docker health checks for PostgreSQL and Backend
- **pgAdmin** - Database administration interface included

---

### Database

- **19 Flyway Migrations** - Complete schema management from V1 to V19
- **Seed Data** - Pre-populated with 3 users, 3 departments, 5 programs, 15 modules, 10 teachers
- **16 Tables** - Comprehensive relational schema
- **25+ Indexes** - Performance-optimized query paths
- **Soft Delete Columns** - All entities support soft deletion
- **Optimistic Locking** - Version column on all entities

---

### Developer Experience

- **Swagger UI** - Interactive API documentation at `/api/swagger-ui.html`
- **OpenAPI Spec** - Machine-readable API specification at `/api/v3/api-docs`
- **Spring Boot Actuator** - Health, info, and metrics endpoints
- **MapStruct** - Type-safe object mapping between entities and DTOs
- **Lombok** - Boilerplate code reduction
- **Clean Architecture** - Clear separation of concerns across 4 layers
- **TypeScript Frontend** - Full type safety on the client side
- **React Query** - Server state management with automatic caching
- **React Hook Form + Zod** - Form validation with schema-based approach

---

### Test Coverage

- **Backend Tests** - Unit tests with H2 in-memory database
- **Frontend Tests** - Vitest with React Testing Library
- **CI Pipeline** - GitHub Actions workflow for automated testing

---

## [Unreleased]

### Planned Features

- Rate limiting on backend (Bucket4j)
- Account lockout after failed attempts
- Multi-factor authentication
- Redis caching for multi-instance deployments
- WebSocket notifications
- Excel/CSV import functionality
- Advanced reporting and analytics
- Bulk create endpoints
- User management CRUD for ADMIN
- Dark mode improvements
- Mobile responsive optimizations
- Kubernetes deployment manifests
- Prometheus/Grafana monitoring stack

---

**SmartCampus** - Built for academic excellence.
