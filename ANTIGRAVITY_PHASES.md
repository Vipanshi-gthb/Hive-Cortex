# ANTIGRAVITY_PHASES.md: Phase-Based Implementation Plan

Generated from `ANTIGRAVITY_PROMPTS.md` (50 numbered implementation prompts + 7 debugging prompts). This is a **restructuring** only: every operative line of every original prompt is carried over verbatim into exactly one phase. No feature, architecture, API, database, security, validation, testing or acceptance requirement was added, removed or reinterpreted. The only additions are the workflow rules you specified (execution rules, never-commit, stop-and-wait), the labelled commit-related adaptation in Phase 01, and the reviewer notes. The original file and `prompt.txt` were not modified.

> **Project name note.** The source file names the project *Project Intelligence Platform* and never mentions HIVE or CORTEX. No rebranding was applied here. See flag F1 in the Conversion Summary.

## How to use this file

1. Pick the next phase in order. Do not skip phases (Phase 16 and Phase 21 are the only deliberately optional/stretch ones, see the index).
2. Copy the whole fenced block under **Antigravity implementation instructions** and paste it into Antigravity. Each block is self-contained: execution rules, all implementation requirements of its parts, **Testing and verification**, **Acceptance criteria**, **Final report** and the **Commit checkpoint**.
3. Antigravity implements the parts in order, tests, reports honestly, then **stops**. It never commits and never starts the next phase.
4. You review the changes, run your own checks, then **commit manually** using the suggested message.
5. If a phase fails, stop and use the matching prompt from the **Debugging Prompts** section, fix, re-verify, commit, and only then continue.
6. The *Reviewer notes* under each phase are for you, not for Antigravity. They record choices the source leaves open and discrepancies found during conversion.

### Commit rule (adapted from `prompt.txt`)

Your `prompt.txt` rule is: *do not commit with the prompt number, only the text, and allow me to commit after every prompt.* In the phase workflow this becomes:

- Antigravity **never** commits (the execution rules and the commit checkpoint in every block say so).
- You commit manually after each successfully completed **phase**.
- Commit messages use only the phase's descriptive title, with no `PHASE XX` and no `PROMPT NNN` prefix. Example: `Role-Based Authorization and Frontend Auth`, not `PHASE 04: ...`.
- The original file's line about committing as `PROMPT 012: Task CRUD APIs` is superseded by this rule.

### Phase index

| Phase | Name | Original prompts | Status | Suggested commit message |
|---|---|---|---|---|
| 01 | Repository and Project Scaffolding | 001-003 | Required | `Repository and Project Scaffolding` |
| 02 | Database Connection, Frontend-Backend Wiring, and API Error Handling | 004-006 | Required | `Database Connection, Frontend-Backend Wiring, and API Error Handling` |
| 03 | User Model, JWT Security, and Auth Endpoints | 007-009 | Required | `User Model, JWT Security, and Auth Endpoints` |
| 04 | Role-Based Authorization and Frontend Auth | 010-011 | Required | `Role-Based Authorization and Frontend Auth` |
| 05 | Core Project, Task, Sprint, and Milestone APIs | 012-013 | Required | `Core Project, Task, Sprint, and Milestone APIs` |
| 06 | Comments and Project Management Frontend | 014-015 | Required | `Comments and Project Management Frontend` |
| 07 | Kanban Board and Task Search/Filter | 016-017 | Required | `Kanban Board and Task Search and Filter` |
| 08 | Task Dependencies and Dependency Graph Data | 018-019 | Required | `Task Dependencies and Dependency Graph Data` |
| 09 | Dashboard Metrics and Health Score | 020-021 | Required | `Dashboard Metrics and Health Score` |
| 10 | Workload Analysis and Frontend Dashboard | 022-023 | Required | `Workload Analysis and Frontend Dashboard` |
| 11 | Gemini Integration and AI Plan Generation | 024-025 | Required | `Gemini Integration and AI Plan Generation` |
| 12 | AI Project Builder Review and Approval Workflow | 026 | Required | `AI Project Builder Review and Approval Workflow` |
| 13 | AI Risk Detection and Explanation Layer | 027 | Required | `AI Risk Detection and Explanation Layer` |
| 14 | Root Cause Investigation and Scope Creep Detection | 028-029 | Required | `Root Cause Investigation and Scope Creep Detection` |
| 15 | Dependency Graph Frontend | 030 | Required | `Dependency Graph Frontend` |
| 16 | Critical Path Calculation (Optional) | 031 | OPTIONAL | `Critical Path Calculation` |
| 17 | Risk Radar Visualization | 032 | Required | `Risk Radar Visualization` |
| 18 | Document Upload, Text Extraction, and Chunking | 033-034 | Required | `Document Upload, Text Extraction, and Chunking` |
| 19 | Embeddings, RAG Query, and Project Brain Chat | 035-037 | Required | `Embeddings, RAG Query, and Project Brain Chat` |
| 20 | Meeting Transcript Extraction and Change Review | 038-039 | Required | `Meeting Transcript Extraction and Change Review` |
| 21 | What-If Simulation (Stretch) | 040-041 | STRETCH | `What-If Simulation` |
| 22 | Retrospective Report Generation and UI | 042-043 | Required | `Retrospective Report Generation and UI` |
| 23 | Loading, Empty, Error States and Responsive Accessibility Pass | 044-045 | Required | `Loading, Empty, Error States and Responsive Accessibility Pass` |
| 24 | Backend Unit and Integration Test Suite | 046 | Required | `Backend Unit and Integration Test Suite` |
| 25 | Manual End-to-End Verification | 047 | Required | `Manual End-to-End Verification` |
| 26 | Production Configuration | 048 | Required | `Production Configuration` |
| 27 | Production Deployment | 049 | Required | `Production Deployment` |
| 28 | README, Screenshots, and Demo Prep | 050 | Required | `README, Screenshots, and Demo Prep` |

---

### PHASE 01 — Repository and Project Scaffolding

**Objective:** A clean Git monorepo (`backend/`, `frontend/`, `.gitignore`, README placeholder), a running React (Vite) + Tailwind CSS + React Router frontend, and a running layered Spring Boot backend exposing `GET /api/v1/health`.

**Original prompts covered:** 001 Initialize Repository; 002 Initialize React Frontend; 003 Initialize Spring Boot Backend

**Prerequisites:** None (first phase). `ARCHITECTURE.md` (referenced from Prompt 003 onward) must be available to Antigravity in the repository or workspace.

**Suggested commit message:** `Repository and Project Scaffolding`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 001 requires an *initial commit* and a post-commit clean-tree check. Because Antigravity must never commit, the block adds a clearly marked workflow adaptation: Antigravity runs `git init`, creates the files and verifies `.env` ignoring with `git check-ignore`; **you** make the initial commit at this checkpoint. Since Prompts 002–003 are in the same phase, that first commit will contain all three prompts' output.
- Prompt 003 lists Spring Security as a dependency but says no security configuration exists yet and expects `GET /api/v1/health` to return 200. Spring Security's default auto-configuration normally protects every endpoint; the source does not say how to reconcile this. The block's general rule (least invasive resolution, reported under assumptions/deviations) applies. Check what Antigravity did and confirm it is superseded in Phases 03–04.
- Prompt 003 says security configuration 'comes in Prompt 007'; in the source it actually arrives in Prompt 008 (Prompt 007 is the User entity). Preserved as written; flagged only.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 01 - Repository and Project Scaffolding
Objective: A clean Git monorepo (`backend/`, `frontend/`, `.gitignore`, README placeholder), a running React (Vite) + Tailwind CSS + React Router frontend, and a running layered Spring Boot backend exposing `GET /api/v1/health`.
Prerequisites: None (first phase). `ARCHITECTURE.md` (referenced from Prompt 003 onward) must be available to Antigravity in the repository or workspace.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 3: PROMPT 001 - Initialize Repository ---
**Context:** This is a brand-new repository for a personal full-stack project called Project Intelligence Platform.
**Objective:** Initialize a Git repository with a clean base structure for a two-app monorepo (`backend/`, `frontend/`), a root `.gitignore`, and a root `README.md` placeholder.
**Existing Architecture:** None yet — this is the first prompt.
**Requirements:** Create `backend/` and `frontend/` directories (empty for now), a root `.gitignore` covering common Node/Java/IDE artifacts and `.env` files, and an initial commit.
**Technical Requirements:** Git, standard `.gitignore` conventions for Node + Java + IntelliJ/VSCode.
**Files/Modules:** Root-level `.gitignore`, `README.md`, `backend/.gitkeep`, `frontend/.gitkeep`.
**Validation/Error Handling:** N/A.
**Security:** Ensure `.env` and `.env.local` patterns are in `.gitignore` from the very first commit.

WORKFLOW ADAPTATION (takes precedence over ALL commit wording for Prompt 001, including its Testing, Acceptance Criteria and Final Report lines below): do NOT run `git commit`. Run `git init` and create the files. Verify `.env`/`.env.local` ignoring with `git check-ignore -v` against a test file and show `git status` (expected: only the intended new files, uncommitted). The initial commit, the clean-tree-after-commit confirmation and the initial commit hash are handled by ME at this phase's commit checkpoint; because Parts 2 and 3 belong to the same phase, my first commit will contain the output of Prompts 001-003.

--- PART 2 of 3: PROMPT 002 - Initialize React Frontend ---
**Context:** `backend/` and `frontend/` directories exist and are empty except for `.gitkeep`.
**Objective:** Scaffold a React application (Vite) inside `frontend/` with Tailwind CSS and React Router configured.
**Existing Architecture:** Empty frontend directory.
**Requirements:** Vite + React project; Tailwind CSS installed and configured (base styles working); React Router installed with a placeholder route (`/`) rendering a simple "Project Intelligence Platform" heading; basic folder structure: `src/{pages,components,hooks,api,context}`.
**Technical Requirements:** React (latest stable), Vite, Tailwind CSS, React Router (latest stable) — confirm current installation/config steps against each library's current official docs rather than assuming a remembered config shape, since setup steps do change between versions.
**Files/Modules:** Everything under `frontend/` following Vite's standard scaffold plus the folder structure above.
**Validation/Error Handling:** N/A at this stage.
**Security:** No secrets needed yet.

--- PART 3 of 3: PROMPT 003 - Initialize Spring Boot Backend ---
**Context:** Frontend is scaffolded and running. Backend directory is still empty.
**Objective:** Scaffold a Spring Boot application inside `backend/` with the layered package structure defined in `ARCHITECTURE.md` §3.
**Existing Architecture:** Reference `ARCHITECTURE.md` §3 (Backend Architecture) for the package layout: `controller`, `service`, `repository`, `entity`, `dto`, `ai`, `config`, `exception`.
**Requirements:** Spring Boot project (Maven), dependencies: Spring Web, Spring Data JPA, Spring Security, PostgreSQL driver, Validation. Empty package structure created per the architecture doc. A `/api/v1/health` GET endpoint returning a simple JSON status.
**Technical Requirements:** Java 17+, Spring Boot (latest stable at implementation time — confirm current version against Spring Initializr rather than assuming).
**Files/Modules:** `backend/src/main/java/.../{controller,service,repository,entity,dto,ai,config,exception}`, `HealthController`, `application.yml`/`application.properties` placeholder (no real DB credentials yet).
**API Requirements:** `GET /api/v1/health` → `{ "status": "UP" }`.
**Validation/Error Handling:** N/A yet.
**Security:** No security config yet — this comes in Prompt 007. Do not hardcode any secrets.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 001 - Initialize Repository]
**Testing:** Confirm `git status` shows a clean tree after commit; confirm a test `.env` file is correctly ignored.

[PROMPT 002 - Initialize React Frontend]
**Testing:** `npm run dev` starts without errors; Tailwind utility classes visibly apply on the placeholder page.

[PROMPT 003 - Initialize Spring Boot Backend]
**Testing:** `./mvnw spring-boot:run` starts successfully; `GET /api/v1/health` returns 200 via Postman/curl.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 001 - Initialize Repository]
**Acceptance Criteria:** Repository exists with the correct structure and an initial commit; `.env` files are provably ignored.

[PROMPT 002 - Initialize React Frontend]
**Acceptance Criteria:** Frontend runs locally, shows a styled placeholder page, routing is wired.

[PROMPT 003 - Initialize Spring Boot Backend]
**Acceptance Criteria:** Backend runs locally and the health endpoint responds correctly.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 001 - Initialize Repository]
**Final Report:** List files created, confirm `.gitignore` coverage, confirm initial commit hash.

[PROMPT 002 - Initialize React Frontend]
**Final Report:** Files created, dependencies added, confirmation Tailwind is applying styles, how to run (`npm run dev`).

[PROMPT 003 - Initialize Spring Boot Backend]
**Final Report:** Files created, dependencies added, confirmation the health endpoint works, how to run.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Repository and Project Scaffolding
````

---

### PHASE 02 — Database Connection, Frontend-Backend Wiring, and API Error Handling

**Objective:** The backend connects to PostgreSQL (pgvector enabled) purely through environment variables, the frontend shows live data from the backend health endpoint over correctly scoped CORS, and every API error follows one consistent JSON envelope via centralized exception handling.

**Original prompts covered:** 004 Configure PostgreSQL; 005 Establish Frontend ↔ Backend Communication; 006 API Conventions & Global Error Handling

**Prerequisites:** Phase 01 implemented, verified and committed. A PostgreSQL database (local or hosted) that you can connect to and enable the `vector` extension on, with `DATABASE_URL`, `DATABASE_USERNAME` and `DATABASE_PASSWORD` available as environment variables.

**Suggested commit message:** `Database Connection, Frontend-Backend Wiring, and API Error Handling`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 004: if the pgvector extension cannot be enabled safely from the app, the source asks for the manual step to be documented. You may have to run `CREATE EXTENSION IF NOT EXISTS vector;` yourself.
- Prompt 006's temporary test endpoint must be removed after verification (or noted for removal). No later prompt schedules a final sweep for leftover temporary endpoints; see the conversion summary.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 02 - Database Connection, Frontend-Backend Wiring, and API Error Handling
Objective: The backend connects to PostgreSQL (pgvector enabled) purely through environment variables, the frontend shows live data from the backend health endpoint over correctly scoped CORS, and every API error follows one consistent JSON envelope via centralized exception handling.
Prerequisites: Phase 01 implemented, verified and committed. A PostgreSQL database (local or hosted) that you can connect to and enable the `vector` extension on, with `DATABASE_URL`, `DATABASE_USERNAME` and `DATABASE_PASSWORD` available as environment variables.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 3: PROMPT 004 - Configure PostgreSQL ---
**Context:** Backend runs but has no database connection configured.
**Objective:** Connect the Spring Boot backend to a local (or hosted) PostgreSQL database, with the `pgvector` extension enabled, using environment-variable-driven configuration.
**Existing Architecture:** `ARCHITECTURE.md` §4 (Database Architecture).
**Requirements:** Externalize DB connection settings via environment variables (`DATABASE_URL`, `DATABASE_USERNAME`, `DATABASE_PASSWORD`); confirm the app connects on startup; enable `CREATE EXTENSION IF NOT EXISTS vector;` on the target database (document the manual step if it cannot be automated safely).
**Technical Requirements:** Spring Data JPA datasource configuration via environment variables (not hardcoded), `.env.example` added at repo root documenting required variables without real values.
**Files/Modules:** `application.yml`/`.properties` updated to read from environment variables, `.env.example`.
**Database Requirements:** Confirm `pgvector` extension is enabled and visible via `\dx` in `psql`.
**Validation/Error Handling:** App should fail fast with a clear error if DB connection variables are missing/invalid, not a cryptic stack trace.
**Security:** No DB credentials committed to Git, ever. Confirm `.env` is gitignored (from Prompt 001).

--- PART 2 of 3: PROMPT 005 - Establish Frontend ↔ Backend Communication ---
**Context:** Both apps run independently; frontend has not yet called the backend health endpoint.
**Objective:** Wire the frontend to call the backend's `/api/v1/health` endpoint and display the result, with CORS correctly configured.
**Existing Architecture:** `ARCHITECTURE.md` §3 and §12.1 for environment variables.
**Requirements:** Backend CORS config allowing the frontend's local origin; frontend API client module (`src/api/`) with a base URL read from `VITE_API_BASE_URL`; a page component calling the health endpoint on load and rendering the status.
**Technical Requirements:** Spring Security/Web CORS configuration (even before full Spring Security is configured, a permissive-but-scoped CORS filter for local dev is acceptable here); `fetch` or a lightweight HTTP client on the frontend.
**Files/Modules:** Backend `config/CorsConfig` (or equivalent), frontend `src/api/client.js` (or `.ts`), the placeholder page updated.
**API Requirements:** Reuses `GET /api/v1/health`.
**Validation/Error Handling:** Frontend should show a clear error state if the backend is unreachable, not a blank page.
**Security:** CORS should be scoped to the known frontend origin(s), not `*`, even in dev.

--- PART 3 of 3: PROMPT 006 - API Conventions & Global Error Handling ---
**Context:** Basic connectivity works; no consistent API contract or error handling exists yet.
**Objective:** Establish a consistent JSON response envelope and centralized exception handling for the backend, per `ARCHITECTURE.md` §9.
**Existing Architecture:** `ARCHITECTURE.md` §9 (Error Handling).
**Requirements:** A `@ControllerAdvice` global exception handler mapping validation errors (400), not-found (404), conflict (409), and unhandled (500) to a consistent JSON shape (`{ "error": { "code", "message", "details" } }`); a couple of custom exception types (e.g., `ResourceNotFoundException`, `BusinessRuleViolationException`) to start the pattern.
**Technical Requirements:** Spring's `@ControllerAdvice`/`@ExceptionHandler`.
**Files/Modules:** `exception/GlobalExceptionHandler`, `exception/ResourceNotFoundException`, `exception/BusinessRuleViolationException`.
**Validation/Error Handling:** This prompt *is* the error-handling infrastructure — verify it triggers correctly for a deliberately-thrown test exception.
**Security:** Ensure error responses never leak stack traces or internal details in their message body.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 004 - Configure PostgreSQL]
**Testing:** Start the backend with valid env vars and confirm successful DB connection in logs; confirm `pgvector` extension is enabled.

[PROMPT 005 - Establish Frontend ↔ Backend Communication]
**Testing:** Load the frontend, confirm the health status renders from a real backend call (verify via browser network tab, not just visually).

[PROMPT 006 - API Conventions & Global Error Handling]
**Testing:** Add a temporary test endpoint that throws each exception type; confirm correct status codes and consistent JSON shape; remove the temporary endpoint after verifying (or note it for removal).

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 004 - Configure PostgreSQL]
**Acceptance Criteria:** Backend connects to Postgres using only environment variables; pgvector is enabled on the target database.

[PROMPT 005 - Establish Frontend ↔ Backend Communication]
**Acceptance Criteria:** Frontend successfully displays live backend data; CORS is correctly scoped.

[PROMPT 006 - API Conventions & Global Error Handling]
**Acceptance Criteria:** All error responses across the API follow one consistent shape and correct HTTP status codes.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 004 - Configure PostgreSQL]
**Final Report:** Config files touched, env vars required, confirmation of successful connection, manual pgvector-enable step if applicable.

[PROMPT 005 - Establish Frontend ↔ Backend Communication]
**Final Report:** Files touched, confirmation of successful cross-origin call, any CORS gotchas encountered.

[PROMPT 006 - API Conventions & Global Error Handling]
**Final Report:** Files created, exception types defined, confirmation of tested status codes.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Database Connection, Frontend-Backend Wiring, and API Error Handling
````

---

### PHASE 03 — User Model, JWT Security, and Auth Endpoints

**Objective:** A `users` table and `User`/`Role` model delivered by migration, a stateless Spring Security + JWT foundation, and working `register`/`login` endpoints for all three roles.

**Original prompts covered:** 007 User Entity & Role Enum; 008 Spring Security Base Configuration & JWT Utility; 009 Registration & Login Endpoints

**Prerequisites:** Phase 02 implemented, verified and committed. A `JWT_SECRET` value set in your local environment (Prompt 008; optional `JWT_EXPIRATION_MS`).

**Suggested commit message:** `User Model, JWT Security, and Auth Endpoints`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 009 deliberately leaves one choice to the implementer (return a token on registration, or require a separate login) as long as it is consistent and documented. Preserved as-is.
- Between Prompt 008 (filter chain added) and Prompt 010 (authentication enforced everywhere) the source does not state which routes are open. The general rule applies; check what Antigravity chose.
- Prompt 008 allows a *temporary debug endpoint* for token testing; no later prompt explicitly schedules its removal. See the conversion summary.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 03 - User Model, JWT Security, and Auth Endpoints
Objective: A `users` table and `User`/`Role` model delivered by migration, a stateless Spring Security + JWT foundation, and working `register`/`login` endpoints for all three roles.
Prerequisites: Phase 02 implemented, verified and committed. A `JWT_SECRET` value set in your local environment (Prompt 008; optional `JWT_EXPIRATION_MS`).

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 3: PROMPT 007 - User Entity & Role Enum ---
**Context:** Foundation, DB connection, and error handling are in place. No domain entities exist yet.
**Objective:** Create the `User` JPA entity and `Role` enum (`PROJECT_MANAGER`, `DEVELOPER`, `STAKEHOLDER`) with a migration.
**Existing Architecture:** `ARCHITECTURE.md` §4.2 `users` table schema.
**Requirements:** `User` entity matching the schema (id, email, password_hash, full_name, role, created_at); a migration tool (Flyway recommended) configured and the first migration script creating the `users` table.
**Technical Requirements:** JPA/Hibernate annotations, Flyway (or Liquibase) migration setup — confirm current Flyway/Spring Boot integration steps against official docs.
**Files/Modules:** `entity/User`, `entity/Role` (enum), `repository/UserRepository`, `db/migration/V1__create_users_table.sql` (or equivalent).
**Database Requirements:** `users` table per schema, unique constraint on `email`.
**Validation/Error Handling:** N/A yet (no endpoints exposed).
**Security:** Do not store plaintext passwords — the column is `password_hash` even though hashing logic arrives in Prompt 009.

--- PART 2 of 3: PROMPT 008 - Spring Security Base Configuration & JWT Utility ---
**Context:** `User` entity exists. No security configuration exists yet — all endpoints are currently unauthenticated.
**Objective:** Add Spring Security with a stateless JWT-based configuration skeleton (filter chain, JWT provider/utility for signing and validating tokens), without yet wiring login/register endpoints.
**Existing Architecture:** `ARCHITECTURE.md` §6 (Authentication & RBAC Architecture).
**Requirements:** `SecurityFilterChain` bean configured for stateless sessions; a `JwtService`/`JwtProvider` capable of generating and validating tokens containing user id + role + expiry; a `JwtAuthenticationFilter` that (for now) can be tested with a manually-generated token.
**Technical Requirements:** Spring Security (current stable), `jjwt` or an equivalent JWT library — confirm current API surface against official docs since JWT library APIs have changed across major versions.
**Files/Modules:** `config/SecurityConfig`, `config/JwtService` (or `security/` sub-package), `config/JwtAuthenticationFilter`.
**Validation/Error Handling:** Invalid/expired tokens should be rejected cleanly (401), not throw unhandled exceptions.
**Security:** JWT secret sourced from environment variable (`JWT_SECRET`), never hardcoded; reasonable default expiry (`JWT_EXPIRATION_MS`).

--- PART 3 of 3: PROMPT 009 - Registration & Login Endpoints ---
**Context:** JWT infrastructure exists but is not yet connected to real user registration/login.
**Objective:** Implement `/api/v1/auth/register` and `/api/v1/auth/login`.
**Existing Architecture:** `ARCHITECTURE.md` §6.
**Requirements:** Registration: validate input (email format, password strength minimum, required fields), hash password with BCrypt, persist user with chosen role, return success (not a token — require login afterward, or return a token immediately, your choice, but be consistent and document it). Login: validate credentials, issue JWT on success, return 401 on failure without revealing whether the email or password was wrong specifically.
**Technical Requirements:** Spring Security's `PasswordEncoder` (BCrypt), Bean Validation on request DTOs.
**Files/Modules:** `controller/AuthController`, `service/AuthService`, `dto/RegisterRequest`, `dto/LoginRequest`, `dto/AuthResponse`.
**API Requirements:** `POST /api/v1/auth/register`, `POST /api/v1/auth/login`.
**Database Requirements:** Reuses `users` table.
**Validation/Error Handling:** Duplicate email → 409; invalid credentials → 401 with a generic message; validation errors → 400 with field details.
**Security:** Passwords never logged or returned in any response; generic error messaging on login failure to avoid user enumeration.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 007 - User Entity & Role Enum]
**Testing:** Run the migration against the dev database; confirm the `users` table exists with correct columns/types/constraints via `psql`.

[PROMPT 008 - Spring Security Base Configuration & JWT Utility]
**Testing:** Write a small test (or temporary debug endpoint) that generates a token for a fake user id/role and confirms the filter successfully authenticates a request carrying that token.

[PROMPT 009 - Registration & Login Endpoints]
**Testing:** Register three users (one per role) via Postman; log in as each; confirm JWTs are returned and decode correctly (role/id present).

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 007 - User Entity & Role Enum]
**Acceptance Criteria:** Migration runs cleanly on an empty database and produces the correct schema.

[PROMPT 008 - Spring Security Base Configuration & JWT Utility]
**Acceptance Criteria:** Token generation and validation work correctly in isolation, before real login/register exist.

[PROMPT 009 - Registration & Login Endpoints]
**Acceptance Criteria:** All three roles can register and log in successfully; duplicate email registration is rejected.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 007 - User Entity & Role Enum]
**Final Report:** Files created, migration applied, schema confirmed via inspection.

[PROMPT 008 - Spring Security Base Configuration & JWT Utility]
**Final Report:** Files created, confirmation of token generation/validation test, env vars required.

[PROMPT 009 - Registration & Login Endpoints]
**Final Report:** Files created, endpoints added, confirmation of test users created, sample request/response shapes documented for future reference.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): User Model, JWT Security, and Auth Endpoints
````

---

### PHASE 04 — Role-Based Authorization and Frontend Auth

**Objective:** Authentication enforced on every non-public endpoint and role-based method security verified server-side for all three roles (the app's core authorization boundary), plus the frontend login/register flow, auth state, protected routes and role-aware navigation.

**Original prompts covered:** 010 Protected Routes & Role-Based Authorization (Backend); 011 Frontend Auth State, Login/Register Pages, Protected Routes

**Prerequisites:** Phase 03 implemented, verified and committed.

**Suggested commit message:** `Role-Based Authorization and Frontend Auth`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 010 states the authorization boundary is 'not optional polish'; its three-role Postman verification is the key gate of this phase.
- Prompt 010's PROJECT_MANAGER-only test endpoint may be 'removable or repurposed later'; preserved as written.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 04 - Role-Based Authorization and Frontend Auth
Objective: Authentication enforced on every non-public endpoint and role-based method security verified server-side for all three roles (the app's core authorization boundary), plus the frontend login/register flow, auth state, protected routes and role-aware navigation.
Prerequisites: Phase 03 implemented, verified and committed.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 2: PROMPT 010 - Protected Routes & Role-Based Authorization (Backend) ---
**Context:** Login/registration work and issue valid JWTs. No endpoint currently enforces authentication or role checks.
**Objective:** Enforce authentication on all non-auth endpoints and add role-based method-level authorization, verified with a deliberately role-restricted test endpoint.
**Existing Architecture:** `ARCHITECTURE.md` §6.
**Requirements:** All endpoints except `/api/v1/auth/**` and `/api/v1/health` require a valid JWT; add `@EnableMethodSecurity` and a temporary test endpoint restricted to `PROJECT_MANAGER` only via `@PreAuthorize`.
**Technical Requirements:** Spring Security method security.
**Files/Modules:** `config/SecurityConfig` updated, a temporary test controller/endpoint for verification (removable or repurposed later).
**Validation/Error Handling:** Missing/invalid token → 401; valid token but wrong role → 403.
**Security:** This is the core authorization boundary for the entire app — test thoroughly, this is not optional polish.

--- PART 2 of 2: PROMPT 011 - Frontend Auth State, Login/Register Pages, Protected Routes ---
**Context:** Backend auth is fully functional and tested. Frontend has no auth UI yet.
**Objective:** Build frontend registration/login pages, an auth context/store, token storage/attachment, and a protected-route wrapper with role-aware navigation.
**Existing Architecture:** `ARCHITECTURE.md` §2 (Frontend Architecture), §6.
**Requirements:** Login and Register pages/forms with validation and error display; an auth context/provider storing the current user + token + role; an API client interceptor attaching the JWT to outgoing requests; a `ProtectedRoute` component redirecting unauthenticated users to login; role-conditional navigation items (e.g., hide PM-only links from DEVELOPER/STAKEHOLDER).
**Technical Requirements:** React Context (or a lightweight state library if already in use), React Router route guarding.
**Files/Modules:** `src/pages/Login`, `src/pages/Register`, `src/context/AuthContext`, `src/components/ProtectedRoute`, `src/api/client.js` updated for token attachment.
**UI Requirements:** Clear validation error messages, loading state on submit, redirect-after-login behavior.
**Validation/Error Handling:** Display backend validation/auth errors clearly (e.g., "Invalid credentials", field-level registration errors).
**Security:** Remember this is a UX convenience layer only — the backend (Prompt 010) is the real authorization boundary. Document the token storage choice (cookie vs localStorage) and its trade-off.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 010 - Protected Routes & Role-Based Authorization (Backend)]
**Testing:** Using Postman with tokens for each of the three roles, confirm: unauthenticated requests to protected endpoints return 401; a DEVELOPER or STAKEHOLDER token calling the PROJECT_MANAGER-only test endpoint returns 403; a PROJECT_MANAGER token succeeds.

[PROMPT 011 - Frontend Auth State, Login/Register Pages, Protected Routes]
**Testing:** Manually register and log in as each of the three roles in the browser; confirm protected pages redirect when logged out; confirm role-gated nav items show/hide correctly.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 010 - Protected Routes & Role-Based Authorization (Backend)]
**Acceptance Criteria:** Role boundaries are provably enforced server-side via direct API calls, independent of any frontend behavior.

[PROMPT 011 - Frontend Auth State, Login/Register Pages, Protected Routes]
**Acceptance Criteria:** Full login/register flow works in the browser for all three roles with correct route protection and role-aware navigation.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 010 - Protected Routes & Role-Based Authorization (Backend)]
**Final Report:** Files changed, confirmation of the three-role authorization test results, note that this pattern will be reused (`@PreAuthorize`) throughout the rest of the backend.

[PROMPT 011 - Frontend Auth State, Login/Register Pages, Protected Routes]
**Final Report:** Files created, confirmation of manual test across three roles, token storage approach documented.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Role-Based Authorization and Frontend Auth
````

---

### PHASE 05 — Core Project, Task, Sprint, and Milestone APIs

**Objective:** `Project`, `ProjectMember`, `Epic`, `Task`, `Sprint` and `Milestone` entities with migrations, CRUD REST endpoints, validation, and membership-based authorization.

**Original prompts covered:** 012 Core Entities: Project, Team/ProjectMember, Epic; 013 Task Entity, Sprint, Milestone

**Prerequisites:** Phase 04 implemented, verified and committed.

**Suggested commit message:** `Core Project, Task, Sprint, and Milestone APIs`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 012 leaves the information-disclosure policy (403 vs 404 for non-members) to the implementer, who must document the choice. Preserved.
- Prompt 013 lists sprint/milestone endpoints only as '`.../milestones` equivalents' of the task/sprint routes; exact routes and the sprint/milestone update/delete shapes are not spelled out in the source. Preserved; the general rule applies.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 05 - Core Project, Task, Sprint, and Milestone APIs
Objective: `Project`, `ProjectMember`, `Epic`, `Task`, `Sprint` and `Milestone` entities with migrations, CRUD REST endpoints, validation, and membership-based authorization.
Prerequisites: Phase 04 implemented, verified and committed.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 2: PROMPT 012 - Core Entities: Project, Team/ProjectMember, Epic ---
**Context:** Auth is fully functional end-to-end. No project-management domain entities exist yet.
**Objective:** Create `Project`, `ProjectMember`, and `Epic` entities with migrations and basic CRUD REST endpoints (Project Manager can create/manage; members can view).
**Existing Architecture:** `ARCHITECTURE.md` §4.2 schema for `projects`, `project_members`, `epics`.
**Requirements:** Entities + repositories + DTOs + migrations per schema; CRUD endpoints for projects (create/list/get/update/delete), add/remove project members, CRUD for epics scoped to a project; role authorization (creation/deletion restricted to PROJECT_MANAGER; DEVELOPER/STAKEHOLDER can read projects they're a member of).
**Technical Requirements:** JPA relationships (`@ManyToOne`/`@OneToMany` as appropriate), Flyway migrations.
**Files/Modules:** `entity/Project`, `entity/ProjectMember`, `entity/Epic`, matching repositories/DTOs/controllers/services, new migration script(s).
**API Requirements:** `GET/POST /api/v1/projects`, `GET/PUT/DELETE /api/v1/projects/{id}`, `POST/DELETE /api/v1/projects/{id}/members`, `GET/POST /api/v1/projects/{id}/epics`, `PUT/DELETE /api/v1/epics/{id}`.
**Database Requirements:** `projects`, `project_members` (unique on project_id+user_id), `epics` tables.
**Validation/Error Handling:** Non-members cannot access a project's data (403/404 depending on your information-disclosure policy — document your choice); invalid project references → 400/404.
**Security:** Authorization enforced per-endpoint, not just at the project-list level.

--- PART 2 of 2: PROMPT 013 - Task Entity, Sprint, Milestone ---
**Context:** Project/ProjectMember/Epic exist and are functional.
**Objective:** Add `Task`, `Sprint`, and `Milestone` entities with CRUD endpoints, linked to Project/Epic as designed.
**Existing Architecture:** `ARCHITECTURE.md` §4.2 schema for `tasks`, `sprints`, `milestones`.
**Requirements:** Entities/migrations per schema including status/priority enums; CRUD endpoints scoped under project (and epic, for tasks); assignment of tasks to a `ProjectMember`/user; task status and priority enums matching the schema.
**Technical Requirements:** JPA relationships, enum mapping (`@Enumerated(EnumType.STRING)` recommended for readability/migration safety).
**Files/Modules:** `entity/Task`, `entity/Sprint`, `entity/Milestone`, matching layers, new migration.
**API Requirements:** `GET/POST /api/v1/projects/{id}/tasks`, `GET/PUT/DELETE /api/v1/tasks/{id}`, `GET/POST /api/v1/projects/{id}/sprints`, `.../milestones` equivalents.
**Database Requirements:** `tasks`, `sprints`, `milestones` tables with indexes noted in `ARCHITECTURE.md` §4.2.
**Validation/Error Handling:** Assigning a task to a non-member of the project should be rejected; invalid status/priority values rejected by enum mapping/validation.
**Security:** Same membership-based authorization pattern as Prompt 012.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 012 - Core Entities: Project, Team/ProjectMember, Epic]
**Testing:** Create a project as PROJECT_MANAGER, add a DEVELOPER as a member, confirm the DEVELOPER can view but not delete the project; confirm a non-member cannot access it at all.

[PROMPT 013 - Task Entity, Sprint, Milestone]
**Testing:** Create a sprint, a milestone, and several tasks assigned to different roles' users; confirm CRUD and assignment work correctly; confirm assigning a non-member is rejected.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 012 - Core Entities: Project, Team/ProjectMember, Epic]
**Acceptance Criteria:** Full CRUD works with correct membership-based authorization.

[PROMPT 013 - Task Entity, Sprint, Milestone]
**Acceptance Criteria:** Task/Sprint/Milestone CRUD fully functional with correct relationships and validation.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 012 - Core Entities: Project, Team/ProjectMember, Epic]
**Final Report:** Files created, endpoints added, migration applied, confirmation of membership-authorization test.

[PROMPT 013 - Task Entity, Sprint, Milestone]
**Final Report:** Files created, endpoints added, migration applied, confirmation of assignment-validation test.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Core Project, Task, Sprint, and Milestone APIs
````

---

### PHASE 06 — Comments and Project Management Frontend

**Objective:** Task comments with correct delete-authorization (backend) and the frontend pages that let a user fully manage projects, epics, tasks, sprints, milestones and comments without Postman.

**Original prompts covered:** 014 Comments; 015 Frontend: Project List, Project Detail, Epic/Task Views

**Prerequisites:** Phase 05 implemented, verified and committed.

**Suggested commit message:** `Comments and Project Management Frontend`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 014 makes comment *edits optional*; they remain optional. Prompt 015 allows 'React Query (or equivalent)'; preserved.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 06 - Comments and Project Management Frontend
Objective: Task comments with correct delete-authorization (backend) and the frontend pages that let a user fully manage projects, epics, tasks, sprints, milestones and comments without Postman.
Prerequisites: Phase 05 implemented, verified and committed.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 2: PROMPT 014 - Comments ---
**Context:** Tasks exist and are fully functional.
**Objective:** Add commenting on tasks.
**Existing Architecture:** `ARCHITECTURE.md` §4.2 `comments` table.
**Requirements:** `Comment` entity/migration; CRUD (create/list/delete — edits optional) scoped to a task; only the comment author or a PROJECT_MANAGER can delete a comment.
**Technical Requirements:** Standard JPA/REST pattern established in prior prompts.
**Files/Modules:** `entity/Comment`, matching layers, migration.
**API Requirements:** `GET/POST /api/v1/tasks/{id}/comments`, `DELETE /api/v1/comments/{id}`.
**Database Requirements:** `comments` table.
**Validation/Error Handling:** Empty comment content rejected; deletion by a non-author non-PM rejected (403).
**Security:** Authorization check on delete as described above.

--- PART 2 of 2: PROMPT 015 - Frontend: Project List, Project Detail, Epic/Task Views ---
**Context:** All core backend CRUD (Project, Epic, Task, Sprint, Milestone, Comment) is complete and tested via Postman.
**Objective:** Build the frontend pages for browsing projects and viewing/editing epics, tasks, sprints, milestones, and comments.
**Existing Architecture:** `ARCHITECTURE.md` §2.
**Requirements:** Project list page (create/select project), project detail page with tabs or sections for epics/tasks/sprints/milestones, task detail view/panel with comments, forms for create/edit across all entities, loading/empty/error states throughout.
**Technical Requirements:** React Query (or equivalent) for server-state caching, React Router nested routes for project detail sub-views.
**Files/Modules:** `src/pages/Projects`, `src/pages/ProjectDetail`, `src/components/TaskDetailPanel`, `src/components/CommentList`, `src/api/projects.js`, `src/api/tasks.js`, etc.
**UI Requirements:** Responsive layout, consistent with Tailwind design tokens established so far.
**Validation/Error Handling:** Form validation mirroring backend rules; clear error messages on failed requests.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 014 - Comments]
**Testing:** Add comments as different users; confirm a DEVELOPER cannot delete another user's comment but a PROJECT_MANAGER can.

[PROMPT 015 - Frontend: Project List, Project Detail, Epic/Task Views]
**Testing:** Manual end-to-end walkthrough: create a project, add epics/tasks/sprints/milestones, add a comment, edit and delete items, confirm all persist correctly and UI reflects backend state.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 014 - Comments]
**Acceptance Criteria:** Commenting works with correct delete-authorization rules.

[PROMPT 015 - Frontend: Project List, Project Detail, Epic/Task Views]
**Acceptance Criteria:** A user can fully manage a project's structure through the UI without using Postman.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 014 - Comments]
**Final Report:** Files created, endpoint list, confirmation of delete-authorization test.

[PROMPT 015 - Frontend: Project List, Project Detail, Epic/Task Views]
**Final Report:** Files/pages created, confirmation of full manual walkthrough, known UI gaps if any.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Comments and Project Management Frontend
````

---

### PHASE 07 — Kanban Board and Task Search/Filter

**Objective:** A Kanban board with drag-and-drop status changes and rollback on failure, and combinable task search/filter on both the API and the UI.

**Original prompts covered:** 016 Kanban Board with Drag-and-Drop; 017 Search & Filter APIs and UI

**Prerequisites:** Phase 06 implemented, verified and committed.

**Suggested commit message:** `Kanban Board and Task Search and Filter`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 016 retains the source's roadmap fallback (a simple status dropdown instead of drag-and-drop 'if time-constrained'); it is not mandated here.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 07 - Kanban Board and Task Search/Filter
Objective: A Kanban board with drag-and-drop status changes and rollback on failure, and combinable task search/filter on both the API and the UI.
Prerequisites: Phase 06 implemented, verified and committed.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 2: PROMPT 016 - Kanban Board with Drag-and-Drop ---
**Context:** Project/task views exist as list/detail pages but tasks are not yet visualized as a Kanban board.
**Objective:** Build a Kanban board view for a project's tasks, grouped by status, with drag-and-drop status changes.
**Existing Architecture:** `ARCHITECTURE.md` §2, task status enum from Prompt 013.
**Requirements:** Columns per task status (TODO, IN_PROGRESS, BLOCKED, IN_REVIEW, DONE); drag-and-drop (or, per the roadmap fallback, a simple status dropdown if time-constrained) that calls the task update endpoint on drop; optimistic UI update with rollback on failure.
**Technical Requirements:** A drag-and-drop library compatible with the current React version (confirm current recommended library and API against its official docs before implementing, since drag-and-drop libraries have had breaking API changes across versions).
**Files/Modules:** `src/components/KanbanBoard`, `src/components/KanbanColumn`, `src/components/TaskCard`.
**UI Requirements:** Visual distinction by priority (e.g., color accents), assignee avatar/initials, due-date indicator.
**Validation/Error Handling:** Failed status-update calls should revert the card to its original column with an error toast.

--- PART 2 of 2: PROMPT 017 - Search & Filter APIs and UI ---
**Context:** Core CRUD and Kanban are functional.
**Objective:** Add backend filter/search endpoints for tasks (by status, assignee, priority, epic, sprint, text search on title) and a matching frontend filter bar.
**Existing Architecture:** `ARCHITECTURE.md` §4.2 (indexes on `tasks.status`, `assignee_id`, `due_date`).
**Requirements:** Backend query-parameter-driven filtering on the tasks list endpoint; frontend filter/search bar wired to it, combinable filters (e.g., status=IN_PROGRESS&assignee=X).
**Technical Requirements:** Spring Data JPA Specifications or equivalent dynamic query approach; ensure indexed columns are actually used efficiently (avoid full scans on large filter combinations, though scale is small for this project).
**Files/Modules:** Backend: updated `TaskController`/`TaskService`/repository query methods. Frontend: `src/components/TaskFilterBar`.
**API Requirements:** `GET /api/v1/projects/{id}/tasks?status=&assignee=&priority=&epic=&sprint=&q=`.
**Validation/Error Handling:** Invalid filter values (e.g., unknown enum) → 400 with a clear message.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 016 - Kanban Board with Drag-and-Drop]
**Testing:** Drag several tasks across columns, confirm persistence on reload; simulate a failed request (e.g., temporarily disconnect backend) and confirm graceful rollback.

[PROMPT 017 - Search & Filter APIs and UI]
**Testing:** Test each filter individually and in combination via Postman, then confirm the same behavior through the UI.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 016 - Kanban Board with Drag-and-Drop]
**Acceptance Criteria:** Kanban board accurately reflects and updates task status with reliable failure handling.

[PROMPT 017 - Search & Filter APIs and UI]
**Acceptance Criteria:** Filtering works correctly and combinably, on both API and UI.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 016 - Kanban Board with Drag-and-Drop]
**Final Report:** Files created, library used (and version), confirmation of drag-and-drop and rollback testing.

[PROMPT 017 - Search & Filter APIs and UI]
**Final Report:** Endpoints/params documented, files touched, confirmation of combined-filter testing.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Kanban Board and Task Search and Filter
````

---

### PHASE 08 — Task Dependencies and Dependency Graph Data

**Objective:** Task dependencies with backend-enforced circular-dependency prevention (unit-tested directly and via the API) and a graph-shaped nodes/edges endpoint for the future visualization.

**Original prompts covered:** 018 Dependency Entity, APIs, Circular Dependency Prevention; 019 Dependency Visualization Data Endpoint

**Prerequisites:** Phase 07 implemented, verified and committed.

**Suggested commit message:** `Task Dependencies and Dependency Graph Data`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 019 says the frontend visualization 'arrives in Prompt 028'; in the source it is Prompt 030 (Phase 15). Preserved as written; flagged only.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 08 - Task Dependencies and Dependency Graph Data
Objective: Task dependencies with backend-enforced circular-dependency prevention (unit-tested directly and via the API) and a graph-shaped nodes/edges endpoint for the future visualization.
Prerequisites: Phase 07 implemented, verified and committed.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 2: PROMPT 018 - Dependency Entity, APIs, Circular Dependency Prevention ---
**Context:** Tasks are fully functional; no dependency modeling exists yet.
**Objective:** Implement task dependencies with backend-enforced circular-dependency prevention.
**Existing Architecture:** `ARCHITECTURE.md` §4.2 `dependencies` table, §4 (roadmap Phase 4 cycle-detection note).
**Requirements:** `Dependency` entity/migration (source_task_id, target_task_id, type); create/list/delete endpoints; a cycle-detection check (graph traversal, e.g. DFS) run before persisting a new dependency, rejecting it with 409 if it would create a cycle.
**Technical Requirements:** Standard JPA/REST pattern; a small, testable graph-traversal utility class (unit-testable in isolation from Spring).
**Files/Modules:** `entity/Dependency`, `service/DependencyService` (containing the cycle-detection logic), migration.
**API Requirements:** `POST/DELETE /api/v1/tasks/{id}/dependencies`, `GET /api/v1/tasks/{id}/dependencies`.
**Database Requirements:** `dependencies` table with unique constraint on (source_task_id, target_task_id).
**Validation/Error Handling:** Attempting to create a cycle → 409 with a clear message identifying the conflicting chain if feasible; duplicate edge → 409.
**Security:** Same membership-based authorization pattern as before.

--- PART 2 of 2: PROMPT 019 - Dependency Visualization Data Endpoint ---
**Context:** Dependencies exist and cycle prevention is verified.
**Objective:** Add a graph-shaped API endpoint (nodes/edges) to support the future dependency graph visualization.
**Existing Architecture:** `ARCHITECTURE.md` §7.7 (Dependency Graph Architecture).
**Requirements:** An endpoint returning all tasks in a project as nodes (with status/priority/assignee/title) and all dependencies as edges, shaped for direct consumption by a graph-rendering library.
**Technical Requirements:** A dedicated DTO shape (`GraphNodeDto`, `GraphEdgeDto`) decoupled from the raw entities.
**Files/Modules:** `dto/GraphNodeDto`, `dto/GraphEdgeDto`, `controller`/`service` addition for the graph endpoint.
**API Requirements:** `GET /api/v1/projects/{id}/dependency-graph`.
**Validation/Error Handling:** Empty project (no tasks) returns an empty graph, not an error.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 018 - Dependency Entity, APIs, Circular Dependency Prevention]
**Testing:** Create a chain A→B→C, then attempt to create C→A and confirm rejection; write a unit test for the cycle-detection utility directly (not just via HTTP) with several graph shapes.

[PROMPT 019 - Dependency Visualization Data Endpoint]
**Testing:** Call the endpoint against a project with a known dependency chain and verify the returned nodes/edges match exactly.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 018 - Dependency Entity, APIs, Circular Dependency Prevention]
**Acceptance Criteria:** Circular dependencies are provably impossible to create, verified by both a direct unit test and an API-level test.

[PROMPT 019 - Dependency Visualization Data Endpoint]
**Acceptance Criteria:** Graph endpoint returns correctly shaped, accurate data ready for frontend visualization (which arrives in Prompt 028).

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 018 - Dependency Entity, APIs, Circular Dependency Prevention]
**Final Report:** Files created, unit test results, API test results, migration confirmation.

[PROMPT 019 - Dependency Visualization Data Endpoint]
**Final Report:** DTO shapes documented, endpoint added, sample response included.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Task Dependencies and Dependency Graph Data
````

---

### PHASE 09 — Dashboard Metrics and Health Score

**Objective:** Deterministic (non-AI) dashboard metrics and a deterministic, bounded, unit-tested Project Health Score.

**Original prompts covered:** 020 Project Dashboard: Basic Metrics; 021 Health Score Calculation (Deterministic)

**Prerequisites:** Phase 08 implemented, verified and committed.

**Suggested commit message:** `Dashboard Metrics and Health Score`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 021 allows the workload-imbalance factor to be 'a placeholder pending Prompt 022' (Phase 10). The source never says whether the real workload analysis must later be wired into the score. Preserved; flagged for your decision.
- Prompt 021 leaves the health-score endpoint shape open ('extend `GET .../health-score` or fold into `/dashboard`').

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 09 - Dashboard Metrics and Health Score
Objective: Deterministic (non-AI) dashboard metrics and a deterministic, bounded, unit-tested Project Health Score.
Prerequisites: Phase 08 implemented, verified and committed.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 2: PROMPT 020 - Project Dashboard: Basic Metrics ---
**Context:** Core PM data exists. No aggregate/dashboard endpoints exist yet.
**Objective:** Implement basic deterministic dashboard metrics: task counts by status, upcoming due dates, milestone progress.
**Existing Architecture:** `ARCHITECTURE.md` §7 (deterministic-core-first principle) — this prompt is explicitly non-AI.
**Requirements:** A `/dashboard` endpoint aggregating: task counts per status, overdue task count, tasks due in the next 7 days, milestone completion percentage.
**Technical Requirements:** Efficient aggregate queries (avoid N+1 — use repository count/aggregate queries rather than loading full entity lists where possible).
**Files/Modules:** `service/DashboardService`, `controller` addition, `dto/DashboardResponse`.
**API Requirements:** `GET /api/v1/projects/{id}/dashboard`.
**Validation/Error Handling:** Empty project returns zeroed-out metrics, not an error.

--- PART 2 of 2: PROMPT 021 - Health Score Calculation (Deterministic) ---
**Context:** Basic dashboard metrics exist.
**Objective:** Implement the deterministic Project Health Score formula as a pure, unit-testable service.
**Existing Architecture:** `ARCHITECTURE.md` §7, roadmap Phase 7.
**Requirements:** Define and implement a weighted scoring formula combining factors such as: overdue-task ratio, blocked-task ratio, milestone-delay count, workload imbalance (can be a placeholder factor pending Prompt 022). Document the formula and weights explicitly in code comments and in a short note returned in the Final Report (not invented by an LLM — this is pure backend logic).
**Technical Requirements:** A pure function/service (`HealthScoreCalculator`) that is easily unit-testable with fixed inputs.
**Files/Modules:** `service/HealthScoreCalculator`, integrated into `DashboardService` or a dedicated `AnalyticsService`.
**API Requirements:** Extend `GET /api/v1/projects/{id}/health-score` (or fold into `/dashboard`).
**Validation/Error Handling:** Score should be bounded (e.g., 0–100) and stable for identical inputs.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 020 - Project Dashboard: Basic Metrics]
**Testing:** Seed a project with known task counts/statuses/due dates and verify the returned numbers match exactly by manual calculation.

[PROMPT 021 - Health Score Calculation (Deterministic)]
**Testing:** Unit tests with at least 3 fixed input scenarios (healthy project, at-risk project, unhealthy project) asserting exact expected scores.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 020 - Project Dashboard: Basic Metrics]
**Acceptance Criteria:** Dashboard numbers are deterministic and verifiably correct against a known seeded dataset.

[PROMPT 021 - Health Score Calculation (Deterministic)]
**Acceptance Criteria:** Health score is deterministic, documented, and unit-tested against known scenarios.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 020 - Project Dashboard: Basic Metrics]
**Final Report:** Endpoint added, sample response, confirmation numbers matched manual calculation on seeded data.

[PROMPT 021 - Health Score Calculation (Deterministic)]
**Final Report:** Formula and weights documented, unit test results, endpoint response sample.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Dashboard Metrics and Health Score
````

---

### PHASE 10 — Workload Analysis and Frontend Dashboard

**Objective:** Deterministic workload analysis with documented overload/underutilization thresholds, and the non-AI frontend dashboard (health score, status breakdown, workload chart, upcoming/overdue lists).

**Original prompts covered:** 022 Workload Analysis (Deterministic); 023 Frontend Dashboard (Non-AI)

**Prerequisites:** Phase 09 implemented, verified and committed.

**Suggested commit message:** `Workload Analysis and Frontend Dashboard`

**Reviewer notes (for you, not for Antigravity):**

- See the Phase 09 note about the health score's workload placeholder.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 10 - Workload Analysis and Frontend Dashboard
Objective: Deterministic workload analysis with documented overload/underutilization thresholds, and the non-AI frontend dashboard (health score, status breakdown, workload chart, upcoming/overdue lists).
Prerequisites: Phase 09 implemented, verified and committed.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 2: PROMPT 022 - Workload Analysis (Deterministic) ---
**Context:** Health score exists.
**Objective:** Implement deterministic workload analysis identifying overloaded/underutilized team members.
**Existing Architecture:** `ARCHITECTURE.md` §7.
**Requirements:** Calculate per-member active task count and/or estimated-hours sum; flag members above a defined overload threshold and below an underutilization threshold (define and document the thresholds).
**Technical Requirements:** Pure, unit-testable calculation service.
**Files/Modules:** `service/WorkloadAnalysisService`, DTO for per-member workload summary.
**API Requirements:** `GET /api/v1/projects/{id}/workload`.
**Validation/Error Handling:** Members with zero assigned tasks handled without division-by-zero errors.

--- PART 2 of 2: PROMPT 023 - Frontend Dashboard (Non-AI) ---
**Context:** Health score and workload endpoints exist and are tested.
**Objective:** Build the frontend dashboard page displaying these deterministic metrics with charts, without any AI text yet.
**Existing Architecture:** `ARCHITECTURE.md` §2.
**Requirements:** Dashboard page showing health score (numeric + simple visual, e.g., a gauge or colored badge), task-status breakdown chart, workload chart (per-member bar chart), upcoming/overdue task lists.
**Technical Requirements:** Recharts for charts.
**Files/Modules:** `src/pages/Dashboard`, chart components under `src/components/charts/`.
**UI Requirements:** Clear color coding for risk/health levels; loading/empty states.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 022 - Workload Analysis (Deterministic)]
**Testing:** Unit test with a seeded scenario containing one clearly overloaded and one clearly underutilized member; confirm correct flagging.

[PROMPT 023 - Frontend Dashboard (Non-AI)]
**Testing:** Load the dashboard for a seeded project and visually confirm the numbers match the API responses exactly.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 022 - Workload Analysis (Deterministic)]
**Acceptance Criteria:** Workload analysis correctly and deterministically flags known scenarios.

[PROMPT 023 - Frontend Dashboard (Non-AI)]
**Acceptance Criteria:** Dashboard accurately visualizes all deterministic metrics from Prompts 020–022.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 022 - Workload Analysis (Deterministic)]
**Final Report:** Thresholds documented, unit test results, endpoint response sample.

[PROMPT 023 - Frontend Dashboard (Non-AI)]
**Final Report:** Files created, confirmation numbers match API responses.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Workload Analysis and Frontend Dashboard
````

---

### PHASE 11 — Gemini Integration and AI Plan Generation

**Objective:** The reusable Gemini client and structured-JSON-output utility (with validation and retry), and the AI Project Builder generation pipeline that stages drafts in `ai_generation_drafts` without touching live tables.

**Original prompts covered:** 024 Gemini Integration Foundation & Structured Output Utility; 025 AI Project Builder: Generation Pipeline

**Prerequisites:** Phase 10 implemented, verified and committed. `GEMINI_API_KEY` available in your backend environment (needed for the live structured-output check in Prompt 024).

**Suggested commit message:** `Gemini Integration and AI Plan Generation`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 024 requires the *current* Gemini API shape to be verified against Google's official documentation and cited in the report. Antigravity needs network access for that.
- Prompt 025 keeps the roadmap fallback (ship epic+task generation first if dependency/milestone suggestion is unreliable). If that fallback is used, the Phase 12 review UI (Prompt 026) must still handle whatever subset was produced; Prompt 026 itself still lists suggested dependencies and milestones.
- Prompt 025 restricts generation to 'any authenticated project member who can create projects (typically PROJECT_MANAGER)' although no project exists yet at generation time. Preserved; the general rule applies.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 11 - Gemini Integration and AI Plan Generation
Objective: The reusable Gemini client and structured-JSON-output utility (with validation and retry), and the AI Project Builder generation pipeline that stages drafts in `ai_generation_drafts` without touching live tables.
Prerequisites: Phase 10 implemented, verified and committed. `GEMINI_API_KEY` available in your backend environment (needed for the live structured-output check in Prompt 024).

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 2: PROMPT 024 - Gemini Integration Foundation & Structured Output Utility ---
**Context:** Core PM system is fully functional. No AI integration exists yet.
**Objective:** Establish the `ai` package's foundation: a Gemini API client wrapper and a reusable structured-JSON-output utility with schema validation and retry-on-malformed-response logic.
**Existing Architecture:** `ARCHITECTURE.md** §7 (AI Architecture principles) — critical: all LLM calls must go through this layer, never called directly from controllers or core services.
**Requirements:** A `GeminiClient` wrapper (API key from `GEMINI_API_KEY` env var, never exposed to frontend); a generic `StructuredOutputService` that takes a prompt + expected JSON schema, calls Gemini requesting JSON-only output, parses and validates the response, and retries once on malformed output before surfacing a typed AI error.
**Technical Requirements:** Confirm the current Gemini API request/response shape and structured-output/JSON-mode support against Google's current official documentation before implementing — do not assume a remembered API shape, since generative AI APIs change frequently.
**Files/Modules:** `ai/GeminiClient`, `ai/StructuredOutputService`, `ai/exception/AiResponseException` (or similar).
**AI Requirements:** No product feature yet — this is infrastructure. Verify with a simple test prompt (e.g., "return a JSON object with fields a and b") that structured output round-trips correctly.
**Validation/Error Handling:** Malformed JSON after retry → a typed exception mapped to a clear "AI temporarily unavailable" API error (per `ARCHITECTURE.md` §9), never a silent bad write.
**Security:** `GEMINI_API_KEY` only in backend environment variables; confirm it never appears in any frontend bundle or log line.

--- PART 2 of 2: PROMPT 025 - AI Project Builder: Generation Pipeline ---
**Context:** The Gemini integration foundation (Prompt 024) is working and tested.
**Objective:** Implement the AI Project Builder generation pipeline: natural-language idea → structured draft (features, epics, tasks, dependency suggestions, milestone/timeline suggestions), staged and NOT persisted to live tables.
**Existing Architecture:** `ARCHITECTURE.md` §7.1 (AI Project Builder Pipeline diagram).
**Requirements:** An `AiPlannerService` that: takes a free-text idea, prompts Gemini (via `StructuredOutputService`) for requirement extraction + gap detection + feature list + epics + tasks + suggested dependencies + suggested milestones/timeline, all as one coherent structured JSON payload matching a defined schema; stores the result in an `ai_generation_drafts` row (status PENDING) rather than writing to `projects`/`epics`/`tasks` directly.
**Technical Requirements:** Careful prompt design constraining the model to the exact JSON schema needed by the frontend review UI; the roadmap's fallback note applies if dependency/milestone/timeline suggestion proves unreliable — ship epic+task generation first and iterate.
**Files/Modules:** `ai/AiPlannerService`, `entity/AiGenerationDraft`, migration, `dto/PlanGenerationRequest`, `dto/PlanDraftResponse`.
**API Requirements:** `POST /api/v1/ai/plan` (takes idea text, returns a draft id + the generated structure).
**Database Requirements:** `ai_generation_drafts` table per `ARCHITECTURE.md` §4.2.
**AI Requirements:** Structured JSON generation via the Prompt 024 foundation; schema validated before returning to the client.
**Validation/Error Handling:** Vague or contradictory ideas should still produce a best-effort structured draft rather than failing outright; genuinely malformed AI output falls back to the typed AI error from Prompt 024.
**Security:** Draft generation is available to any authenticated project member who can create projects (typically PROJECT_MANAGER) — confirm and enforce this role restriction.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 024 - Gemini Integration Foundation & Structured Output Utility]
**Testing:** A backend test (can be an integration test hitting the real API, or mocked for CI) verifying structured JSON round-trips correctly and malformed responses trigger the retry-then-error path.

[PROMPT 025 - AI Project Builder: Generation Pipeline]
**Testing:** Submit at least three varied idea inputs (well-specified, vague, contradictory) and confirm graceful, schema-valid output in each case; confirm nothing appears in `projects`/`epics`/`tasks` tables until an explicit approval step (arriving in Prompt 026).

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 024 - Gemini Integration Foundation & Structured Output Utility]
**Acceptance Criteria:** A reliable, reusable foundation for every subsequent AI feature exists and is tested independently of any specific feature.

[PROMPT 025 - AI Project Builder: Generation Pipeline]
**Acceptance Criteria:** Draft generation reliably produces schema-valid, staged (non-persisted-to-live-tables) output.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 024 - Gemini Integration Foundation & Structured Output Utility]
**Final Report:** Files created, confirmation of current Gemini API shape used (cite what was verified), test results.

[PROMPT 025 - AI Project Builder: Generation Pipeline]
**Final Report:** Files created, schema documented, sample draft output, confirmation no live tables were touched by generation alone.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Gemini Integration and AI Plan Generation
````

---

### PHASE 12 — AI Project Builder Review and Approval Workflow

**Objective:** The review/edit/approve/discard workflow (transactional backend and frontend) that is the only path by which AI-generated plans reach live tables.

**Original prompts covered:** 026 AI Project Builder: Review, Edit, Approve Workflow

**Prerequisites:** Phase 11 implemented, verified and committed.

**Suggested commit message:** `AI Project Builder Review and Approval Workflow`

**Reviewer notes (for you, not for Antigravity):**

- This is a single-prompt phase on purpose: the all-or-nothing transaction and the 'no AI content reaches live tables without approval' guarantee deserve their own checkpoint.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 12 - AI Project Builder Review and Approval Workflow
Objective: The review/edit/approve/discard workflow (transactional backend and frontend) that is the only path by which AI-generated plans reach live tables.
Prerequisites: Phase 11 implemented, verified and committed.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 1: PROMPT 026 - AI Project Builder: Review, Edit, Approve Workflow ---
**Context:** Draft generation (Prompt 025) works and stages output without persisting it.
**Objective:** Implement the approval workflow that lets a user review/edit a draft and, on approval, persists it into real `projects`/`epics`/`tasks`/`milestones`/`dependencies` records — and the frontend UI for this review/edit/approve flow.
**Existing Architecture:** `ARCHITECTURE.md` §7.1.
**Requirements:** Backend: an endpoint accepting an edited version of the draft payload plus an approve action, which creates the real entities transactionally, and an endpoint to discard a draft. Frontend: an idea-input form, a review screen rendering the generated plan as an editable tree (epics containing tasks, suggested dependencies, suggested milestones), with Approve/Regenerate/Discard actions.
**Technical Requirements:** The persistence step should be a single transactional operation (all-or-nothing) so a partial failure doesn't leave orphaned epics without their tasks.
**Files/Modules:** Backend: `AiPlannerService` extended with `approveDraft`/`discardDraft`. Frontend: `src/pages/AiProjectBuilder`, `src/components/PlanReviewTree`.
**API Requirements:** `POST /api/v1/ai/plan-drafts/{id}/approve`, `POST /api/v1/ai/plan-drafts/{id}/discard`.
**Database Requirements:** Writes to `projects`, `epics`, `tasks`, `milestones`, `dependencies` on approval; `ai_generation_drafts.status` updated to APPROVED/DISCARDED.
**UI Requirements:** Clearly distinguish "AI-suggested, not yet saved" from "real project data" visually; allow inline editing of titles/structure before approval; allow removing individual suggested items before approval.
**Validation/Error Handling:** Approval of an already-approved or discarded draft → 409; partial persistence failures must roll back entirely (transaction boundary).
**Security:** Approve/discard restricted to the draft's creator or a PROJECT_MANAGER on the eventual project.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 026 - AI Project Builder: Review, Edit, Approve Workflow]
**Testing:** Full manual walkthrough: generate a draft, edit it (rename a task, remove a suggested dependency), approve it, confirm the exact edited structure (not the original draft) appears in the real project tables; test discard leaves no trace in live tables; test a forced failure mid-persistence rolls back cleanly if feasible to simulate.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 026 - AI Project Builder: Review, Edit, Approve Workflow]
**Acceptance Criteria:** No AI-generated content ever reaches live tables without this explicit, editable approval step, and edits made during review are respected.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 026 - AI Project Builder: Review, Edit, Approve Workflow]
**Final Report:** Files created, confirmation of full approve/edit/discard walkthrough, confirmation of transactional rollback behavior.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): AI Project Builder Review and Approval Workflow
````

---

### PHASE 13 — AI Risk Detection and Explanation Layer

**Objective:** Evidence-grounded AI explanations for the health score and Risk Detection across five categories (schedule, workload, dependency, scope, completion), with deterministic evidence surviving an AI outage.

**Original prompts covered:** 027 AI Explanation Layer for Health Score & Risks

**Prerequisites:** Phase 12 implemented, verified and committed (also relies on Phases 09, 10 and 11).

**Suggested commit message:** `AI Risk Detection and Explanation Layer`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 027 returns 'all five risk categories' including *scope*, but the baseline-based scope-creep mechanism is only defined in Prompt 029 (Phase 14). The source does not say what scope evidence exists before then. Preserved; flagged.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 13 - AI Risk Detection and Explanation Layer
Objective: Evidence-grounded AI explanations for the health score and Risk Detection across five categories (schedule, workload, dependency, scope, completion), with deterministic evidence surviving an AI outage.
Prerequisites: Phase 12 implemented, verified and committed (also relies on Phases 09, 10 and 11).

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 1: PROMPT 027 - AI Explanation Layer for Health Score & Risks ---
**Context:** Deterministic health score (Prompt 021), workload analysis (Prompt 022), and the Gemini foundation (Prompt 024) all exist and are tested independently.
**Objective:** Layer AI-generated natural-language explanations on top of the deterministic health score and introduce Risk Detection (schedule/workload/dependency/scope/completion) using the same evidence-grounded pattern.
**Existing Architecture:** `ARCHITECTURE.md` §7.2 (Project Intelligence Pipeline), §7 evidence-grounding principle.
**Requirements:** An `AiIntelligenceService` that takes the deterministic evidence objects from `HealthScoreCalculator`/`WorkloadAnalysisService` (plus similarly-shaped evidence for the other four risk categories, computed deterministically in this prompt if not already covered) and prompts Gemini to explain/classify/recommend — the prompt must explicitly instruct the model to reason only from the provided evidence and to reference which evidence items support each claim, never introducing numbers not present in the payload.
**Technical Requirements:** Reuses `StructuredOutputService`; response schema includes explanation text, severity classification per risk, and a recommendation, each tagged to the evidence it's based on.
**Files/Modules:** `ai/AiIntelligenceService`, deterministic evidence-gathering additions in `AnalyticsService` for the remaining risk categories, `dto/RiskInsightResponse`.
**API Requirements:** `GET /api/v1/projects/{id}/risks` (returns all five risk categories with evidence + AI explanation + recommendation).
**Validation/Error Handling:** If the AI layer is unavailable, the endpoint should still return the deterministic evidence/severity (computed independently) with explanation text omitted or marked unavailable — never fail the whole endpoint because of an AI outage.
**Security:** No new authorization pattern — reuses project-membership rules.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 027 - AI Explanation Layer for Health Score & Risks]
**Testing:** Seed a project with a deliberately introduced risk in each of the five categories (e.g., an overdue milestone for schedule risk, an overloaded member for workload risk) and confirm each is correctly flagged with an explanation that references the actual seeded evidence.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 027 - AI Explanation Layer for Health Score & Risks]
**Acceptance Criteria:** Every AI explanation is traceable to specific evidence in the response payload; the deterministic evidence survives even if the AI call fails.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 027 - AI Explanation Layer for Health Score & Risks]
**Final Report:** Files created, evidence schema documented, confirmation of the five-risk-category seeded test, confirmation of graceful AI-outage degradation.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): AI Risk Detection and Explanation Layer
````

---

### PHASE 14 — Root Cause Investigation and Scope Creep Detection

**Objective:** Evidence-grounded root-cause investigation for delayed milestones and scope-creep detection against a captured baseline.

**Original prompts covered:** 028 Root Cause Investigation; 029 Scope Creep Detection

**Prerequisites:** Phase 13 implemented, verified and committed (also relies on Phases 08 and 12).

**Suggested commit message:** `Root Cause Investigation and Scope Creep Detection`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 029 suggests capturing the baseline 'at approval time from Prompt 026', which implies touching Phase 12's approval code. This is a cross-phase edit that the source expects; the block's rule 2 (reuse working code, no unrelated rewrites) still applies.
- Prompt 029 explicitly leaves the baseline mechanism (new table or field) to the implementer, who must document it.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 14 - Root Cause Investigation and Scope Creep Detection
Objective: Evidence-grounded root-cause investigation for delayed milestones and scope-creep detection against a captured baseline.
Prerequisites: Phase 13 implemented, verified and committed (also relies on Phases 08 and 12).

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 2: PROMPT 028 - Root Cause Investigation ---
**Context:** Risk detection (Prompt 027) works.
**Objective:** Implement "why is X delayed?" root-cause investigation for milestones (and optionally tasks), tracing the deterministic dependency/blocker chain before handing it to the AI layer for narration.
**Existing Architecture:** `ARCHITECTURE.md** §7.2, roadmap Phase 8.
**Requirements:** A deterministic traversal: delayed milestone → its tasks → overdue/blocked tasks among them → their dependencies → the blocking tasks and their assignees/workload; package this as a structured evidence bundle; pass to the AI layer for an evidence-grounded narrative explanation.
**Technical Requirements:** Reuses the dependency graph data model from Prompt 018/019.
**Files/Modules:** `service/RootCauseService` (deterministic traversal), extension of `AiIntelligenceService` for narration.
**API Requirements:** `GET /api/v1/milestones/{id}/root-cause`.
**Validation/Error Handling:** A milestone with no clear delay cause should return an honest "no significant blockers identified" response rather than a fabricated explanation.

--- PART 2 of 2: PROMPT 029 - Scope Creep Detection ---
**Context:** Risk detection and root-cause investigation work.
**Objective:** Implement Scope Creep Detection comparing original project scope to current scope.
**Existing Architecture:** `ARCHITECTURE.md` §7.2; roadmap Phase 8 fallback note (a simple heuristic is acceptable).
**Requirements:** Define a baseline-capture mechanism (e.g., snapshot task/estimate count at a defined "baseline" point, such as project start or first approved AI plan) and compare current task count/estimate sum against it; flag scope creep above a defined threshold; hand the comparison to the AI layer for explanation, following the same evidence-grounded pattern as Prompts 027–028.
**Technical Requirements:** May require a small `project_baseline_snapshot` concept (a new table or a field capturing the baseline at approval time from Prompt 026) — document the chosen approach clearly since it's a new pattern.
**Files/Modules:** `service/ScopeCreepService`, possible new entity/migration for baseline capture.
**API Requirements:** Fold into `GET /api/v1/projects/{id}/risks` under the "scope" category, or a dedicated endpoint if cleaner.
**Validation/Error Handling:** Projects with no captured baseline should report scope creep as "not measurable" rather than a misleading zero.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 028 - Root Cause Investigation]
**Testing:** Seed a milestone with a known, specific delay cause (e.g., one blocking task assigned to an overloaded member); confirm the root-cause response correctly identifies that exact chain.

[PROMPT 029 - Scope Creep Detection]
**Testing:** Seed a project, capture a baseline, add a significant number of new tasks, confirm scope creep is correctly flagged with the AI explanation referencing the actual before/after numbers.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 028 - Root Cause Investigation]
**Acceptance Criteria:** Root-cause explanations are accurate and traceable to the seeded scenario, with an honest "no clear cause" fallback when appropriate.

[PROMPT 029 - Scope Creep Detection]
**Acceptance Criteria:** Scope creep detection produces accurate, evidence-grounded results against a seeded before/after scenario.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 028 - Root Cause Investigation]
**Final Report:** Files created, confirmation of seeded root-cause test, sample response.

[PROMPT 029 - Scope Creep Detection]
**Final Report:** Baseline mechanism documented, files created, confirmation of seeded test.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Root Cause Investigation and Scope Creep Detection
````

---

### PHASE 15 — Dependency Graph Frontend

**Objective:** An interactive dependency-graph visualization (React Flow) with status/priority color-coding and node-click details.

**Original prompts covered:** 030 Dependency Graph Frontend (React Flow)

**Prerequisites:** Phase 14 implemented, verified and committed (relies on the graph endpoint from Phase 08 and the risk/root-cause endpoints from Phases 13-14).

**Suggested commit message:** `Dependency Graph Frontend`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 030 asks the details panel to show 'the latest AI insight for that task (reuse cached insight data where available...)'. No earlier prompt defines a per-task insight cache. Preserved; flagged.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 15 - Dependency Graph Frontend
Objective: An interactive dependency-graph visualization (React Flow) with status/priority color-coding and node-click details.
Prerequisites: Phase 14 implemented, verified and committed (relies on the graph endpoint from Phase 08 and the risk/root-cause endpoints from Phases 13-14).

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 1: PROMPT 030 - Dependency Graph Frontend (React Flow) ---
**Context:** The dependency-graph data endpoint (Prompt 019) and risk/root-cause endpoints (Prompts 027–028) are complete.
**Objective:** Build the interactive dependency graph visualization.
**Existing Architecture:** `ARCHITECTURE.md` §7.7.
**Requirements:** Render the project's tasks/dependencies as an interactive graph; custom node components showing status/priority color-coding; clicking a node opens a details panel showing owner, status, priority, blockers, and the latest AI insight for that task (reuse cached insight data where available rather than triggering a fresh AI call per click).
**Technical Requirements:** Confirm the current React Flow API (component names, hooks, node/edge data shape) against its official docs before implementing, since the library's API has evolved across major versions.
**Files/Modules:** `src/pages/DependencyGraph`, `src/components/graph/TaskNode`, `src/components/graph/TaskDetailsPanel`.
**UI Requirements:** Legible layout for graphs with a moderate number of nodes (auto-layout algorithm or a simple deterministic layout is acceptable); zoom/pan controls.
**Validation/Error Handling:** Empty-project state clearly communicated (not a blank canvas with no explanation).

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 030 - Dependency Graph Frontend (React Flow)]
**Testing:** Build a project with a known multi-level dependency chain and visually verify the graph renders it correctly; click through several nodes and confirm the details panel shows accurate data.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 030 - Dependency Graph Frontend (React Flow)]
**Acceptance Criteria:** Graph accurately visualizes real dependency data with working node-click details.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 030 - Dependency Graph Frontend (React Flow)]
**Final Report:** Files created, React Flow version/API confirmed, confirmation of visual verification against a known chain.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Dependency Graph Frontend
````

---

### PHASE 16 — Critical Path Calculation (Optional)

**Status: OPTIONAL** (see Reviewer notes)

**Objective:** OPTIONAL: deterministic critical-path calculation (longest path in the dependency DAG) exposed via the API and visually highlighted in the graph.

**Original prompts covered:** 031 Critical Path Calculation (Showcase Feature)

**Prerequisites:** Phase 15 implemented, verified and committed.

**Suggested commit message:** `Critical Path Calculation`

**Reviewer notes (for you, not for Antigravity):**

- **OPTIONAL PHASE.** The source marks Prompt 031 as 'showcase-tier, optional under time pressure'. Paste this phase only if you decide to build it; it is kept as its own phase so it can be skipped without touching any mandatory work.
- If you skip it, note that Prompt 040 (Phase 21, stretch) assumes the critical-path logic from Prompt 031 exists, and Prompts 046-047 refer to it as '(if implemented)'.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 16 - Critical Path Calculation (Optional)
Objective: OPTIONAL: deterministic critical-path calculation (longest path in the dependency DAG) exposed via the API and visually highlighted in the graph.
Prerequisites: Phase 15 implemented, verified and committed.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 1: PROMPT 031 - Critical Path Calculation (Showcase Feature) ---
**Context:** Dependency graph visualization (Prompt 030) is working.
**Objective:** Compute and visually highlight the critical path through the dependency graph.
**Existing Architecture:** `ARCHITECTURE.md` §7.7; roadmap Phase 9 (showcase-tier, optional under time pressure).
**Requirements:** Backend: compute the longest path through the dependency DAG weighted by task estimate/duration (a standard longest-path-in-a-DAG algorithm — this is deterministic backend logic, not an AI computation); expose it as part of the graph endpoint or a dedicated endpoint. Frontend: visually distinguish critical-path nodes/edges (e.g., a distinct color/thickness).
**Technical Requirements:** Standard graph algorithm (topological sort + longest path); unit-testable independent of Spring/HTTP.
**Files/Modules:** `service/CriticalPathService`, DTO extension, frontend graph styling update.
**API Requirements:** Extends `GET /api/v1/projects/{id}/dependency-graph` with a critical-path flag per node/edge, or a dedicated endpoint.
**Validation/Error Handling:** Handle disconnected graph components and tasks without estimates gracefully (documented default weighting).

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 031 - Critical Path Calculation (Showcase Feature)]
**Testing:** Unit test the algorithm against a known graph shape with a known correct critical path; visually confirm the frontend highlights match.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 031 - Critical Path Calculation (Showcase Feature)]
**Acceptance Criteria:** Critical path is correctly and deterministically identified and visually highlighted.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 031 - Critical Path Calculation (Showcase Feature)]
**Final Report:** Algorithm documented, unit test results, confirmation of visual verification.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Critical Path Calculation
````

---

### PHASE 17 — Risk Radar Visualization

**Objective:** A Recharts Risk Radar over the five risk dimensions with drill-down into evidence, affected items, AI explanation and recommendation.

**Original prompts covered:** 032 Risk Radar Visualization

**Prerequisites:** Phase 16 (if you ran it) or Phase 15 implemented, verified and committed; relies on Phase 13's risk endpoint.

**Suggested commit message:** `Risk Radar Visualization`

**Reviewer notes (for you, not for Antigravity):**

- Kept after Phase 16 to preserve the source's numeric order, although it does not depend on it.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 17 - Risk Radar Visualization
Objective: A Recharts Risk Radar over the five risk dimensions with drill-down into evidence, affected items, AI explanation and recommendation.
Prerequisites: Phase 16 (if you ran it) or Phase 15 implemented, verified and committed; relies on Phase 13's risk endpoint.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 1: PROMPT 032 - Risk Radar Visualization ---
**Context:** Risk detection (Prompt 027) is complete and returns all five risk categories.
**Objective:** Build the Risk Radar chart with drill-down into evidence and recommendations.
**Existing Architecture:** `ARCHITECTURE.md` §7.2; roadmap Phase 9.
**Requirements:** A radar/spider chart (Recharts) plotting severity across the five risk dimensions; clicking a dimension opens a detail view showing evidence, affected tasks/milestones, AI explanation, and recommendation (reusing Prompt 027's response data).
**Technical Requirements:** Recharts `RadarChart` component (confirm current API against docs).
**Files/Modules:** `src/pages/RiskRadar`, `src/components/charts/RiskRadarChart`, `src/components/RiskDetailPanel`.
**UI Requirements:** Clear severity color-coding; readable at a glance.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 032 - Risk Radar Visualization]
**Testing:** Reuse the seeded five-risk-category test project from Prompt 027 and visually confirm the radar and drill-down accurately reflect it.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 032 - Risk Radar Visualization]
**Acceptance Criteria:** Risk Radar accurately visualizes live risk data with working drill-down.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 032 - Risk Radar Visualization]
**Final Report:** Files created, confirmation of visual verification against the seeded test project.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Risk Radar Visualization
````

---

### PHASE 18 — Document Upload, Text Extraction, and Chunking

**Objective:** Project document upload with type/size validation, storage and metadata tracking, then text extraction and chunking into `document_chunks` (no embeddings yet).

**Original prompts covered:** 033 Document Upload & Storage; 034 Text Extraction & Chunking

**Prerequisites:** Phase 17 implemented, verified and committed (relies on the core system from Phase 05 and the AI foundation from Phase 11).

**Suggested commit message:** `Document Upload, Text Extraction, and Chunking`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 033 stores files on the local filesystem and only asks for a 'production notes' swap-out remark. Prompts 048-049 do not mention storage, and typical hosts have ephemeral disks. Preserved; flagged as a deployment concern.
- Prompt 034 says the `embedding` column is added in Prompt 035 (Phase 19): an intentional forward reference.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 18 - Document Upload, Text Extraction, and Chunking
Objective: Project document upload with type/size validation, storage and metadata tracking, then text extraction and chunking into `document_chunks` (no embeddings yet).
Prerequisites: Phase 17 implemented, verified and committed (relies on the core system from Phase 05 and the AI foundation from Phase 11).

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 2: PROMPT 033 - Document Upload & Storage ---
**Context:** Core system and AI foundation exist. No document handling exists yet.
**Objective:** Implement document upload, storage, and metadata tracking.
**Existing Architecture:** `ARCHITECTURE.md` §4.2 `documents` table, §7.3.
**Requirements:** `Document` entity/migration; upload endpoint accepting PDF/text files with type/size validation; storage of the file (local filesystem for dev, documented as swappable for cloud storage in production notes) and metadata persisted to the `documents` table; list/delete endpoints.
**Technical Requirements:** Multipart file upload handling in Spring; file-type/size validation before processing.
**Files/Modules:** `entity/Document`, `service/DocumentService`, `controller/DocumentController`, migration.
**API Requirements:** `POST /api/v1/projects/{id}/documents`, `GET /api/v1/projects/{id}/documents`, `DELETE /api/v1/documents/{id}`.
**Database Requirements:** `documents` table.
**Validation/Error Handling:** Reject disallowed file types/oversized files with a clear 400 error before any storage/processing occurs.
**Security:** Validate uploads are scoped to the correct project by a project member with appropriate role; sanitize filenames before storage.

--- PART 2 of 2: PROMPT 034 - Text Extraction & Chunking ---
**Context:** Document upload/storage (Prompt 033) works.
**Objective:** Implement text extraction from uploaded documents and chunking into embeddable segments.
**Existing Architecture:** `ARCHITECTURE.md` §7.3.
**Requirements:** A `TextExtractionService` supporting PDF and plain text extraction; a `ChunkingService` splitting extracted text into reasonably sized, slightly overlapping chunks (define and document chunk size/overlap and the reasoning); persist chunks (without embeddings yet) to `document_chunks`.
**Technical Requirements:** Confirm the current recommended Java PDF text-extraction library and API against its official docs (library choices/APIs for PDF text extraction have varied) rather than assuming a remembered approach.
**Files/Modules:** `ai/TextExtractionService`, `ai/ChunkingService`, `entity/DocumentChunk`, migration.
**Database Requirements:** `document_chunks` table (embedding column added in Prompt 035).
**Validation/Error Handling:** Extraction failures (corrupt file, unsupported encoding) should mark the document with a clear failed-processing status rather than silently producing empty chunks.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 033 - Document Upload & Storage]
**Testing:** Upload valid and invalid (wrong type, oversized) files; confirm correct acceptance/rejection and metadata persistence.

[PROMPT 034 - Text Extraction & Chunking]
**Testing:** Upload a document with known text content; confirm extracted chunks accurately reflect the source content and chunk boundaries are reasonable (no mid-sentence chunk fragmentation causing obvious context loss).

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 033 - Document Upload & Storage]
**Acceptance Criteria:** Documents can be uploaded, listed, and deleted with correct validation.

[PROMPT 034 - Text Extraction & Chunking]
**Acceptance Criteria:** Text extraction and chunking produce accurate, well-formed chunks for a real uploaded document.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 033 - Document Upload & Storage]
**Final Report:** Files created, storage approach documented (and its production swap-out note), confirmation of validation testing.

[PROMPT 034 - Text Extraction & Chunking]
**Final Report:** Chunk size/overlap documented with reasoning, files created, confirmation of extraction accuracy test.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Document Upload, Text Extraction, and Chunking
````

---

### PHASE 19 — Embeddings, RAG Query, and Project Brain Chat

**Objective:** Embedding generation and pgvector storage, the full RAG pipeline with strictly grounded, cited answers (and an honest decline when ungrounded), and the Project Brain chat UI.

**Original prompts covered:** 035 Embedding Generation & pgvector Storage; 036 Retrieval & Grounded Answer Generation; 037 Project Brain Chat UI

**Prerequisites:** Phase 18 implemented, verified and committed; pgvector enabled (Phase 02); `GEMINI_API_KEY` available.

**Suggested commit message:** `Embeddings, RAG Query, and Project Brain Chat`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 035 requires the Gemini embedding dimension and pgvector syntax to be verified against official docs and cited in the report. Antigravity needs network access for that.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 19 - Embeddings, RAG Query, and Project Brain Chat
Objective: Embedding generation and pgvector storage, the full RAG pipeline with strictly grounded, cited answers (and an honest decline when ungrounded), and the Project Brain chat UI.
Prerequisites: Phase 18 implemented, verified and committed; pgvector enabled (Phase 02); `GEMINI_API_KEY` available.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 3: PROMPT 035 - Embedding Generation & pgvector Storage ---
**Context:** Chunking (Prompt 034) produces text chunks without embeddings.
**Objective:** Generate embeddings for each chunk via the Gemini embeddings API and store them in the pgvector-backed `embedding` column.
**Existing Architecture:** `ARCHITECTURE.md` §4.2 (`document_chunks.embedding`), §7.3.
**Requirements:** An `EmbeddingService` calling Gemini's embeddings endpoint per chunk (batched if the API supports it); store the resulting vector in the `embedding` column; confirm the vector dimension matches the column definition exactly.
**Technical Requirements:** Confirm the current Gemini embeddings API shape and the exact output dimension against official docs, and confirm the current pgvector column/index syntax for that dimension against pgvector's official docs before writing the migration — these have both evolved and a mismatch will silently break similarity search.
**Files/Modules:** `ai/EmbeddingService`, migration adding/confirming the `embedding VECTOR(n)` column and its index.
**Database Requirements:** `document_chunks.embedding` populated; an appropriate similarity index (ivfflat/hnsw per current pgvector docs).
**Validation/Error Handling:** Embedding API failures should mark affected chunks for retry rather than leaving silently null/broken vectors that fail queries later.

--- PART 2 of 3: PROMPT 036 - Retrieval & Grounded Answer Generation ---
**Context:** Embeddings are correctly generated and stored (Prompt 035).
**Objective:** Implement the full RAG query pipeline: question → embedding → similarity search → grounded answer with citations.
**Existing Architecture:** `ARCHITECTURE.md` §7.3.
**Requirements:** A `RagQueryService`: embed the user's question, retrieve top-k most similar chunks via pgvector similarity search, construct a grounded prompt instructing Gemini to answer only from the provided chunks and to cite which source document(s) support the answer, and to explicitly say it doesn't know if the retrieved context is insufficient.
**Technical Requirements:** Reuses `StructuredOutputService`/`GeminiClient` from Prompt 024; retrieval query uses the pgvector index confirmed in Prompt 035.
**Files/Modules:** `ai/RagQueryService`, `dto/RagQueryResponse` (answer + source citations with document references).
**API Requirements:** `POST /api/v1/projects/{id}/brain/query`.
**AI Requirements:** Strict grounding — the prompt must instruct the model not to answer from general knowledge when project-document context is insufficient.
**Validation/Error Handling:** Empty document collection → a clear "no documents to search" response rather than a hallucinated answer.

--- PART 3 of 3: PROMPT 037 - Project Brain Chat UI ---
**Context:** The RAG query endpoint (Prompt 036) is complete and tested.
**Objective:** Build the chat-style frontend interface for the Project Brain.
**Existing Architecture:** `ARCHITECTURE.md` §2, §7.3.
**Requirements:** A chat UI (message history, input box) calling the query endpoint; document upload panel alongside the chat; answers rendered with clickable source citations.
**Technical Requirements:** Standard chat-UI patterns; no special library required beyond what's already in use.
**Files/Modules:** `src/pages/ProjectBrain`, `src/components/ChatWindow`, `src/components/DocumentUploadPanel`.
**UI Requirements:** Loading state while waiting for an answer; clear rendering of citations (e.g., linking back to the source document in the document list).

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 035 - Embedding Generation & pgvector Storage]
**Testing:** Generate embeddings for a test document's chunks; confirm the column is populated with vectors of the correct dimension; run a manual raw SQL similarity query to confirm nearest-neighbor results are sensible for an obvious test query.

[PROMPT 036 - Retrieval & Grounded Answer Generation]
**Testing:** Upload a document containing a specific, unusual fact not in general knowledge; ask a question only answerable from that document; confirm the answer is correct and cites the right source. Then ask an unrelated question with no supporting document and confirm the system honestly says it can't find relevant information rather than guessing.

[PROMPT 037 - Project Brain Chat UI]
**Testing:** Full manual walkthrough: upload a document, ask a grounded question, confirm the citation is correct and clickable/visible.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 035 - Embedding Generation & pgvector Storage]
**Acceptance Criteria:** Embeddings are correctly generated and stored, and a manual similarity query returns sensible results.

[PROMPT 036 - Retrieval & Grounded Answer Generation]
**Acceptance Criteria:** Answers are accurate, cited, and the system correctly declines to answer ungrounded questions.

[PROMPT 037 - Project Brain Chat UI]
**Acceptance Criteria:** A user can upload documents and get accurate, cited answers entirely through the UI.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 035 - Embedding Generation & pgvector Storage]
**Final Report:** Confirmed embedding dimension and pgvector syntax used (cite what was verified), files created, confirmation of manual similarity-query test.

[PROMPT 036 - Retrieval & Grounded Answer Generation]
**Final Report:** Files created, confirmation of both the grounded-answer test and the honest-decline test.

[PROMPT 037 - Project Brain Chat UI]
**Final Report:** Files created, confirmation of manual walkthrough.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Embeddings, RAG Query, and Project Brain Chat
````

---

### PHASE 20 — Meeting Transcript Extraction and Change Review

**Objective:** AI extraction of actionable changes from a pasted meeting transcript (staged, nothing applied) and the review/apply/discard workflow, backend and frontend.

**Original prompts covered:** 038 Meeting Transcript Extraction; 039 Meeting Changes Review & Apply Workflow

**Prerequisites:** Phase 19 implemented, verified and committed (relies on the AI foundation from Phase 11, the approval pattern from Phase 12, and the task/sprint/dependency features from Phases 05 and 08).

**Suggested commit message:** `Meeting Transcript Extraction and Change Review`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 038 keeps its roadmap fallback (decisions + action items are the priority; dependency/timeline inference may be reduced). Prompt 039 requires you to be told the chosen transaction strategy and the apply/discard role decision (both documented in the report).

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 20 - Meeting Transcript Extraction and Change Review
Objective: AI extraction of actionable changes from a pasted meeting transcript (staged, nothing applied) and the review/apply/discard workflow, backend and frontend.
Prerequisites: Phase 19 implemented, verified and committed (relies on the AI foundation from Phase 11, the approval pattern from Phase 12, and the task/sprint/dependency features from Phases 05 and 08).

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 2: PROMPT 038 - Meeting Transcript Extraction ---
**Context:** The AI foundation and approval-workflow pattern (from Prompt 026) exist.
**Objective:** Implement AI extraction of decisions/action items/assignments/priority/dependency/timeline changes from a pasted meeting transcript, staged for review.
**Existing Architecture:** `ARCHITECTURE.md` §7.4.
**Requirements:** A `MeetingAnalysisService` accepting raw transcript text, prompting Gemini for structured extraction of an actionable change list (not a prose summary), persisting the transcript and extracted changes (status PENDING) without applying them.
**Technical Requirements:** Reuses `StructuredOutputService`; schema should be action-oriented (e.g., `{changeType: "REASSIGN", taskId, newAssigneeId}`) matching `ARCHITECTURE.md`'s `meeting_extracted_changes.payload` shape.
**Files/Modules:** `ai/MeetingAnalysisService`, `entity/Meeting`, `entity/MeetingExtractedChange`, migration.
**API Requirements:** `POST /api/v1/projects/{id}/meetings` (submit transcript, returns extracted changes).
**Database Requirements:** `meetings`, `meeting_extracted_changes` tables.
**AI Requirements:** Extraction prompting tuned for actionable structure, per the roadmap fallback: decisions + action items are the priority; dependency/timeline inference can be reduced in scope if unreliable.
**Validation/Error Handling:** Ambiguous transcript sections should be omitted from the structured extraction rather than guessed at with false confidence.

--- PART 2 of 2: PROMPT 039 - Meeting Changes Review & Apply Workflow ---
**Context:** Extraction (Prompt 038) works and stages changes without applying them.
**Objective:** Implement the review UI and apply/discard backend workflow for extracted meeting changes.
**Existing Architecture:** `ARCHITECTURE.md** §7.4.
**Requirements:** Backend: an `/apply` endpoint that maps approved changes onto real entities (task reassignment, sprint move, dependency addition, etc.) transactionally, and a `/discard` endpoint. Frontend: a diff-style review list ("Move Payment API to Sprint 4," "Assign Payment API to Rahul") with per-change or bulk Apply/Discard controls.
**Technical Requirements:** Mapping logic per change type; unrecognized/unsupported change types should be flagged for manual handling rather than silently ignored or incorrectly applied.
**Files/Modules:** Backend: `MeetingAnalysisService` extended with `applyChanges`/`discardChanges`. Frontend: `src/pages/MeetingAnalysis`, `src/components/ChangeReviewList`.
**API Requirements:** `POST /api/v1/meetings/{id}/apply-changes`, `POST /api/v1/meetings/{id}/discard`.
**Validation/Error Handling:** Applying a change referencing a since-deleted task/entity should fail that specific change gracefully without blocking the rest of the batch (document your chosen all-or-nothing vs per-change transaction strategy).
**Security:** Apply/discard restricted to PROJECT_MANAGER (or the meeting submitter, per your decision — document it).

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 038 - Meeting Transcript Extraction]
**Testing:** Feed a synthetic transcript containing 3–4 clear, unambiguous decisions (e.g., "move Payment API to Sprint 4," "assign Payment API to Rahul") and confirm all are correctly extracted in structured form.

[PROMPT 039 - Meeting Changes Review & Apply Workflow]
**Testing:** Full manual walkthrough using the Prompt 038 synthetic transcript: review the extracted changes, apply them, confirm the real task/sprint/dependency data reflects exactly the applied changes and nothing else; confirm discard leaves no trace.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 038 - Meeting Transcript Extraction]
**Acceptance Criteria:** Extraction reliably captures clear decisions in structured, schema-valid form; nothing is applied to real data yet.

[PROMPT 039 - Meeting Changes Review & Apply Workflow]
**Acceptance Criteria:** Extracted changes never mutate real project data until explicit approval, and applied changes are accurate.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 038 - Meeting Transcript Extraction]
**Final Report:** Files created, schema documented, confirmation of the synthetic-transcript test.

[PROMPT 039 - Meeting Changes Review & Apply Workflow]
**Final Report:** Transaction strategy documented, files created, confirmation of full apply/discard walkthrough.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Meeting Transcript Extraction and Change Review
````

---

### PHASE 21 — What-If Simulation (Stretch)

**Status: STRETCH** (see Reviewer notes)

**Objective:** STRETCH: deterministic dependency-propagation simulation, evidence-grounded AI narration, and the What-If simulation UI.

**Original prompts covered:** 040 Deterministic Dependency Propagation Simulation; 041 What-If Simulation AI Narration & UI

**Prerequisites:** Phase 20 implemented, verified and committed; relies on Phase 08 (dependencies/graph), Phase 16 (critical-path logic, if you ran it) and the AI intelligence pattern from Phases 13-14.

**Suggested commit message:** `What-If Simulation`

**Reviewer notes (for you, not for Antigravity):**

- **STRETCH PHASE.** Prompt 040 says to proceed 'only if ahead of schedule per `ROADMAP.md`'. That condition is kept verbatim inside the block. Paste this phase only if you have decided to build the stretch tier; if Antigravity pauses on the condition, the decision is yours.
- Prompt 040's context assumes the critical-path logic from Prompt 031 (Phase 16, optional) exists. If you skipped Phase 16, decide before running this phase; the source does not say what to do in that case.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 21 - What-If Simulation (Stretch)
Objective: STRETCH: deterministic dependency-propagation simulation, evidence-grounded AI narration, and the What-If simulation UI.
Prerequisites: Phase 20 implemented, verified and committed; relies on Phase 08 (dependencies/graph), Phase 16 (critical-path logic, if you ran it) and the AI intelligence pattern from Phases 13-14.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 2: PROMPT 040 - Deterministic Dependency Propagation Simulation ---
**Context:** Dependency graph and critical path logic (Prompts 018, 019, 031) exist. This is a stretch-tier feature — only proceed if ahead of schedule per `ROADMAP.md`.
**Objective:** Implement deterministic simulation of a hypothetical change's downstream impact (e.g., a team member unavailable for N days) via dependency-graph propagation.
**Existing Architecture:** `ARCHITECTURE.md** §7.6.
**Requirements:** A `SimulationService` that, given an input scenario, shifts the affected tasks' effective dates forward and propagates that shift through dependent tasks/milestones, returning the set of affected tasks/milestones and their new projected dates — purely deterministic, no AI involved in the calculation itself.
**Technical Requirements:** Graph propagation reusing the dependency data model; unit-testable independent of HTTP/AI.
**Files/Modules:** `service/SimulationService`, `dto/SimulationRequest`, `dto/SimulationResult`.
**API Requirements:** `POST /api/v1/projects/{id}/simulate`.
**Validation/Error Handling:** Invalid scenario inputs (e.g., referencing a non-member) rejected with 400.

--- PART 2 of 2: PROMPT 041 - What-If Simulation AI Narration & UI ---
**Context:** Deterministic simulation (Prompt 040) works and is tested.
**Objective:** Add AI narration of the simulation result and the frontend simulation UI.
**Existing Architecture:** `ARCHITECTURE.md` §7.6.
**Requirements:** Backend: pass the deterministic simulation result to the AI layer for a plain-language narrative explanation (evidence-grounded, same pattern as Prompts 027–029). Frontend: a simulation input form and a before/after comparison view (e.g., highlighted graph or shifted timeline) with the AI narration displayed alongside.
**Files/Modules:** Extension of `AiIntelligenceService` (or a dedicated `SimulationNarrationService`), `src/pages/WhatIfSimulator`.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 040 - Deterministic Dependency Propagation Simulation]
**Testing:** Unit test against a known dependency chain and unavailability scenario, asserting the exact expected date shifts and affected-milestone set.

[PROMPT 041 - What-If Simulation AI Narration & UI]
**Testing:** Reuse the Prompt 040 known scenario and confirm the AI narration accurately describes the deterministic result without introducing figures not present in it.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 040 - Deterministic Dependency Propagation Simulation]
**Acceptance Criteria:** Simulation results are deterministic, reproducible, and verified correct against a known scenario.

[PROMPT 041 - What-If Simulation AI Narration & UI]
**Acceptance Criteria:** Simulation UI and narration accurately reflect the deterministic calculation.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 040 - Deterministic Dependency Propagation Simulation]
**Final Report:** Files created, unit test results, sample response.

[PROMPT 041 - What-If Simulation AI Narration & UI]
**Final Report:** Files created, confirmation of narration-accuracy test.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): What-If Simulation
````

---

### PHASE 22 — Retrospective Report Generation and UI

**Objective:** Evidence-grounded retrospective report generation (with an honest 'not enough data' path) and the frontend page that triggers and renders it.

**Original prompts covered:** 042 Retrospective Data Aggregation & AI Report Generation; 043 Retrospective Frontend

**Prerequisites:** Phase 21 (if you ran it) or Phase 20 implemented, verified and committed; relies on the intelligence features from Phases 13-14.

**Suggested commit message:** `Retrospective Report Generation and UI`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 042 aggregates 'risk history', but no earlier prompt persists risk history (Prompts 027-029 compute risks on demand). The source does not say where that history comes from. Preserved; flagged.
- Prompt 042's `retrospective_report` table is described as optional ('recommended'); it stays your decision.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 22 - Retrospective Report Generation and UI
Objective: Evidence-grounded retrospective report generation (with an honest 'not enough data' path) and the frontend page that triggers and renders it.
Prerequisites: Phase 21 (if you ran it) or Phase 20 implemented, verified and committed; relies on the intelligence features from Phases 13-14.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 2: PROMPT 042 - Retrospective Data Aggregation & AI Report Generation ---
**Context:** Core intelligence features (health score, risks, root cause, scope creep) are complete.
**Objective:** Implement end-of-sprint/project retrospective report generation.
**Existing Architecture:** `ARCHITECTURE.md` §7.5.
**Requirements:** A `RetrospectiveService` aggregating, for a given sprint or project window: planned vs completed vs delayed tasks, scope changes, risk history, workload issues, dependency issues, and related meetings, into a single evidence bundle; pass this to the AI layer to generate a structured report (what went well, what went wrong, bottlenecks, root causes, workload issues, scope issues, lessons learned, recommendations), evidence-grounded per the established pattern.
**Files/Modules:** `service/RetrospectiveService` (aggregation), `ai/AiRetrospectiveService` (generation), `dto/RetrospectiveReport`.
**API Requirements:** `GET /api/v1/projects/{id}/retrospective?sprintId=` (or project-wide if no sprint specified).
**Database Requirements:** Optional `retrospective_report` table if you choose to persist generated reports for history (recommended for a resume-facing feature — lets you show report history).
**Validation/Error Handling:** A sprint/project with insufficient data should produce an honest "not enough data for a meaningful retrospective" response rather than a generic filler report.

--- PART 2 of 2: PROMPT 043 - Retrospective Frontend ---
**Context:** Retrospective generation (Prompt 042) works.
**Objective:** Build the frontend retrospective report page.
**Requirements:** A page triggering report generation (manual button-click, per roadmap fallback) and rendering the structured report sections clearly; optionally list past reports if persisted.
**Files/Modules:** `src/pages/Retrospective`.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 042 - Retrospective Data Aggregation & AI Report Generation]
**Testing:** Run against a seeded, completed sprint with clearly known good and bad outcomes (some tasks completed on time, some delayed with a known cause); confirm the report accurately reflects the seeded reality, not generic language.

[PROMPT 043 - Retrospective Frontend]
**Testing:** Manual walkthrough generating a report for the seeded sprint from Prompt 042 and visually confirming it matches the API response.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 042 - Retrospective Data Aggregation & AI Report Generation]
**Acceptance Criteria:** Retrospective content is accurate and specific to the real aggregated data.

[PROMPT 043 - Retrospective Frontend]
**Acceptance Criteria:** Report renders clearly and accurately in the UI.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 042 - Retrospective Data Aggregation & AI Report Generation]
**Final Report:** Files created, confirmation of the seeded-sprint accuracy test.

[PROMPT 043 - Retrospective Frontend]
**Final Report:** Files created, confirmation of manual walkthrough.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Retrospective Report Generation and UI
````

---

### PHASE 23 — Loading, Empty, Error States and Responsive Accessibility Pass

**Objective:** Every page has defined loading, empty and error states built from shared components, and every major page is verified at narrow widths with basic accessibility fixes.

**Original prompts covered:** 044 Loading, Empty, and Error States Audit; 045 Responsive & Accessibility Pass

**Prerequisites:** Phase 22 implemented, verified and committed.

**Suggested commit message:** `Loading, Empty, Error States and Responsive Accessibility Pass`

**Reviewer notes (for you, not for Antigravity):**

- Both prompts cover 'every page built in prior prompts'. If you skipped Phase 16 or Phase 21, those pages simply do not exist and are not audited.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 23 - Loading, Empty, Error States and Responsive Accessibility Pass
Objective: Every page has defined loading, empty and error states built from shared components, and every major page is verified at narrow widths with basic accessibility fixes.
Prerequisites: Phase 22 implemented, verified and committed.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 2: PROMPT 044 - Loading, Empty, and Error States Audit ---
**Context:** All major features are functionally complete.
**Objective:** Systematically audit and fix every page/component for missing loading, empty, and error states.
**Existing Architecture:** `ARCHITECTURE.md` §2; roadmap Phase 15.
**Requirements:** Walk every page built in prior prompts; ensure each has a defined loading skeleton/spinner, an empty-state message (with a clear next action where relevant), and an error state (with a retry option where sensible) — reuse shared components rather than one-off implementations per page.
**Files/Modules:** Likely additions: `src/components/LoadingState`, `src/components/EmptyState`, `src/components/ErrorState`, applied across existing pages.

--- PART 2 of 2: PROMPT 045 - Responsive & Accessibility Pass ---
**Context:** Loading/empty/error states are handled.
**Objective:** Verify and fix responsive layout issues and basic accessibility gaps.
**Requirements:** Check every major page at a narrow viewport width; fix broken layouts; verify color contrast meets reasonable readability standards for status/priority color-coding; verify interactive elements have visible focus states and images/icons-conveying-meaning have text alternatives.
**Files/Modules:** Tailwind class adjustments across existing components — no new architecture expected.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 044 - Loading, Empty, and Error States Audit]
**Testing:** Manually force each state where feasible (e.g., disconnect backend briefly, view a brand-new project with no data) across every major page and confirm no raw errors or blank screens appear.

[PROMPT 045 - Responsive & Accessibility Pass]
**Testing:** Manual pass at desktop and narrow-viewport widths across every major page; a basic keyboard-navigation check (tab through a form, confirm focus is visible).

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 044 - Loading, Empty, and Error States Audit]
**Acceptance Criteria:** No page in the application can show a blank white screen, an unstyled error, or an indefinite unstyled spinner.

[PROMPT 045 - Responsive & Accessibility Pass]
**Acceptance Criteria:** No major page is visually broken at narrow widths; interactive elements are keyboard-navigable with visible focus.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 044 - Loading, Empty, and Error States Audit]
**Final Report:** Pages audited, shared components introduced, list of fixes made.

[PROMPT 045 - Responsive & Accessibility Pass]
**Final Report:** Issues found and fixed, pages checked.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Loading, Empty, Error States and Responsive Accessibility Pass
````

---

### PHASE 24 — Backend Unit and Integration Test Suite

**Objective:** A consolidated backend automated test suite covering deterministic calculations, core flows, the AI-draft approval transaction, and every role-authorization boundary, with Gemini mocked.

**Original prompts covered:** 046 Backend Unit & Integration Test Suite

**Prerequisites:** Phase 23 implemented, verified and committed.

**Suggested commit message:** `Backend Unit and Integration Test Suite`

**Reviewer notes (for you, not for Antigravity):**

- The '(if implemented)' items in Prompt 046 (critical path, simulation) apply only if you ran Phases 16 and 21.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 24 - Backend Unit and Integration Test Suite
Objective: A consolidated backend automated test suite covering deterministic calculations, core flows, the AI-draft approval transaction, and every role-authorization boundary, with Gemini mocked.
Prerequisites: Phase 23 implemented, verified and committed.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 1: PROMPT 046 - Backend Unit & Integration Test Suite ---
**Context:** All features are functionally complete and polished.
**Objective:** Consolidate and fill gaps in the backend automated test suite, prioritizing the areas identified in `ARCHITECTURE.md` §14.
**Existing Architecture:** `ARCHITECTURE.md` §14 (Testing Strategy).
**Requirements:** Ensure unit test coverage exists for: health score calculation, workload analysis, cycle detection, critical path (if implemented), simulation propagation (if implemented); ensure integration tests exist for: auth flows, core CRUD flows, the AI-draft approval workflow's transactional behavior, and — critically — authorization boundary tests confirming each role cannot access endpoints outside its permissions; mock the Gemini client for all AI-layer tests so the suite doesn't depend on live API calls.
**Files/Modules:** `src/test/java/...` additions across the areas above.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 046 - Backend Unit & Integration Test Suite]
**Testing:** Run the full suite (`./mvnw test`) and confirm all pass; review coverage gaps against the list above and fill the most important ones first if time-constrained (authorization tests are the highest priority).

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 046 - Backend Unit & Integration Test Suite]
**Acceptance Criteria:** The test suite runs cleanly and covers, at minimum, all deterministic calculations and every role-authorization boundary.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 046 - Backend Unit & Integration Test Suite]
**Final Report:** Test files added, coverage summary, confirmation of a clean full-suite run.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Backend Unit and Integration Test Suite
````

---

### PHASE 25 — Manual End-to-End Verification

**Objective:** One complete manual walkthrough of the whole application across all three roles, with every issue logged with reproduction steps and blocking issues fixed.

**Original prompts covered:** 047 Manual End-to-End Test Script Execution

**Prerequisites:** Phase 24 implemented, verified and committed.

**Suggested commit message:** `Manual End-to-End Verification`

**Reviewer notes (for you, not for Antigravity):**

- Much of this walkthrough needs a browser. Under rule 4 of the block, any step Antigravity cannot execute itself is reported as NOT EXECUTED with exact steps for you to run. Do not accept a 'passed' for steps that were not run.
- Fixes made during this phase are code changes; review them before committing.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 25 - Manual End-to-End Verification
Objective: One complete manual walkthrough of the whole application across all three roles, with every issue logged with reproduction steps and blocking issues fixed.
Prerequisites: Phase 24 implemented, verified and committed.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 1: PROMPT 047 - Manual End-to-End Test Script Execution ---
**Context:** Automated tests pass.
**Objective:** Execute one final complete manual walkthrough of the entire application as a real user would, across all three roles, and log any discovered issues.
**Requirements:** Register/log in as each role; walk through: project creation (manual and AI-assisted), Kanban usage, dependency creation, dashboard/health/risk review, dependency graph and risk radar, project brain document Q&A, meeting analysis apply/discard, (simulation if implemented), retrospective generation. Log every issue found with steps to reproduce.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 047 - Manual End-to-End Test Script Execution]
**Testing:** This prompt *is* the test — execute it fully and report findings; fix any blocking issues found before proceeding to deployment.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 047 - Manual End-to-End Test Script Execution]
**Acceptance Criteria:** A complete run-through with no blocking issues remaining.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 047 - Manual End-to-End Test Script Execution]
**Final Report:** Full list of issues found (fixed and any remaining known issues), confirmation the core user journeys all work end-to-end.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Manual End-to-End Verification
````

---

### PHASE 26 — Production Configuration

**Objective:** Environment-variable-driven production profiles for backend and frontend, with production CORS restricted to the deployed frontend origin, verified by a local prod-profile start.

**Original prompts covered:** 048 Production Configuration

**Prerequisites:** Phase 25 implemented, verified and committed.

**Suggested commit message:** `Production Configuration`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 048 lists `.env.production` under Files/Modules but also says its values are set in the hosting dashboard and not committed. What exactly gets committed is not spelled out. Preserved; the general rule applies.
- Commit and push this phase before starting Phase 27, because hosting platforms deploy from your Git repository.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 26 - Production Configuration
Objective: Environment-variable-driven production profiles for backend and frontend, with production CORS restricted to the deployed frontend origin, verified by a local prod-profile start.
Prerequisites: Phase 25 implemented, verified and committed.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 1: PROMPT 048 - Production Configuration ---
**Context:** Application is fully tested locally.
**Objective:** Prepare production configuration profiles for both frontend and backend without touching feature code.
**Existing Architecture:** `ARCHITECTURE.md** §12.
**Requirements:** A backend production profile (`application-prod.yml` or equivalent) reading all sensitive values from environment variables only; a frontend production env file pointing at the production API base URL; confirm CORS production config restricts to the actual deployed frontend origin only.
**Files/Modules:** `application-prod.yml`, `.env.production` (frontend, values set in the hosting platform's dashboard, not committed).
**Security:** Double-check no secrets are hardcoded anywhere before this step; confirm `.env.production` values are configured in the hosting platform's environment variable settings, not committed to Git.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 048 - Production Configuration]
**Testing:** Run the backend locally with the prod profile active (pointed at a throwaway/staging DB if possible) to confirm it starts correctly before actual deployment.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 048 - Production Configuration]
**Acceptance Criteria:** Production configuration is environment-variable-driven and verified to start correctly.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 048 - Production Configuration]
**Final Report:** Config files added, env vars documented for the hosting platform, confirmation of local prod-profile smoke test.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Production Configuration
````

---

### PHASE 27 — Production Deployment

**Objective:** Hosted PostgreSQL with pgvector and migrations, backend deployed to Render/Railway (or equivalent), frontend on Vercel, and a live end-to-end smoke test.

**Original prompts covered:** 049 Deploy Backend, Database, and Frontend

**Prerequisites:** Phase 26 implemented, verified and committed (and pushed to the remote your hosting platforms deploy from). Hosting accounts for the backend, a pgvector-capable PostgreSQL and Vercel.

**Suggested commit message:** `Production Deployment`

**Reviewer notes (for you, not for Antigravity):**

- Several steps need your hosting-platform accounts and consoles. Under rule 4 of the block, anything Antigravity cannot execute is reported as NOT EXECUTED with exact steps; deployment success must not be claimed without evidence.
- See the Phase 18 note about local-filesystem document storage in production.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 27 - Production Deployment
Objective: Hosted PostgreSQL with pgvector and migrations, backend deployed to Render/Railway (or equivalent), frontend on Vercel, and a live end-to-end smoke test.
Prerequisites: Phase 26 implemented, verified and committed (and pushed to the remote your hosting platforms deploy from). Hosting accounts for the backend, a pgvector-capable PostgreSQL and Vercel.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 1: PROMPT 049 - Deploy Backend, Database, and Frontend ---
**Context:** Production configuration (Prompt 048) is ready.
**Objective:** Deploy the backend to Render/Railway (or equivalent), provision the production PostgreSQL database with pgvector enabled and migrations run, and deploy the frontend to Vercel.
**Requirements:** Provision hosted Postgres with pgvector enabled; run migrations against it; deploy backend with all required environment variables configured in the platform; deploy frontend to Vercel with the production API base URL configured; confirm the deployed frontend can successfully call the deployed backend.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 049 - Deploy Backend, Database, and Frontend]
**Testing:** Full smoke test against the live deployed URLs: register a fresh user, create a project, exercise at least one AI feature (Project Builder or Project Brain) to confirm the production Gemini API key/quota works.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 049 - Deploy Backend, Database, and Frontend]
**Acceptance Criteria:** The deployed application works end-to-end, matching local behavior.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 049 - Deploy Backend, Database, and Frontend]
**Final Report:** Deployment URLs, confirmation of production smoke test, any deployment-specific issues encountered and how they were resolved.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): Production Deployment
````

---

### PHASE 28 — README, Screenshots, and Demo Prep

**Objective:** An accurate, honest README (implemented/planned/future), real screenshots, and a short demo script that has actually been run end-to-end.

**Original prompts covered:** 050 Finalize README, Screenshots, and Demo Prep

**Prerequisites:** Phase 27 implemented, verified and committed.

**Suggested commit message:** `README, Screenshots, and Demo Prep`

**Reviewer notes (for you, not for Antigravity):**

- Prompt 050 refers to the README's existing 'Implemented-vs-Planned section', but Prompt 001 only creates a README *placeholder*; the source never says where that section is first created. Antigravity should report if it has to create it.
- Screenshots of the live application require you or a browser tool; unexecuted capture steps must be reported as such.

**Antigravity implementation instructions** (paste the entire block; it includes testing, acceptance criteria, final report and commit checkpoint):

````text
PHASE 28 - README, Screenshots, and Demo Prep
Objective: An accurate, honest README (implemented/planned/future), real screenshots, and a short demo script that has actually been run end-to-end.
Prerequisites: Phase 27 implemented, verified and committed.

EXECUTION RULES (apply to every part of this phase):
1. First inspect the existing repository, current implementation, `ARCHITECTURE.md` and other project docs, and run `git status`.
2. Reuse working code and existing patterns; do not rewrite unrelated working modules; respect the existing architecture and its `ARCHITECTURE.md` references.
3. Implement ONLY this phase, nothing from future phases. Do the parts in the listed order, running each part's tests and manual checks before starting the next.
4. Run all relevant automated tests and every manual check under TESTING AND VERIFICATION. A manual check you cannot execute yourself must be reported as NOT EXECUTED, with exact steps for me to run; never mark it passed.
5. Never claim a test passed unless it was actually executed and passed.
6. If any part fails, STOP and help me investigate; do not continue with dependent work.
7. Report incomplete tests, blockers, assumptions, deviations and known issues honestly. If an instruction looks contradictory or impossible as written, do not invent new requirements: use the least invasive resolution that meets the stated acceptance criteria and list it as an assumption/deviation.
8. NEVER commit (no `git commit`, no amend). I review and commit manually.
9. After successful verification, STOP and wait for my explicit approval. Do NOT start the next phase.
("Prompt NNN" references below are the original prompt numbers; each is a labelled part of this or an earlier phase.)

======== IMPLEMENTATION INSTRUCTIONS ========

--- PART 1 of 1: PROMPT 050 - Finalize README, Screenshots, and Demo Prep ---
**Context:** Application is deployed and fully functional.
**Objective:** Finalize `README.md`'s Implemented-vs-Planned section to reflect actual final state, add real screenshots, and prepare a short demo script.
**Requirements:** Update the README's implemented/planned/future lists to be accurate; capture and add real screenshots for the dashboard, dependency graph, risk radar, and project brain chat; write a short (5–10 step) demo script suitable for a resume/interview walkthrough.
**Files/Modules:** `README.md` updates, `docs/screenshots/*`, `docs/demo-script.md`.

======== TESTING AND VERIFICATION ========
All relevant automated tests must pass, and every manual verification below must be executed (or reported as NOT EXECUTED), before this phase is considered complete.

[PROMPT 050 - Finalize README, Screenshots, and Demo Prep]
**Testing:** Follow the demo script yourself end-to-end once to confirm it's accurate and smooth.

======== ACCEPTANCE CRITERIA ========
The phase is complete only when ALL of the following hold:

[PROMPT 050 - Finalize README, Screenshots, and Demo Prep]
**Acceptance Criteria:** README accurately and honestly reflects the final product; a demo script exists and has been personally verified.

======== FINAL REPORT ========
When finished, report: files created/changed; database migrations; endpoints added/changed; tests run and their actual results; manual verification performed; known issues; assumptions, deviations and blockers; plus each part's own reporting items below.

[PROMPT 050 - Finalize README, Screenshots, and Demo Prep]
**Final Report:** Files updated, confirmation the demo script was run successfully.

======== COMMIT CHECKPOINT ========
Do NOT commit. Present the final report, then STOP and wait. I will inspect the changes, run my own checks and commit manually before we move on.
Suggested commit message (text only, for me to use): README, Screenshots, and Demo Prep
````

---

## Debugging Prompts

These are reproduced verbatim from `ANTIGRAVITY_PROMPTS.md`. Original usage note: *Use these when a numbered prompt above produces an error or unexpected behavior. Paste the relevant one, fill in the bracketed details, and let Antigravity investigate before making any change.*

**Phase adaptation:** when a phase fails, stop (execution rule 6), paste the matching debug prompt below, and wherever it asks for the PROMPT number, give both the phase and the original prompt (for example: *Phase 05 / Prompt 013*). After the fix, re-run the failing part's checks and the whole phase's checks, then commit and continue.

### DEBUG PROMPT — General

```
Before making any changes, inspect the existing repository and understand the current architecture relevant to this issue.

I encountered the following issue:
[paste error message / describe unexpected behavior]

This occurred while: [describe what you were doing / which PROMPT number you were implementing]

Please:
1. Investigate the existing code related to this area — do not assume the cause without reading the relevant files first.
2. Reproduce the issue if possible.
3. Identify the root cause.
4. Propose a minimal fix that does not rewrite unrelated working code or introduce new frameworks/libraries.
5. Apply the fix.
6. Explain what caused the issue and what you changed.
7. Tell me how to manually verify the fix.
```

### DEBUG PROMPT — Frontend

```
Before making any changes, inspect the existing React/Tailwind codebase relevant to this issue.

I encountered the following frontend issue:
[paste error message, console output, or screenshot description]

Component/page affected: [name]
This occurred while: [describe action taken]

Please:
1. Inspect the relevant component(s), hooks, and API calls involved.
2. Reproduce the issue.
3. Identify whether the root cause is a rendering issue, a state-management issue, an API-integration issue, or a styling issue.
4. Apply a minimal, targeted fix consistent with the existing component patterns and Tailwind conventions already in use.
5. Do not introduce a new state-management library or restructure unrelated components.
6. Report what changed and how to manually verify the fix in the browser.
```

### DEBUG PROMPT — Backend

```
Before making any changes, inspect the existing Spring Boot codebase relevant to this issue.

I encountered the following backend issue:
[paste error/stack trace or describe unexpected API behavior]

Endpoint/service affected: [name]
This occurred while: [describe the request made / PROMPT being implemented]

Please:
1. Inspect the relevant controller, service, repository, and DTO classes.
2. Reproduce the issue (e.g., via the same request).
3. Identify the root cause — check for issues in validation, service logic, transaction boundaries, or entity mapping first.
4. Apply a minimal fix consistent with the existing layered architecture (controller/service/repository/DTO separation).
5. Do not rewrite unrelated working endpoints or services.
6. Report what changed, and provide the exact request (method/URL/body) I should use to manually verify the fix.
```

### DEBUG PROMPT — Database

```
Before making any changes, inspect the existing entity/migration files and the actual current database schema (do not assume the schema matches the entities without checking).

I encountered the following database/JPA issue:
[paste error, e.g. a migration failure, constraint violation, or mapping exception]

This occurred while: [describe action / PROMPT being implemented]

Please:
1. Inspect the relevant entity class(es) and their current migration file(s).
2. Compare against the actual current schema in the database (query it directly if needed).
3. Identify whether the issue is a migration ordering problem, an entity/schema mismatch, a missing constraint, or a data-integrity issue.
4. Propose and apply a minimal fix — prefer a new migration over editing an already-applied one, unless the database has not yet been shared/deployed anywhere.
5. Report what changed and how to verify the schema is now correct (e.g., the exact psql command to check).
```

### DEBUG PROMPT — AI

```
Before making any changes, inspect the existing AI-layer code (GeminiClient, StructuredOutputService, and the specific feature service involved).

I encountered the following AI-pipeline issue:
[describe: malformed JSON output, hallucinated content not grounded in evidence, RAG returning irrelevant/no results, embedding dimension mismatch, API error, etc.]

Feature affected: [AI Project Builder / Intelligence Explanation / Project Brain RAG / Meeting Analysis / Simulation Narration / Retrospective]
This occurred while: [describe input given / PROMPT being implemented]

Please:
1. Inspect the current prompt template and schema-validation logic for this feature.
2. If this is a structured-output issue, check whether the schema definition and the actual Gemini response shape match, and verify the current Gemini API behavior against official documentation rather than assuming.
3. If this is a hallucination/grounding issue, review whether the evidence payload actually contains what's needed and whether the prompt explicitly constrains the model to that evidence.
4. If this is a RAG relevance issue, check the embedding dimension, the similarity index, and the top-k retrieval count.
5. Apply a minimal, targeted fix — prefer prompt/schema adjustments over restructuring the AI service architecture.
6. Report what changed and how I should manually re-test it (e.g., a specific input to try again).
```

### DEBUG PROMPT — Integration

```
Before making any changes, inspect both the relevant frontend API-calling code and the corresponding backend endpoint.

I encountered the following frontend/backend integration issue:
[describe: CORS error, unexpected status code, request/response shape mismatch, auth token not being attached, etc.]

This occurred while: [describe the user action / PROMPT being implemented]

Please:
1. Inspect the frontend API client call (URL, method, headers, body) and the backend controller/DTO it targets.
2. Reproduce the issue by comparing the actual network request to what the backend expects.
3. Identify whether the mismatch is in the request shape, response shape, headers/auth, or CORS configuration.
4. Apply a minimal fix on whichever side is actually incorrect — do not change both sides speculatively.
5. Report what changed and how to verify via the browser network tab.
```

### DEBUG PROMPT — Deployment

```
Before making any changes, inspect the current production configuration files and the deployment platform's logs if accessible.

I encountered the following deployment/production issue:
[paste error / describe what fails in production but works locally]

Environment: [backend on Render/Railway / frontend on Vercel / database]
This occurred while: [describe: initial deploy, a redeploy after a change, a specific user action in production]

Please:
1. Inspect the relevant production configuration (application-prod profile, environment variables expected, CORS config, frontend production env file).
2. Compare what's configured in the hosting platform against what the application code expects.
3. Identify whether this is a missing/incorrect environment variable, a CORS mismatch, a database connectivity issue, or a build/deploy configuration issue.
4. Apply a minimal fix — prefer configuration changes over code changes unless the root cause is genuinely in application code.
5. Report what changed and how to verify in production.
```

---

## Prompt-to-Phase Coverage Matrix

Every original numbered prompt is assigned to exactly one phase. The last column lists references to prompts that live in a *different* phase (`uses` = earlier phase, `fwd` = forward reference by the source's own design). Nothing is duplicated; the referenced requirements stay where they are.

| Prompt | Title | Phase | Cross-phase references |
|---|---|---|---|
| 001 | Initialize Repository | 01 | none |
| 002 | Initialize React Frontend | 01 | none |
| 003 | Initialize Spring Boot Backend | 01 | fwd 007 (P03) (source says 'Prompt 007'; the security config is actually Prompt 008) |
| 004 | Configure PostgreSQL | 02 | uses 001 (P01) |
| 005 | Establish Frontend ↔ Backend Communication | 02 | none |
| 006 | API Conventions & Global Error Handling | 02 | none |
| 007 | User Entity & Role Enum | 03 | none |
| 008 | Spring Security Base Configuration & JWT Utility | 03 | none |
| 009 | Registration & Login Endpoints | 03 | none |
| 010 | Protected Routes & Role-Based Authorization (Backend) | 04 | none |
| 011 | Frontend Auth State, Login/Register Pages, Protected Routes | 04 | none |
| 012 | Core Entities: Project, Team/ProjectMember, Epic | 05 | none |
| 013 | Task Entity, Sprint, Milestone | 05 | none |
| 014 | Comments | 06 | none |
| 015 | Frontend: Project List, Project Detail, Epic/Task Views | 06 | none |
| 016 | Kanban Board with Drag-and-Drop | 07 | uses 013 (P05) |
| 017 | Search & Filter APIs and UI | 07 | none |
| 018 | Dependency Entity, APIs, Circular Dependency Prevention | 08 | none |
| 019 | Dependency Visualization Data Endpoint | 08 | fwd 028 (P14) (source says 'Prompt 028'; the graph frontend is actually Prompt 030, Phase 15) |
| 020 | Project Dashboard: Basic Metrics | 09 | none |
| 021 | Health Score Calculation (Deterministic) | 09 | fwd 022 (P10) |
| 022 | Workload Analysis (Deterministic) | 10 | none |
| 023 | Frontend Dashboard (Non-AI) | 10 | uses 020 (P09), 021 (P09) |
| 024 | Gemini Integration Foundation & Structured Output Utility | 11 | none |
| 025 | AI Project Builder: Generation Pipeline | 11 | fwd 026 (P12) |
| 026 | AI Project Builder: Review, Edit, Approve Workflow | 12 | uses 025 (P11) |
| 027 | AI Explanation Layer for Health Score & Risks | 13 | uses 021 (P09), 022 (P10), 024 (P11) |
| 028 | Root Cause Investigation | 14 | uses 018 (P08), 027 (P13) |
| 029 | Scope Creep Detection | 14 | uses 026 (P12), 027 (P13) |
| 030 | Dependency Graph Frontend (React Flow) | 15 | uses 019 (P08), 027 (P13), 028 (P14) |
| 031 | Critical Path Calculation (Showcase Feature) | 16 | uses 030 (P15) |
| 032 | Risk Radar Visualization | 17 | uses 027 (P13) |
| 033 | Document Upload & Storage | 18 | none |
| 034 | Text Extraction & Chunking | 18 | fwd 035 (P19) |
| 035 | Embedding Generation & pgvector Storage | 19 | uses 034 (P18) |
| 036 | Retrieval & Grounded Answer Generation | 19 | uses 024 (P11) |
| 037 | Project Brain Chat UI | 19 | none |
| 038 | Meeting Transcript Extraction | 20 | uses 026 (P12) |
| 039 | Meeting Changes Review & Apply Workflow | 20 | none |
| 040 | Deterministic Dependency Propagation Simulation | 21 | uses 018 (P08), 019 (P08), 031 (P16) |
| 041 | What-If Simulation AI Narration & UI | 21 | uses 027 (P13), 028 (P14), 029 (P14) |
| 042 | Retrospective Data Aggregation & AI Report Generation | 22 | none |
| 043 | Retrospective Frontend | 22 | none |
| 044 | Loading, Empty, and Error States Audit | 23 | none |
| 045 | Responsive & Accessibility Pass | 23 | none |
| 046 | Backend Unit & Integration Test Suite | 24 | none |
| 047 | Manual End-to-End Test Script Execution | 25 | none |
| 048 | Production Configuration | 26 | none |
| 049 | Deploy Backend, Database, and Frontend | 27 | uses 048 (P26) |
| 050 | Finalize README, Screenshots, and Demo Prep | 28 | none |

### Debugging prompts

| Debug prompt | Location |
|---|---|
| General | Debugging Prompts section (verbatim) |
| Frontend | Debugging Prompts section (verbatim) |
| Backend | Debugging Prompts section (verbatim) |
| Database | Debugging Prompts section (verbatim) |
| AI | Debugging Prompts section (verbatim) |
| Integration | Debugging Prompts section (verbatim) |
| Deployment | Debugging Prompts section (verbatim) |

## Conversion Summary

- **Original numbered prompts:** 50 (001-050), plus 7 debugging prompts (General, Frontend, Backend, Database, AI, Integration, Deployment).
- **Resulting phases:** 28 (26 required, 1 optional: Phase 16, 1 stretch: Phase 21). Average about 1.8 prompts per phase; the largest phases contain 3 prompts.
- **Grouping logic:** consecutive, closely related prompts were merged only where the later prompt's prerequisites are satisfied inside the same phase. Where a phase mixes backend and frontend work (Phases 04, 06, 10, 19, 20, 21, 22) the backend parts come first, as in the source, so a frontend part always follows the endpoints it needs. Phases 12, 13, 15, 16, 17, 24, 25, 26, 27 and 28 are single-prompt phases because each is a genuine checkpoint (transaction boundary, AI-grounding correctness, optional gating, test/verification gate, or deployment step).

### Genuine ambiguities, discrepancies and dependency concerns (flagged, none silently resolved)

- **F1.** Branding mismatch. Your brief calls the project HIVE / CORTEX; the source file says *Project Intelligence Platform* and contains neither name. Nothing was renamed. Rebranding would be a separate change.
- **F2.** Design principle relaxed by your request. The source's usage notes say never to give Antigravity multiple major tasks per prompt ('one objective per prompt, by design'). Merging prompts intentionally departs from that. Mitigation: only closely related prompts are merged, parts run in order, and each part's tests are run before the next part starts.
- **F3.** Source commit instruction superseded. The source says to commit as `PROMPT 012: ...`; it is replaced by your `prompt.txt` rule, adapted per phase (see Commit rule).
- **F4.** Prompt 001 demands an initial commit and a clean-tree check after commit. Under the never-commit rule you perform that commit; Phase 01 includes a clearly labelled adaptation, and your first commit will contain Prompts 001-003.
- **F5.** Prompt 003 vs Spring Security default behavior (Phase 01). Spring Security is a required dependency, 'no security config yet', yet `/api/v1/health` must return 200. The source does not say how to reconcile this.
- **F6.** Wrong forward references in the source: Prompt 003 says security config comes in 'Prompt 007' (actually 008); Prompt 019 says the graph frontend is 'Prompt 028' (actually 030). Preserved verbatim and annotated in the matrix.
- **F7.** Stray `**` after `ARCHITECTURE.md` in Prompts 024, 028, 039, 040, 048 (markdown typo). Preserved verbatim; harmless.
- **F8.** `ARCHITECTURE.md` and `ROADMAP.md` are referenced throughout (e.g. sections 2-14; Prompt 040 explicitly cites `ROADMAP.md`) but the source never creates them. They are assumed to exist already; the conversion relies on that.
- **F9.** Optional/stretch scope preserved. Prompt 031 ('optional under time pressure') and Prompts 040-041 ('stretch-tier', 'only proceed if ahead of schedule per ROADMAP.md') are isolated in Phases 16 and 21 so they stay optional. Prompt 040's context also assumes Prompt 031 exists; the source does not say what to do if you skipped it.
- **F10.** Order preserved strictly. Prompt 032 (Phase 17) does not depend on optional Prompt 031 (Phase 16) but stays after it to keep the original numeric order.
- **F11.** Prompt 021 (Phase 09) permits a placeholder workload factor 'pending Prompt 022' (Phase 10); the source never says the real workload analysis must later be wired into the health score.
- **F12.** Prompt 027 (Phase 13) returns a 'scope' risk category before the baseline mechanism that defines scope creep exists (Prompt 029, Phase 14). Prompt 029 may also need to hook into Prompt 026's approval code (Phase 12).
- **F13.** Prompt 030 (Phase 15) wants 'cached insight data' per task in the details panel, but no earlier prompt defines a per-task insight cache.
- **F14.** Prompt 042 (Phase 22) aggregates 'risk history', but no earlier prompt persists risk history.
- **F15.** Prompt 025 (Phase 11) restricts plan generation to project creators ('any authenticated project member who can create projects') although no project exists at generation time; its roadmap fallback (epics+tasks only) interacts with Prompt 026's review UI.
- **F16.** Choices deliberately left to the implementer in the source, preserved as such: register-returns-token or not (009), 403 vs 404 disclosure (012), exact sprint/milestone routes (013), health-score endpoint shape (021), baseline mechanism (029), transaction strategy (039), optional retrospective table (042), what is committed for `.env.production` (048).
- **F17.** Temporary endpoints (006 test endpoint, 008 debug endpoint, 010 PM-only test endpoint) are to be removed or 'noted for removal', but no later prompt (including 048 and 049) schedules a final check that they are gone before production. You may want to verify this yourself before Phase 26.
- **F18.** Local-filesystem document storage (033) is only covered by a 'production notes' remark; Prompts 048-049 do not address storage on hosts with ephemeral disks.
- **F19.** Prompt 050 refers to the README's existing 'Implemented-vs-Planned section', but Prompt 001 only creates a README placeholder; the source never says where that section is first created.
- **F20.** Manual verification steps (browser walkthroughs in 011, 015, 016, 037, 039, 047, 049, 050 and others) may not be executable by Antigravity itself. A general rule (execution rule 4) makes it report them as NOT EXECUTED with exact steps rather than claim success. This is a reporting rule that follows from your rule 9 ('never claim a test passed unless executed'), not a new requirement.

### Completeness audit

- PASS: phases cover prompts 001-050 contiguously, in original order, each assigned to exactly one phase
- PASS: each of the 50 prompts appears as exactly one labelled part in the output (50 parts found)
- PASS: 28 phase blocks found for 28 phases
- PASS: round-trip parse of the generated file reproduces all 543 original field lines of all 50 prompts exactly (verbatim, none missing, none extra)
- PASS: every prompt's Testing, Acceptance Criteria and Final Report lines are present in its phase
- PASS: all 7 debugging prompts are present verbatim in a dedicated section
- PASS: every phase block contains the execution rules, never-commit rule, testing, acceptance criteria, final report and commit checkpoint
- PASS: no suggested commit message carries a PHASE/PROMPT prefix
- PASS: forward cross-phase references in the source (not violations; identified in the matrix): 003->007, 019->028, 021->022, 025->026, 034->035
- PASS: phase numbers never decrease with prompt number, so no prompt precedes a prerequisite
- PASS: optional Phase 16 and stretch Phase 21 are never a hard prerequisite of a mandatory phase (Phases 17 and 22 state 'if you ran it')
- PASS: original ANTIGRAVITY_PROMPTS.md unchanged (sha256 30112afb80c7f6cb...)
