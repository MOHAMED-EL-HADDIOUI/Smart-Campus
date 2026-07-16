# AGENTS.md

High-signal guidance for OpenCode sessions working in this repo. Read `CLAUDE.md` for the full architecture overview and `docs/` for deep dives; this file covers only what an agent would likely get wrong without it.

## Toolchain (verified from config)

- **Backend**: Java 21, Spring Boot 3.3.3, Maven (`./mvnw`). PostgreSQL 16, Flyway migrations (67 files in `backend/src/main/resources/db/migration/`), Caffeine cache, JJWT 0.12.6, MapStruct 1.6.3, Lombok.
- **Frontend**: React 18, TypeScript, Vite, MUI v5, React Router 6. Node 20+.
- **Docker**: `docker compose up -d` starts postgres + pgadmin + backend + frontend + nginx. Frontend has **no host port** — nginx (`:80`/`:443`) is the only entry point; reach the app at http://localhost, the API at http://localhost:8080/api.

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
- **No frontend lint/build/typecheck step in CI** (`ci.yml` only runs `npm run test`). If you add frontend code, run `npm run build` locally before pushing — CI will not catch type errors.
- **Backend tests run on two different engines depending on where you are:**
  - Local `@SpringBootTest` uses **H2 in-memory** via `backend/src/test/resources/application-test.properties`, with **Flyway disabled** (`spring.flyway.enabled=false`) and `ddl-auto=create-drop`. Schema comes from JPA annotations, not migrations — a migration can be wrong and tests will still pass.
  - CI runs `./mvnw test -B` against a **real PostgreSQL 16** service (`smartcampus_test` DB). PostgreSQL-only column types/constraints are caught in CI, not locally. Run `docker compose up -d postgres` or use the prod compose if you need local Postgres parity.
- **CI does NOT run `./mvnw verify`** — the JaCoCo coverage gate is only enforced if you run `./mvnw verify` locally. Pushing without it can fail a later `verify` even though CI was green.
- **OWASP dependency scan runs only on pull requests**, not on push.

## Architecture essentials (not obvious from filenames)

Clean Architecture, dependencies point **inward** toward `backend/src/main/java/fr/smartcampus/domain`:

```
presentation → application → domain
infrastructure → domain
shared        → domain
domain        → (nothing)
```

- **Domain entities** (`domain/entity/`) are the source of truth for schema, not Flyway. JPA `ddl-auto` is likely `validate`/`update` in dev.
- **SINGLE_TABLE inheritance** for `Enseignant` → `EnseignantPermanent` / `EnseignantVacataire`. Don't add a new teacher subtype without a discriminator value.
- **All entities** extend `BaseEntity` (createdAt, updatedAt, deleted, version). Soft delete via `deleted` flag + `TenantFilter` (row-level multi-tenancy via `tenant_id`); `@Version` for optimistic locking. Never hard-delete an entity that extends `BaseEntity` — set `deleted = true`.
- **Mappers** are MapStruct interfaces; Lombok + MapStruct annotation processors are wired in `pom.xml` via `lombok-mapstruct-binding`. Generated mapper impls land under `target/generated-sources/annotations` — if a mapper "disappears", run `./mvnw clean compile`.
- **REST** endpoints under `/api/`. Pagination uses `PaginatedResponse<T>`. Validation via `@Valid`; exceptions via `ResourceNotFoundException` / `BadRequestException` handled by a global `@RestControllerAdvice`.
- **Security**: JWT (stateless, BCrypt 10 rounds), `@PreAuthorize` on controllers. WebSocket uses STOMP + SockJS fallback.

## Key infrastructure packages

| Path (under `backend/.../infrastructure/`) | Purpose |
|---|---|
| `security/` | `JwtTokenProvider`, `JwtAuthenticationFilter`, `SecurityConfig`, `UserDetailsServiceImpl` |
| `persistence/repository/` | Spring Data JPA + `SoftDeleteRepository` base |
| `audit/` | AOP `AuditAspect` for entity change tracking |
| `cache/` | Caffeine config (30min TTL, 100 entries/cache) |
| `config/` | `WebSocketConfig`, `CorsConfig`, i18n |
| `ai/` | AI gateway, search intelligence |

## Conventions

- **Backend**: Lombok `@Data`/`@Builder`; MapStruct for DTO↔entity; services are `@Transactional`; controllers thin and delegate to application services.
- **Frontend**: functional components + hooks; React Query for server state; React Hook Form + Zod for forms; MUI `sx`/`styled`. One folder per domain entity under `src/pages/`.
- **Commit messages**: Conventional Commits (e.g. `feat:`, `fix:`, `test:`) — by convention only; no commitlint hook enforces it. Feature branches named `feature/<topic>`.
- **Add new entities**: follow the existing `Departement`/`Filiere` pattern end-to-end (entity → repository extending `SoftDeleteRepository` → service `@Transactional` → mapper → controller `@PreAuthorize` → Flyway migration → frontend page + React Query hook). See `docs/DEVELOPER_HANDBOOK.md`.

## Runtime / env

- `.env.example` lists required vars: `DB_USERNAME`, `DB_PASSWORD`, `JWT_SECRET`, mail config, `UPLOAD_DIR`. Copy to `.env` before `docker compose up`. Local Spring Boot dev needs these set in the environment too (or Spring will use compose-provided defaults).
- DB backups/restores: `scripts/backup-db.sh`, `scripts/restore-db.sh`. Deploy: `scripts/deploy.sh`.
- Health check endpoint: `GET /api/actuator/health` (used by compose healthcheck).

## Docs (read the relevant one before making non-trivial changes)

| File | Covers |
|---|---|
| `CLAUDE.md` | Full layered architecture, layer rules, entity hierarchy, technical decisions |
| `docs/ARCHITECTURE_BOOK.md` | Diagrams, entity relationships, security, caching, deployment |
| `docs/DEVELOPER_HANDBOOK.md` | Setup, conventions, adding entities, testing, Git workflow |
| `docs/API_BOOK.md` | API reference |
| `docs/DEPLOYMENT_GUIDE.md` | Docker, Kubernetes, Terraform |
| `docs/SECURITY_GUIDE.md` | Security model, audit, compliance |
