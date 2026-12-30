# Database Specification

**Approved**: 2026-12-29 - user: "Aprovado, pode baixar e começar a construir"

## Problem Statement

The back-end has no database, and every feature from sign-up on stores data. Feature 1.2 (`docs/ROADMAP.md`) adds PostgreSQL with a versioned schema and two database users, so that the Row Level Security of `AD-014` can work from the first table.

## Goals

- [ ] `./gradlew bootRun` brings up the database and the application with one command.
- [ ] The application can read and write data but cannot change the schema or bypass Row Level Security.

## Out of Scope

| Feature | Reason |
| --- | --- |
| Business tables (users, categories, transactions, budgets) | Each comes with its feature |
| Row Level Security policies and the per-transaction user setting | Feature 3.1, with the first financial table |
| `Money`, `UserId`, UUID v7 library, Lombok | Come with the first entity |
| Automatic test that every financial table has Row Level Security | Feature 3.1, noted in `docs/ROADMAP.md` |
| Health endpoint | Feature 1.4 |
| Tests in GitHub Actions | Feature 1.3 |
| Production database, backups | Predefined for publishing (decision 9.9) |

---

## Must never

| # | Must never | Criterion |
| --- | --- | --- |
| N1 | The application connects as a superuser, as the owner of the tables or as a user that bypasses Row Level Security | DB-06, DB-07, DB-08 |
| N2 | The application user creates, alters or drops tables | DB-09 |
| N3 | A real password enters git or shows in the logs | DB-17, DB-18, DB-19, DB-22 |
| N4 | The application starts with a missing password, or with a pending or broken migration | DB-04, DB-13, DB-14, DB-15 |

## External behavior

| Behavior relied on | Verified by | Evidence |
| --- | --- | --- |
| Spring Boot runs `docker compose up --detach --wait`, and builds no connection from a service labeled `org.springframework.boot.ignore` | doc | Source of v4.2.1, read 2026-12-29: `DockerComposeLifecycleManager.java`, `DockerCliCommand.java` in https://github.com/spring-projects/spring-boot/tree/v4.2.1/core/spring-boot-docker-compose |
| Superusers and `BYPASSRLS` roles always bypass Row Level Security; table owners do by default | doc | https://www.postgresql.org/docs/current/ddl-rowsecurity.html |
| The `postgres` image creates `POSTGRES_USER` as a superuser and runs its init scripts only on an empty data directory | doc | https://hub.docker.com/_/postgres |
| Default privileges apply only to objects created later, by the role they name | doc | https://www.postgresql.org/docs/current/sql-alterdefaultprivileges.html |

## Assumptions & Open Questions

Only what no quoted reply settles.

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --- | --- | --- | --- |

**Open questions:** none - all resolved above.

## Answers

- Q1 PostgreSQL version: "PostgreSQL 18 (Recommended)" - criteria DB-01
- Q2 How the database starts in development: "Automático no bootRun" - criteria DB-01
- Q3 Where the tables of the modules live: "Um schema só (Recommended)" - criteria DB-10 / AD-026
- Q4 What must never happen (four items proposed): "A lista está boa (Recommended)" - criteria DB-04, DB-06, DB-07, DB-08, DB-09, DB-13, DB-14, DB-15, DB-17, DB-18, DB-19
- Q5 Names of the `.env` variables, `DB_ADMIN_PASSWORD`, `DB_MIGRATION_PASSWORD` and `DB_APP_PASSWORD` proposed: "Aprovado, pode baixar e começar a construir" - criteria DB-04, DB-17
- Q6 After the security review, the application refuses the password `change-me`: "Aprovado, pode incluir os três" - criteria DB-21
- Q7 After the security review, the commit hook blocks a real password in `.env.example`: "Aprovado, pode incluir os três" - criteria DB-22
- Q8 After the security review, a rule requires Row Level Security for new financial tables, with an automatic test noted in feature 3.1: "Aprovado, pode incluir os três" - criteria DB-23 / Out of Scope

## User Stories

### P1: A database that starts with the application ⭐ MVP

**User Story**: As the developer, I want the database to start with the application so that I run one command and keep my data between runs.

**Why P1**: Every feature that stores data depends on it.

**Acceptance Criteria**:

1. **DB-01** WHEN `./gradlew bootRun` runs in `backend/` with Docker running and `.env` filled in THEN the application SHALL start the PostgreSQL 18 of the root `compose.yml` and listen on port 8080.
2. **DB-02** The `compose.yml` file SHALL publish the database port only on `127.0.0.1`.
3. **DB-03** WHEN the application stops and starts again THEN the data written before SHALL still be in the database.
4. **DB-04** IF a database password is missing THEN the application SHALL not start and SHALL name the missing variable (`DB_ADMIN_PASSWORD`, `DB_MIGRATION_PASSWORD` or `DB_APP_PASSWORD`).
5. **DB-05** IF the database cannot be reached THEN the application SHALL not start.

**Independent Test**: With Docker running and `.env` filled in, `./gradlew bootRun` starts, and `docker compose ps` shows the database.

### P1: Two database users ⭐ MVP

**User Story**: As the developer, I want the application to use a user without special privileges so that Row Level Security applies to it.

**Why P1**: Without it the isolation of `AD-014` fails without any error.

**Acceptance Criteria**:

1. **DB-06** The application SHALL apply migrations as the migration user and run every other query as the application user.
2. **DB-07** The application user SHALL be neither a superuser nor `BYPASSRLS`, and own no table.
3. **DB-08** IF the application is configured with a database user that is a superuser, has `BYPASSRLS` or owns a table THEN the application SHALL not start.
4. **DB-09** IF the application user tries to create, alter or drop a table THEN the database SHALL refuse it.
5. **DB-10** WHEN a migration creates a table in the single application schema THEN the application user SHALL be able to select, insert, update and delete its rows with no extra grant.
6. **DB-11** WHILE a table has Row Level Security enabled and no policy, the database SHALL return none of its rows to the application user.
7. **DB-12** IF the application user tries to read or change the migration history THEN the database SHALL refuse it.

**Independent Test**: The integration tests connect as each user to a real PostgreSQL 18.

### P1: Versioned schema ⭐ MVP

**User Story**: As the developer, I want the schema to change only through migrations so that every database reaches the same state.

**Why P1**: Changing how the schema evolves after there are tables costs much more.

**Acceptance Criteria**:

1. **DB-13** WHEN the application starts with pending migrations THEN it SHALL apply all of them before it accepts requests.
2. **DB-14** IF a migration fails THEN the application SHALL not start.
3. **DB-15** IF the file of an already applied migration was changed THEN the application SHALL not start.
4. **DB-16** The application SHALL never create or change tables through Hibernate (`ddl-auto=validate`).

**Independent Test**: The integration tests start the application against good, broken and changed migrations.

### P1: Passwords stay out of the repository ⭐ MVP

**User Story**: As the developer, I want to know which variables to fill in so that I set up a clone without exposing a password.

**Why P1**: The repository is public.

**Acceptance Criteria**:

1. **DB-17** The `.env.example` file SHALL name `DB_ADMIN_PASSWORD`, `DB_MIGRATION_PASSWORD` and `DB_APP_PASSWORD`, the variables that `compose.yml` and the application require, each with the dummy value `change-me`.
2. **DB-18** The `compose.yml` file, the application configuration and the database init script SHALL hold no password and no default for one.
3. **DB-19** WHEN the application starts, or fails to connect, THEN its logs SHALL not contain any database password.
4. **DB-20** The `CLAUDE.md` file SHALL say that Docker must be running, that `.env` comes from `.env.example`, and how to recreate the local database.
5. **DB-21** IF a database password has the dummy value `change-me` THEN the application SHALL not start, SHALL name the variable and SHALL not create the local database.
6. **DB-22** IF a commit puts a database password other than `change-me` in `.env.example` THEN the pre-commit hook SHALL refuse it without printing the value.
7. **DB-23** The back-end rules in `.claude/rules/backend.md` SHALL require Row Level Security for new tables with financial data, and forbid views and functions that bypass it.

**Independent Test**: Follow `CLAUDE.md` on a clean clone.

Implicit-requirement dimensions: failure states DB-04, DB-05, DB-08, DB-14, DB-15; auth boundaries DB-06 to DB-12; data lifecycle DB-03; remaining dimensions N/A for this scope (no user input, endpoint or business state).

## Sources

- `docs/ROADMAP.md` 1.2 - goal, completion criterion and the three checks of 1.1 to replace (SKEL-02, SKEL-03, SKEL-13)
- `.specs/STATE.md` AD-008, AD-014, AD-025, AD-026
- `docs/PLANNING.md` 3.7, 4.2, 5.5, 12.1, 12.2

## Execution plan

- [x] **S1** The application starts on a PostgreSQL 18 with both users and applies migrations; the integration tests use the same init script as `compose.yml` - DB-06, DB-07, DB-09, DB-10, DB-11, DB-12, DB-13, DB-16
- [x] **S2** `bootRun` starts the database, with `.env` and its documentation - DB-01, DB-02, DB-03, DB-17, DB-18, DB-20
- [x] **S3** The application refuses to start in an unsafe or broken state - DB-04, DB-05, DB-08, DB-14, DB-15, DB-19

**Slice gate**: `cd backend && ./gradlew test`
**Run backend**: `cd backend && ./gradlew test --rerun-tasks`
**Run bootrun**: `node --test --test-reporter=spec backend/bootrun.test.cjs`
**Run hooks**: `node --test --test-reporter=spec .githooks/hooks.test.cjs`
**Build**: `cd backend && ./gradlew build`
