# Back-end Skeleton Specification

**Approved**: 2026-12-28 - user: "aprovo a spec, pode começar"

## Problem Statement

The repository still holds the bootcamp demo, which contradicts most of the decisions of stages 1 to 9. Feature 1.1 (`docs/ROADMAP.md`) replaces it with an empty back-end in `backend/` whose module and layer boundaries are enforced by the build, so every later feature starts inside them.

## Goals

- [ ] The application in `backend/` starts on a machine with only Java 25, with no database and no secrets.
- [ ] A boundary or formatting violation makes the build fail.

## Out of Scope

| Feature | Reason |
| --- | --- |
| Database, driver, Flyway, new `compose.yml`, `spring-boot-starter-data-jpa` | Feature 1.2 (decision 3.7 allows postponing data-jpa) |
| Lombok | Used only in persistence (decision 3.4), which does not exist yet |
| `Money`, `UserId` and other shared-kernel types | Come with the first feature that uses them |
| Actuator, `/api/v1`, `ProblemDetail`, OpenAPI | Feature 1.4 (decision 3.7) |
| Spring Security, Spring AI, Testcontainers | Come with their features (decision 3.7) |
| Continuous integration, Dependabot | Feature 1.3 |
| README | Feature 6.3 |

---

## Must never

| # | Must never | Criterion |
| --- | --- | --- |
| N1 | The build passes with a violation between modules, or with Spring or JPA in a domain | SKEL-05, SKEL-06, SKEL-07, SKEL-08 |
| N2 | A boundary test passes without checking anything because the modules are still empty | SKEL-10 |
| N3 | A secret enters git | SKEL-14 |
| N4 | The bootcamp version is lost | SKEL-15 |

## External behavior

None - the feature calls no third party.

## Assumptions & Open Questions

Only what no quoted reply settles.

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --- | --- | --- | --- |

**Open questions:** none - all resolved above.

## Answers

- Q1 The 4 bootcamp audio recordings: "Remover (Recommended)" - criteria SKEL-02
- Q2 Push the `v0-bootcamp` tag to GitHub: "Sim, enviar (Recommended)" - criteria SKEL-15
- Q3 What must never happen (four items proposed): "A lista está boa (Recommended)" - criteria SKEL-05, SKEL-06, SKEL-07, SKEL-08, SKEL-10, SKEL-14, SKEL-15
- Q4 Contents of `.env.example`: "Só comentário (Recommended)" - criteria SKEL-13

## User Stories

### P1: A back-end that starts and protects its boundaries ⭐ MVP

**User Story**: As the developer, I want an empty back-end with enforced boundaries so that each later feature is built inside the architecture decided.

**Why P1**: Every other feature depends on it.

**Acceptance Criteria**:

1. **SKEL-01** The back-end SHALL be a Gradle project with Kotlin DSL in `backend/`, with a Java 25 toolchain, Spring Boot 4.2.x and group `com.budgevity`.
2. **SKEL-02** The repository SHALL hold none of the bootcamp code: the root `src/` (including the audio recordings), the root Gradle files and the MySQL `compose.yml` are removed.
3. **SKEL-03** WHEN `./gradlew bootRun` runs in `backend/` with no database and no project environment variables THEN the application SHALL start and listen on port 8080.
4. **SKEL-04** The back-end SHALL declare the modules `identity`, `transactions`, `budgeting` and `assistant` under `com.budgevity`, each with `domain`, `application` and `infrastructure` packages.
5. **SKEL-05** IF a module uses an internal type of another module THEN the build SHALL fail.
6. **SKEL-06** IF a module depends on a module that `AD-006` does not allow THEN the build SHALL fail.
7. **SKEL-07** IF modules depend on each other in a cycle THEN the build SHALL fail.
8. **SKEL-08** IF a type in a `domain` package depends on Spring or JPA THEN the build SHALL fail.
9. **SKEL-09** IF a `domain` package depends on `application` or `infrastructure`, or `application` depends on `infrastructure`, THEN the build SHALL fail.
10. **SKEL-10** The test suite SHALL show each boundary rule (SKEL-05 to SKEL-09) rejecting a deliberately violating example.
11. **SKEL-11** IF a Java file differs from the `palantir-java-format` style THEN `./gradlew build` SHALL fail.
12. **SKEL-12** WHEN the tests run THEN Gradle SHALL print the name and result of each test.
13. **SKEL-13** The repository SHALL hold a `.env.example` at the root with only comments that explain how to use it.
14. **SKEL-14** IF a commit includes a `.env` file THEN the pre-commit hook SHALL refuse it.
15. **SKEL-15** The `origin` remote SHALL hold the tag `v0-bootcamp` pointing to commit `029acdf`.
16. **SKEL-16** The `CLAUDE.md` file SHALL list the back-end build, test, run and format commands.
17. **SKEL-17** The repository SHALL hold back-end rules in `.claude/rules/` with a `paths:` entry limited to `backend/`.

**Independent Test**: In `backend/`, `./gradlew build` passes and lists each test; `./gradlew bootRun` starts the application.

Implicit-requirement dimensions: all N/A for this scope (no input, data, authentication, external call or state).

## Sources

- `docs/ROADMAP.md` 1.1 - goal and completion criterion
- `.specs/STATE.md` AD-001, AD-004, AD-005, AD-006, AD-007, AD-024
- `docs/PLANNING.md` 3.1 to 3.7, 5.5, 9.12, 11.6

## Execution plan

- [x] **S1** A new back-end starts and the bootcamp code is gone - SKEL-01, SKEL-02, SKEL-03, SKEL-12, SKEL-15
- [x] **S2** Modules and boundary rules fail the build on violation - SKEL-04..10
- [x] **S3** Formatting, `.env.example`, secret refusal, commands and rules - SKEL-11, SKEL-13, SKEL-14, SKEL-16, SKEL-17

**Slice gate**: `cd backend && ./gradlew test`
**Run backend**: `cd backend && ./gradlew test --rerun-tasks`
**Run hooks**: `node --test --test-reporter=spec .githooks/hooks.test.cjs`
**Run format**: `cd backend && f=src/main/java/com/budgevity/BadlyFormatted.java && printf 'package com.budgevity; class BadlyFormatted{   }\n' > $f; if ./gradlew build -x test 2>&1 | grep -q "Execution failed for task ':spotlessJavaCheck'"; then r=0; echo 'PASS SKEL-11 a badly formatted file fails the build'; else r=1; fi; rm -f $f; exit $r`
**Run remote**: `git ls-remote --tags origin v0-bootcamp | grep -q '^029acdf' && echo 'PASS SKEL-15 origin holds v0-bootcamp at 029acdf'`
**Build**: `if [ -d backend ]; then cd backend; fi; ./gradlew build`
