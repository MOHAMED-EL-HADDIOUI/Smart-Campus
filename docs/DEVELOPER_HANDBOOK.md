# SmartCampus Developer Handbook

Comprehensive guide for developers working on the SmartCampus Enterprise v2.0 codebase.

**Version:** 2.0  
**Last Updated:** July 2026  
**Audience:** Backend & Frontend Developers

---

## Table of Contents

1. [Getting Started](#1-getting-started)
2. [Development Environment Setup](#2-development-environment-setup)
3. [Code Conventions](#3-code-conventions)
4. [Adding New Modules](#4-adding-new-modules)
5. [Adding New Entities](#5-adding-new-entities)
6. [Running Tests](#6-running-tests)
7. [Git Workflow](#7-git-workflow)
8. [Code Review Process](#8-code-review-process)

---

## 1. Getting Started

### 1.1 Prerequisites

Before you begin, ensure you have the following installed:

| Tool | Version | Purpose |
|------|---------|---------|
| **Java** | 21+ | Backend runtime |
| **Node.js** | 20+ | Frontend runtime |
| **npm** | 10+ | Frontend package manager |
| **Maven** | 3.8+ | Backend build tool |
| **Docker** | 24+ | Containerization |
| **Docker Compose** | 2.x | Multi-container orchestration |
| **Git** | 2.40+ | Version control |
| **IDE** | IntelliJ IDEA / VS Code | Development environment |

### 1.2 Quick Start

```bash
# Clone the repository
git clone https://github.com/your-org/smartcampus.git
cd smartcampus

# Start all services with Docker Compose
docker compose up -d

# Verify services are running
docker compose ps
```

### 1.3 Access Points

| Service | URL | Description |
|---------|-----|-------------|
| Frontend | http://localhost:3000 | React application |
| Backend API | http://localhost:8080 | REST API |
| Swagger UI | http://localhost:8080/swagger-ui.html | API documentation |
| pgAdmin | http://localhost:5050 | Database administration |

### 1.4 Default Credentials

| Service | Username | Password |
|---------|----------|----------|
| PostgreSQL | postgres | postgres |
| pgAdmin | admin@smartcampus.com | admin |

---

## 2. Development Environment Setup

### 2.1 Backend Setup

```bash
cd backend

# Set environment variables (optional, defaults work)
export SPRING_DATASOURCE_URL=jdbc:postgresql://localhost:5432/smartcampus
export SPRING_DATASOURCE_USERNAME=postgres
export SPRING_DATASOURCE_PASSWORD=postgres

# Run the application
./mvnw spring-boot:run
```

**IDE Configuration (IntelliJ IDEA):**
1. Import as Maven project
2. Enable annotation processing (Lombok + MapStruct)
3. Set JDK 21 as project SDK
4. Install Lombok plugin

**IDE Configuration (VS Code):**
1. Install Extension Pack for Java
2. Install Lombok Annotations Support
3. Install Spring Boot Extension Pack

### 2.2 Frontend Setup

```bash
cd frontend

# Install dependencies
npm install

# Start development server
npm run dev
```

**IDE Configuration (VS Code):**
1. Install TypeScript Vue Plugin (Volar)
2. Install ESLint extension
3. Install Prettier extension

### 2.3 Database Setup

```bash
# Create database
psql -U postgres -c "CREATE DATABASE smartcampus;"

# Verify creation
psql -U postgres -c "\l"
```

Flyway automatically runs migrations on application startup.

### 2.4 Environment Variables

| Variable | Default | Description |
|----------|---------|-------------|
| `SPRING_DATASOURCE_URL` | `jdbc:postgresql://localhost:5432/smartcampus` | Database URL |
| `SPRING_DATASOURCE_USERNAME` | `postgres` | Database user |
| `SPRING_DATASOURCE_PASSWORD` | `postgres` | Database password |
| `JWT_SECRET` | (generated) | JWT signing key |
| `JWT_EXPIRATION` | `900000` | Access token lifetime (ms) |

---

## 3. Code Conventions

### 3.1 Backend (Java)

#### Naming Conventions

| Element | Convention | Example |
|---------|-----------|---------|
| Classes | PascalCase | `DepartementService` |
| Methods | camelCase | `getAllDepartments()` |
| Variables | camelCase | `departmentName` |
| Constants | UPPER_SNAKE_CASE | `MAX_PAGE_SIZE` |
| Packages | lowercase | `fr.smartcampus.domain.entity` |
| Tables | snake_case | `departement` |
| Columns | snake_case | `created_at` |

#### Class Structure

```java
@Service
@RequiredArgsConstructor
@Transactional
public class DepartementService {

    private final DepartementRepository repository;
    private final DepartementMapper mapper;

    @Transactional(readOnly = true)
    public PaginatedResponse<DepartementResponse> getAll(Pageable pageable) {
        // Read operations use readOnly = true
    }

    @Transactional
    public DepartementResponse create(DepartementRequest request) {
        // Write operations use default @Transactional
    }
}
```

#### Key Rules

1. **Use Lombok annotations** — `@Data`, `@Getter`, `@Setter`, `@Builder`, `@RequiredArgsConstructor`
2. **Use MapStruct** for Entity ↔ DTO mapping (never manual mapping)
3. **Keep controllers thin** — delegate all logic to services
4. **Use `@PreAuthorize`** on every endpoint
5. **Document APIs** with `@Operation` and `@ApiResponses`
6. **Use `@BatchSize`** for collections to prevent N+1 queries
7. **Prefer constructor injection** via `@RequiredArgsConstructor`
8. **Extend `BaseEntity`** for all entities (gets `createdAt`, `updatedAt`, `deleted`, `version`)

### 3.2 Frontend (TypeScript)

#### Naming Conventions

| Element | Convention | Example |
|---------|-----------|---------|
| Components | PascalCase | `DepartmentTable.tsx` |
| Hooks | camelCase (use prefix) | `useDepartments()` |
| API functions | camelCase | `getDepartments()` |
| Types/Interfaces | PascalCase | `DepartmentResponse` |
| CSS classes | kebab-case | `department-table` |
| Files | PascalCase (components), camelCase (others) | `DepartmentTable.tsx`, `useAuth.ts` |

#### Component Structure

```typescript
// Functional component with hooks
export const DepartmentTable: React.FC = () => {
  const { data, isLoading } = useQuery({
    queryKey: ['departments'],
    queryFn: () => departmentsApi.getAll(),
  });

  if (isLoading) return <SkeletonLoader />;

  return (
    <DataTable
      data={data?.content || []}
      columns={columns}
    />
  );
};
```

#### Key Rules

1. **Use functional components** with hooks (no class components)
2. **Use React Query** for server state management
3. **Use React Hook Form** with Zod for form validation
4. **Use MUI components** for UI consistency
5. **Keep API calls** in `api/endpoints.ts`
6. **TypeScript strict mode** — no `any` types
7. **ESLint + Prettier** — run before committing

### 3.3 File Organization

```
src/
├── api/
│   ├── client.ts          # Axios instance with interceptors
│   └── endpoints.ts       # API endpoint definitions
├── components/
│   ├── common/            # Reusable UI components
│   │   ├── DataTable.tsx
│   │   ├── PageHeader.tsx
│   │   ├── ConfirmDialog.tsx
│   │   ├── LoadingSpinner.tsx
│   │   └── ErrorBoundary.tsx
│   └── layout/            # Layout components
│       ├── DashboardLayout.tsx
│       ├── Sidebar.tsx
│       └── AppBar.tsx
├── contexts/
│   ├── AuthContext.tsx     # Authentication state
│   └── ThemeContext.tsx    # Theme (dark/light)
├── hooks/
│   └── useAuth.ts          # Authentication hook
├── pages/                  # Page components
│   ├── login/
│   ├── dashboard/
│   ├── departments/
│   └── ...
├── theme/
│   ├── theme.ts            # MUI theme configuration
│   └── global.css
└── types/
    └── index.ts            # TypeScript interfaces
```

---

## 4. Adding New Modules

### 4.1 Backend Module

#### Step 1: Create the Domain Entity

Create `backend/src/main/java/fr/smartcampus/domain/entity/YourEntity.java`:

```java
package fr.smartcampus.domain.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "your_entity")
@Getter @Setter
@NoArgsConstructor @AllArgsConstructor
@Builder
public class YourEntity extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    private String description;
}
```

#### Step 2: Create the Database Migration

Create `backend/src/main/resources/db/migration/V<next>__create_your_entity_table.sql`:

```sql
CREATE TABLE your_entity (
    id BIGSERIAL PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    description TEXT,
    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    deleted BOOLEAN DEFAULT FALSE,
    version INTEGER DEFAULT 0
);

CREATE INDEX idx_your_entity_name ON your_entity(name) WHERE deleted = FALSE;
```

#### Step 3: Create the Repository

Create `backend/src/main/java/fr/smartcampus/infrastructure/persistence/repository/YourEntityRepository.java`:

```java
package fr.smartcampus.infrastructure.persistence.repository;

import fr.smartcampus.domain.entity.YourEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface YourEntityRepository extends JpaRepository<YourEntity, Long> {
}
```

#### Step 4: Create Request/Response DTOs

**Request DTO** — `shared/dto/request/YourEntityRequest.java`:

```java
package fr.smartcampus.shared.dto.request;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class YourEntityRequest {
    @NotBlank
    private String name;

    private String description;
}
```

**Response DTO** — `shared/dto/response/YourEntityResponse.java`:

```java
package fr.smartcampus.shared.dto.response;

import lombok.Builder;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@Builder
public class YourEntityResponse {
    private Long id;
    private String name;
    private String description;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
}
```

#### Step 5: Create the MapStruct Mapper

Create `shared/mapper/YourEntityMapper.java`:

```java
package fr.smartcampus.shared.mapper;

import fr.smartcampus.domain.entity.YourEntity;
import fr.smartcampus.shared.dto.response.YourEntityResponse;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface YourEntityMapper {
    YourEntityResponse toResponse(YourEntity entity);
}
```

#### Step 6: Create the Service

Create `application/service/YourEntityService.java`:

```java
package fr.smartcampus.application.service;

import fr.smartcampus.domain.entity.YourEntity;
import fr.smartcampus.infrastructure.persistence.repository.YourEntityRepository;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class YourEntityService {

    private final YourEntityRepository repository;

    @Transactional(readOnly = true)
    public PaginatedResponse<YourEntity> getAll(Pageable pageable) {
        var page = repository.findAll(pageable);
        return new PaginatedResponse<>(
            page.getContent(), page.getNumber(), page.getSize(),
            page.getTotalElements(), page.getTotalPages()
        );
    }

    @Transactional(readOnly = true)
    public YourEntity getById(Long id) {
        return repository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("YourEntity not found with id: " + id));
    }

    @Transactional
    public YourEntity create(YourEntity entity) {
        return repository.save(entity);
    }

    @Transactional
    public YourEntity update(Long id, YourEntity updated) {
        YourEntity existing = getById(id);
        existing.setName(updated.getName());
        existing.setDescription(updated.getDescription());
        return repository.save(existing);
    }

    @Transactional
    public void delete(Long id) {
        YourEntity entity = getById(id);
        entity.softDelete();
        repository.save(entity);
    }
}
```

#### Step 7: Create the Controller

Create `presentation/controller/YourEntityController.java`:

```java
package fr.smartcampus.presentation.controller;

import fr.smartcampus.application.service.YourEntityService;
import fr.smartcampus.shared.dto.PaginatedResponse;
import fr.smartcampus.shared.dto.request.YourEntityRequest;
import fr.smartcampus.shared.dto.response.YourEntityResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("your-entities")
@RequiredArgsConstructor
@Tag(name = "Your Entities", description = "Your entity management")
public class YourEntityController extends BaseApiController {

    private final YourEntityService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'READ_ONLY')")
    @Operation(summary = "List all entities")
    public ResponseEntity<PaginatedResponse<YourEntityResponse>> getAll(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {
        // Implementation
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'READ_ONLY')")
    @Operation(summary = "Get entity by ID")
    public ResponseEntity<YourEntityResponse> getById(@PathVariable Long id) {
        // Implementation
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create entity")
    public ResponseEntity<YourEntityResponse> create(@Valid @RequestBody YourEntityRequest request) {
        // Implementation
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update entity")
    public ResponseEntity<YourEntityResponse> update(@PathVariable Long id,
                                                      @Valid @RequestBody YourEntityRequest request) {
        // Implementation
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete entity")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        // Implementation
    }
}
```

### 4.2 Frontend Module

#### Step 1: Add TypeScript Types

Add to `frontend/src/types/index.ts`:

```typescript
export interface YourEntity {
  id: number;
  name: string;
  description?: string;
  createdAt: string;
  updatedAt: string;
}

export interface YourEntityRequest {
  name: string;
  description?: string;
}
```

#### Step 2: Add API Endpoints

Add to `frontend/src/api/endpoints.ts`:

```typescript
export const yourEntitiesApi = {
  getAll: (params?: { page?: number; size?: number }) =>
    apiClient.get<PaginatedResponse<YourEntity>>('/your-entities', { params }).then((r) => r.data),
  getById: (id: number) =>
    apiClient.get<YourEntity>(`/your-entities/${id}`).then((r) => r.data),
  create: (data: YourEntityRequest) =>
    apiClient.post<YourEntity>('/your-entities', data).then((r) => r.data),
  update: (id: number, data: YourEntityRequest) =>
    apiClient.put<YourEntity>(`/your-entities/${id}`, data).then((r) => r.data),
  delete: (id: number) =>
    apiClient.delete(`/your-entities/${id}`),
};
```

#### Step 3: Create the Page Component

Create `frontend/src/pages/your-entities/YourEntityPage.tsx`:

```typescript
import React from 'react';
import { useQuery } from '@tanstack/react-query';
import { DataTable, PageHeader, LoadingSpinner } from '../../components/common';
import { yourEntitiesApi } from '../../api/endpoints';

export const YourEntityPage: React.FC = () => {
  const { data, isLoading } = useQuery({
    queryKey: ['yourEntities'],
    queryFn: () => yourEntitiesApi.getAll(),
  });

  if (isLoading) return <LoadingSpinner />;

  return (
    <div>
      <PageHeader title="Your Entities" />
      <DataTable
        data={data?.content || []}
        columns={[
          { field: 'name', headerName: 'Name' },
          { field: 'description', headerName: 'Description' },
        ]}
      />
    </div>
  );
};
```

#### Step 4: Add Route

Add to your router configuration:

```typescript
import { YourEntityPage } from './pages/your-entities/YourEntityPage';

<Route path="/your-entities" element={<YourEntityPage />} />
```

---

## 5. Adding New Entities

### 5.1 Step-by-Step Checklist

When adding a new entity to the system, follow this checklist:

- [ ] Create database migration (`V<next>__create_<table>.sql`)
- [ ] Create domain entity (extends `BaseEntity`)
- [ ] Create repository (extends `JpaRepository`)
- [ ] Create request DTO with validation
- [ ] Create response DTO with builder
- [ ] Create MapStruct mapper
- [ ] Create service with `@Transactional`
- [ ] Create controller with `@PreAuthorize`
- [ ] Add Swagger annotations (`@Operation`, `@Tag`)
- [ ] Add frontend TypeScript types
- [ ] Add API endpoint functions
- [ ] Create page component
- [ ] Add route
- [ ] Write unit tests
- [ ] Update documentation

### 5.2 Entity Best Practices

1. **Always extend `BaseEntity`** — gets `createdAt`, `updatedAt`, `deleted`, `version`
2. **Use `@Builder`** for entity construction
3. **Use `@BatchSize`** for lazy collections
4. **Implement soft delete** — never physically remove data
5. **Use optimistic locking** — `@Version` field prevents concurrent updates
6. **Validate at API boundary** — use `@Valid`, `@NotBlank`, `@Size`

### 5.3 Repository Best Practices

1. **Extend `JpaRepository`** for standard CRUD
2. **Add custom queries** for complex operations
3. **Use `@Query`** for JPQL queries
4. **Implement soft delete queries** — filter by `deleted = false`

### 5.4 Service Best Practices

1. **Use `@Transactional(readOnly = true)`** for read operations
2. **Use `@Transactional`** for write operations
3. **Throw `ResourceNotFoundException`** for missing entities
4. **Throw `BadRequestException`** for invalid input
5. **Use constructor injection** via `@RequiredArgsConstructor`

### 5.5 Controller Best Practices

1. **Keep controllers thin** — delegate to services
2. **Use `@PreAuthorize`** on every endpoint
3. **Use `@Operation`** for Swagger documentation
4. **Use `@Valid`** for request validation
5. **Return `ResponseEntity`** with proper HTTP status codes

---

## 6. Running Tests

### 6.1 Backend Tests

```bash
cd backend

# Run all tests
./mvnw test

# Run a specific test class
./mvnw test -Dtest=DepartementServiceTest

# Run with coverage
./mvnw test jacoco:report

# Run integration tests
./mvnw verify
```

**Test Database:**
- H2 in-memory database for unit tests
- Testcontainers for integration tests

### 6.2 Frontend Tests

```bash
cd frontend

# Run all tests
npm run test

# Run in watch mode
npx vitest --watch

# Run with coverage
npx vitest --coverage
```

### 6.3 E2E Tests

```bash
# Run end-to-end tests
npm run test:e2e

# Run specific test file
npx playwright test tests/login.spec.ts
```

### 6.4 Test Structure

```
src/test/java/fr/smartcampus/
├── application/service/
│   ├── DepartementServiceTest.java
│   └── ModuleServiceTest.java
├── infrastructure/persistence/
│   └── repository/
│       └── DepartementRepositoryTest.java
└── presentation/controller/
    └── DepartementControllerTest.java
```

### 6.5 Writing Tests

**Service Test Example:**

```java
@SpringBootTest
@ActiveProfiles("test")
class DepartementServiceTest {

    @Autowired
    private DepartementService service;

    @Test
    void shouldCreateDepartement() {
        // Given
        Departement dept = Departement.builder()
            .name("Computer Science")
            .code("CS")
            .build();

        // When
        Departement result = service.create(dept);

        // Then
        assertThat(result).isNotNull();
        assertThat(result.getName()).isEqualTo("Computer Science");
    }

    @Test
    void shouldThrowWhenNotFound() {
        // When & Then
        assertThatThrownBy(() -> service.getById(999L))
            .isInstanceOf(ResourceNotFoundException.class);
    }
}
```

**Controller Test Example:**

```java
@WebMvcTest(DepartementController.class)
class DepartementControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private DepartementService service;

    @Test
    void shouldReturnDepartement() throws Exception {
        // Given
        DepartementResponse response = DepartementResponse.builder()
            .id(1L)
            .name("Computer Science")
            .build();
        when(service.getById(1L)).thenReturn(response);

        // When & Then
        mockMvc.perform(get("/api/departments/1")
            .header("Authorization", "Bearer <token>"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.name").value("Computer Science"));
    }
}
```

---

## 7. Git Workflow

### 7.1 Branch Strategy

```
main          ← production-ready code
  └── develop ← integration branch
       ├── feature/xxx   ← new features
       ├── fix/xxx       ← bug fixes
       └── release/x.x.x ← release preparation
```

### 7.2 Branch Naming

| Type | Pattern | Example |
|------|---------|---------|
| Feature | `feature/<short-description>` | `feature/add-department-export` |
| Bug Fix | `fix/<short-description>` | `fix/pagination-offset` |
| Release | `release/<version>` | `release/2.0.0` |
| Hotfix | `hotfix/<short-description>` | `hotfix/security-patch` |

### 7.3 Commit Convention

Use [Conventional Commits](https://www.conventionalcommits.org/):

```
feat: add new department export endpoint
fix: resolve pagination offset issue
docs: update API documentation
refactor: extract audit service logic
test: add unit tests for module service
chore: update dependencies
style: format code with Prettier
perf: optimize database queries
ci: add GitHub Actions workflow
```

### 7.4 Daily Workflow

```bash
# Start your day
git checkout develop
git pull origin develop

# Create feature branch
git checkout -b feature/my-feature

# Make changes
# ...

# Commit changes
git add .
git commit -m "feat: add my feature"

# Push to remote
git push origin feature/my-feature

# Create Pull Request on GitHub
```

### 7.5 Keeping Branch Updated

```bash
# Fetch latest changes
git fetch origin

# Rebase on develop
git checkout feature/my-feature
git rebase origin/develop

# Resolve conflicts if any
# ...

# Force push (safe for feature branches)
git push origin feature/my-feature --force-with-lease
```

### 7.6 Merge Strategy

1. **Feature → Develop:** Squash merge (clean history)
2. **Develop → Main:** Regular merge (preserve history)
3. **Hotfix → Main:** Regular merge + cherry-pick to develop

---

## 8. Code Review Process

### 8.1 Before Submitting a PR

- [ ] All tests pass locally
- [ ] Code follows style guidelines
- [ ] No `console.log` or `System.out.println` in production code
- [ ] No hardcoded secrets or credentials
- [ ] Documentation updated if needed
- [ ] Database migrations tested
- [ ] API changes documented in Swagger

### 8.2 PR Description Template

```markdown
## Summary
Brief description of changes

## Type of Change
- [ ] Bug fix
- [ ] New feature
- [ ] Breaking change
- [ ] Documentation update

## Testing
- [ ] Unit tests added/updated
- [ ] Integration tests added/updated
- [ ] Manual testing performed

## Screenshots (if applicable)
[Add screenshots of UI changes]

## Checklist
- [ ] Code follows style guidelines
- [ ] Self-review completed
- [ ] Documentation updated
- [ ] No breaking changes (or documented)
```

### 8.3 Review Checklist

**For Reviewers:**

- [ ] Code is clean and readable
- [ ] No security vulnerabilities
- [ ] Performance is acceptable
- [ ] Error handling is proper
- [ ] Tests are comprehensive
- [ ] Documentation is accurate
- [ ] No unnecessary complexity

### 8.4 Review Process

1. **Author** creates PR with description
2. **Reviewer** reviews within 24 hours
3. **Author** addresses feedback
4. **Reviewer** approves or requests changes
5. **Author** merges after approval + CI passes

### 8.5 Common Review Feedback

| Issue | Recommendation |
|-------|---------------|
| Missing `@PreAuthorize` | Add role-based access control |
| No `@Transactional` | Add transaction management |
| Hardcoded values | Extract to configuration |
| Missing validation | Add `@Valid` annotations |
| N+1 queries | Use `@BatchSize` or `@EntityGraph` |
| No error handling | Add try-catch or use `@ControllerAdvice` |
| Missing tests | Add unit/integration tests |

---

## Appendix A: Useful Commands

### Backend

```bash
# Run application
./mvnw spring-boot:run

# Run tests
./mvnw test

# Build JAR
./mvnw clean package

# Skip tests
./mvnw clean package -DskipTests

# Run specific test
./mvnw test -Dtest=DepartementServiceTest

# Generate test coverage
./mvnw test jacoco:report
```

### Frontend

```bash
# Install dependencies
npm install

# Start dev server
npm run dev

# Build for production
npm run build

# Run tests
npm run test

# Run linter
npm run lint

# Format code
npm run format
```

### Docker

```bash
# Start services
docker compose up -d

# Stop services
docker compose down

# View logs
docker compose logs -f backend

# Rebuild
docker compose up -d --build

# Clean volumes
docker compose down -v
```

### Database

```bash
# Connect to database
psql -U postgres -d smartcampus

# List tables
\dt

# Describe table
\d departement

# Run migration
flyway migrate

# Check migration status
flyway info
```

---

*SmartCampus Developer Handbook v2.0 — Internal Use Only*
