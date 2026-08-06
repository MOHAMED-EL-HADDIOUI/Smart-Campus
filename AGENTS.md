# AGENTS.md

High-signal guidance for OpenCode sessions working in this repo. Read `CLAUDE.md` for the full architecture overview and `docs/` for deep dives; this file covers only what an agent would likely get wrong without it.

## Toolchain (verified from config)

- **Backend**: Java 21 (runtime/Docker/CI) but pom.xml compiles to Java 17 (`<release>17</release>`). Spring Boot 3.3.3, Maven (`./mvnw` — on Windows PowerShell use `.\mvnw.cmd`). PostgreSQL 16, Flyway migrations (75 files in `backend/src/main/resources/db/migration/`), Caffeine cache, JJWT 0.12.6, MapStruct 1.6.3, Lombok.
- **Frontend**: React 18, TypeScript, Vite, MUI v5, React Router 6. Node 20+.
- **Docker**: `docker compose up -d` starts postgres + pgadmin + backend + frontend + nginx. Frontend has **no host port** — nginx (`:80`/`:443`) is the only entry point; reach the app at http://localhost, the API at http://localhost:8080/api. Backend and pgAdmin bind to `127.0.0.1` only (not LAN-reachable).

### Commands

Backend (run from `backend/`):
```bash
./mvnw spring-boot:run            # run app
./mvnw test                        # all tests
./mvnw test -Dtest=DepartementServiceTest              # single test class
./mvnw test -Dtest=DepartementServiceTest#getById     # single test method
./mvnw verify                      # tests + JaCoCo coverage gate (>=60% line, >=50% branch)
./mvnw clean package -DskipTests    # build jar
./mvnw org.owasp:dependency-check-maven:check          # OWASP CVE scan
```

Frontend (run from `frontend/`):
```bash
npm install
npm run dev              # vite dev server
npm run build            # tsc typecheck + vite build — this IS the typecheck step
npm run test             # vitest run (single pass)
npm run test:watch
npm run test:coverage
npm run test:e2e         # playwright
```

### What's missing / non-obvious

- **No `lint` or `typecheck` script on the frontend.** `npm run build` runs `tsc` — use it (or `npx tsc --noEmit`) to typecheck. No ESLint config exists; do not assume `npm run lint` works.
- **Backend tests run on two different engines depending on where you are:**
  - Local `@SpringBootTest` uses **H2 in-memory** via `backend/src/test/resources/application-test.properties`, with **Flyway disabled** (`spring.flyway.enabled=false`) and `ddl-auto=create-drop`. Schema comes from JPA annotations, not migrations — a migration can be wrong and tests will still pass.
  - CI runs `./mvnw verify -B` against a **real PostgreSQL 16** service (`smartcampus_test` DB). PostgreSQL-only column types/constraints are caught in CI, not locally. Run `docker compose up -d postgres` if you need local Postgres parity.
- **CI enforces the JaCoCo coverage gate on every push/PR** (`ci.yml` runs `./mvnw verify -B`), so a migration or test gap that passes locally on H2 can still fail CI. Release (`release.yml`) also runs `verify`.
- **Frontend CI runs `npm run build` (tsc) + `npm run test`** — type errors and test failures are caught in CI.
- **Security scans (security.yml + ci.yml)**: Semgrep SAST (Java + TS + OWASP auto) on every push/PR; OWASP dependency-check on PRs (ci.yml) and push to main/develop + weekly (security.yml); Trivy container scan, CodeQL, and SBOM generation in security.yml.

## Repo map (top-level)

Core development happens in `backend/` (Spring Boot, `fr.smartcampus` packages) and `frontend/` (React). Everything else is peripheral:

- `microservices/` — Spring Cloud Gateway/Discovery/Config + shared Kafka config, **separate Maven modules** (Java 21, not built by `backend/pom.xml`; not in docker-compose).
- `cli/`, `mobile/` (React Native/Expo), `sdk/` (TypeScript/Python/Java/Go/.NET client SDKs), `developer-portal/` (consumer docs + samples), `monitoring/` (Prometheus + Grafana config), `platform/api-versioning/` (versioning policy — the API is versioned `/api/v1`).
- `helm/`, `k8s/` (with `overlays/staging|production`), `terraform/`, `docker-compose.prod.yml` — deploy targets, not needed for day-to-day dev.
- Release flow: tag `v*` → `release.yml` (verify, build, push ghcr images, GitHub Release) → `deploy.yml` auto-deploys staging, production is manual `workflow_dispatch`.

## Architecture essentials (not obvious from filenames)

Clean Architecture, dependencies point **inward** toward `backend/src/main/java/fr/smartcampus/domain`:

```
presentation → application → domain
infrastructure → domain
shared        → domain
domain        → (nothing)
```

- **Domain entities** (`domain/entity/`) are the source of truth for schema, not Flyway. `ddl-auto=validate` in `application.yml`, `update` in the `local` profile.
- **SINGLE_TABLE inheritance** for `Enseignant` → `EnseignantPermanent` / `EnseignantVacataire`. Don't add a new teacher subtype without a discriminator value.
- **All entities** extend `BaseEntity` (createdAt, updatedAt, deleted, version). Soft delete via `deleted` flag + `TenantFilter` (row-level multi-tenancy via `tenant_id`); `@Version` for optimistic locking. Never hard-delete an entity that extends `BaseEntity` — set `deleted = true`.
- **Mappers** are MapStruct interfaces; Lombok + MapStruct annotation processors are wired in `pom.xml` via `lombok-mapstruct-binding`. Generated mapper impls land under `target/generated-sources/annotations` — if a mapper "disappears", run `./mvnw clean compile`.
- **REST** endpoints under `/api/`. Pagination uses `PaginatedResponse<T>`. Validation via `@Valid`; exceptions via `ResourceNotFoundException` / `BadRequestException` handled by a global `@RestControllerAdvice`.
- **Security**: JWT (stateless, BCrypt 10 rounds), `@PreAuthorize` on controllers. WebSocket uses STOMP + SockJS fallback.

## Key infrastructure packages

`infrastructure/` has ~18 subpackages; the ones you'll hit most:

| Path (under `backend/.../infrastructure/`) | Purpose |
|---|---|
| `security/` | `JwtTokenProvider`, `JwtAuthenticationFilter`, `SecurityConfig`, `UserDetailsServiceImpl` |
| `tenant/` | Multi-tenancy: `TenantFilter` (row-level `tenant_id`), `TenantContext`, `TenantInterceptor` |
| `persistence/repository/` | Spring Data JPA + `SoftDeleteRepository` base; ~120 repos, grouped by domain (`ai/`, `billing/`, `cs/`, `ent/`, `mkt/`, `ops/`, `rag/`, plus flat academic ones) |
| `audit/` | AOP `AuditAspect` for entity change tracking |
| `cache/` | Caffeine: default 30min TTL, max 100 entries/cache, per-cache TTL overrides (e.g. `rag-search` 5min) |
| `ai/` | `AIGateway`, `OpenAiProvider`, `EmbeddingService`, prompt security, streaming |
| `billing/`, `cloud/`, `compliance/`, `datawarehouse/`, `idempotency/`, `integrations/`, `metrics/`, `streaming/`, `config/`, `health/` | Stripe payments, AWS providers, compliance, analytics, idempotency keys, integrations, Prometheus `CustomMetrics`, `StreamingService`, WebSocket/i18n/async/tracing config, health indicators |

## Conventions

- **Backend**: Lombok `@Data`/`@Builder`; MapStruct for DTO↔entity; services are `@Transactional`; controllers thin and delegate to application services.
- **Frontend**: functional components + hooks; React Query for server state; React Hook Form + Zod for forms; MUI `sx`/`styled`. One folder per domain entity under `src/pages/`.
- **Commit messages**: Conventional Commits (e.g. `feat:`, `fix:`, `test:`) — by convention only; no commitlint hook enforces it. Feature branches named `feature/<topic>`.
- **Add new entities**: follow the existing `Departement`/`Filiere` pattern end-to-end (entity → repository extending `SoftDeleteRepository` → service `@Transactional` → mapper → controller `@PreAuthorize` → Flyway migration → frontend page + React Query hook). See `docs/DEVELOPER_HANDBOOK.md`.

## Runtime / env

- `.env.production.example` lists production vars; `docker-compose.yml` reads from `.env` for dev (DB_USERNAME, DB_PASSWORD, JWT_SECRET, mail config). Copy/create `.env` before `docker compose up`. Local Spring Boot dev needs these set in the environment too (or Spring will use compose-provided defaults).
- DB backups/restores: `scripts/backup-db.sh`, `scripts/restore-db.sh`. Deploy: `scripts/deploy.sh`.
- Health check endpoint: `GET /api/health/liveness` (used by compose healthcheck). Actuator at `GET /api/actuator/health`.

## Docs (read the relevant one before making non-trivial changes)

| File | Covers |
|---|---|
| `CLAUDE.md` | Full layered architecture, layer rules, entity hierarchy, technical decisions |
| `docs/ARCHITECTURE_BOOK.md` | Diagrams, entity relationships, security, caching, deployment |
| `docs/DEVELOPER_HANDBOOK.md` | Setup, conventions, adding entities, testing, Git workflow |
| `docs/API_BOOK.md` | API reference |
| `docs/DEPLOYMENT_GUIDE.md` | Docker, Kubernetes, Terraform |
| `docs/SECURITY_GUIDE.md` | Security model, audit, compliance |
