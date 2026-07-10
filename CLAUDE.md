# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Project Overview

SmartCampus is a production-grade university academic management platform built with Clean Architecture and Domain-Driven Design. It manages departments, programs (filières), modules, teachers, and pedagogical activities.

## Architecture

### Clean Architecture Layers (backend)

Dependencies always point **inward** toward the domain layer:

```
presentation → application → domain
infrastructure → domain
shared → domain
domain → (nothing)
```

| Layer | Package | Purpose |
|-------|---------|---------|
| Presentation | `fr.smartcampus.presentation` | REST controllers, DTOs — thin, delegates to services |
| Application | `fr.smartcampus.application` | Service classes, business logic, `@Transactional` |
| Domain | `fr.smartcampus.domain` | JPA entities, enums, `BaseEntity` (createdAt, updatedAt, deleted, version) |
| Infrastructure | `fr.smartcampus.infrastructure` | Repositories, JWT security, audit AOP, Caffeine cache, config |
| Shared | `fr.smartcampus.shared` | Request/response DTOs, exceptions, export (PDF/Excel/CSV), MapStruct mappers |

### Frontend (React + TypeScript)

| Directory | Purpose |
|-----------|---------|
| `src/api/` | Axios-based API client, React Query hooks |
| `src/components/` | Reusable UI components (common/ and layout/) |
| `src/pages/` | Page components, one folder per domain entity |
| `src/contexts/` | React contexts (auth, theme, i18n) |
| `src/hooks/` | Custom React hooks |
| `src/theme/` | MUI theme customization |

### Domain Entities (Academic Hierarchy)

```
Departement (1) → (N) Filiere → (N) Accreditation → (N) Etape
                                                     → (N) Module → (N) ElementDeModule → (N) ActivitePedagogique
```

- **Enseignant** uses SINGLE_TABLE inheritance: `EnseignantPermanent` (full-time) and `EnseignantVacataire` (adjunct)
- **AnneeUniversitaire** → PeriodeEnseignement, ReunionAnnuelle, Coordination, AffectationEnseignement
- All entities use soft delete (`deleted` flag) and optimistic locking (`@Version`)

### Key Technical Decisions

- **Security**: JWT-based (JJWT 0.12.6), stateless sessions, BCrypt (10 rounds), `@PreAuthorize` on controllers
- **Caching**: Caffeine (L1, 30min TTL, 100 entries max per cache) with `@CacheEvict` on updates
- **Database migrations**: Flyway (SQL files in `backend/src/main/resources/db/migration/`)
- **Multi-tenancy**: Row-level tenant isolation via `tenant_id` column + `TenantFilter` filter
- **Real-time**: Spring WebSocket + STOMP with SockJS fallback
- **Export**: iText (PDF), Apache POI (Excel), OpenCSV (CSV)
- **Testing**: JUnit 5 + H2 in-memory DB (backend), Vitest + Testing Library (frontend), Playwright (E2E)

## Commands

### Backend (Java 21, Spring Boot 3.3.3, Maven)

```bash
cd backend

# Run the application
./mvnw spring-boot:run

# Run all tests
./mvnw test

# Run tests with coverage (JaCoCo, min 60% line / 50% branch)
./mvnw verify

# Run a single test class
./mvnw test -Dtest=DepartementServiceTest

# Build without tests
./mvnw clean package -DskipTests

# OWASP dependency security scan
./mvnw org.owasp:dependency-check-maven:check
```

### Frontend (React 18, TypeScript, Vite)

```bash
cd frontend

# Install dependencies
npm install

# Start dev server
npm run dev

# Run unit tests (Vitest)
npm run test

# Run tests in watch mode
npm run test:watch

# Run tests with coverage
npm run test:coverage

# Run E2E tests (Playwright)
npm run test:e2e

# TypeScript check + production build
npm run build
```

### Docker

```bash
# Start full development stack
docker compose up -d

# Production stack
docker compose -f docker-compose.prod.yml up -d
```

## Code Conventions

- **Backend**: Lombok (`@Data`, `@Builder`), MapStruct for DTO conversions, `@Valid` for input validation
- **Frontend**: Functional components with hooks, React Query for server state, React Hook Form + Zod for forms, MUI v5 sx/styled components
- **API**: All REST endpoints under `/api/`, paginated responses use `PaginatedResponse<T>`
- **Exception handling**: `ResourceNotFoundException`, `BadRequestException` with global `@RestControllerAdvice`
- **Tests**: Controllers tested with `@WebMvcTest`, services with `@SpringBootTest` + H2, frontend with `@testing-library/react`
- **CI**: Tests run on push/PR via GitHub Actions (backend + frontend + Semgrep SAST)

## Documentation

| File | What it covers |
|------|----------------|
| `docs/ARCHITECTURE_BOOK.md` | Full architecture, layer diagrams, entity relationships, security, caching, deployment |
| `docs/DEVELOPER_HANDBOOK.md` | Setup, conventions, adding entities/modules, testing, Git workflow |
| `docs/API_BOOK.md` | API reference |
| `docs/DEPLOYMENT_GUIDE.md` | Deployment (Docker, K8s, Terraform) |
| `docs/SECURITY_GUIDE.md` | Security model, audit, compliance |

## Key Infrastructure Packages

| Package | Purpose |
|---------|---------|
| `infrastructure/security/` | JwtTokenProvider, JwtAuthenticationFilter, SecurityConfig, UserDetailsServiceImpl |
| `infrastructure/persistence/repository/` | Spring Data JPA repositories + SoftDeleteRepository |
| `infrastructure/audit/` | AOP-based AuditAspect for entity change tracking |
| `infrastructure/cache/` | Caffeine cache configuration |
| `infrastructure/config/` | WebSocketConfig, CorsConfig, Internationalization config |
| `infrastructure/ai/` | AI gateway, search intelligence |
