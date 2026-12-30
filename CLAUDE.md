# CLAUDE.md

Budgevity: voice and text expense tracking. Portfolio project, being rebuilt
from scratch (the bootcamp version is at tag v0-bootcamp).

## Where things are
- Decisions: .specs/STATE.md (AD-NNN) and docs/PLANNING.md
- What to build next: docs/ROADMAP.md

## Stack
Java 25, Spring Boot 4.2, Spring AI 2.1, PostgreSQL, Flyway.
React, TypeScript, Vite. Monorepo: backend/ and frontend/.

## Back-end commands
Run in `backend/` (PowerShell: `.\gradlew.bat`).
- Build, tests and format check: `./gradlew build`
- Tests only: `./gradlew test`
- Run on port 8080: `./gradlew bootRun` (also starts the database; `docker compose stop`, from the root, stops it)
- Docker must be running for the tests and for `bootRun`.
- Once per clone, copy `.env.example` to `.env` and set the passwords (letters and digits only).
- Recreate the local database, from the root: `docker compose down -v` (deletes its data; needed after changing a password)
- `bootRun` test, from the root: `node --test backend/bootrun.test.cjs`
- Format the code: `./gradlew spotlessApply`
- Once per clone, from the root, enable the secret hook: `git config core.hooksPath .githooks`
- Hook tests, from the root: `node --test .githooks/hooks.test.cjs`
- CI (`.github/workflows/ci.yml`) tests, from the root: `node --test .github/ci.test.cjs`

## Agent team (development, stage 12)
The main session leads: it talks to the owner, runs tlc-spec-driven, commits
and spawns only the teammates the feature needs (.claude/agents/). Teammates
build the slices, overriding the skill's "build in the main window" rule. The
skill's verifier stays outside the team, spawned without a name.

## Rules that always apply
- Modules identity, transactions, budgeting, assistant; hexagonal; domain
  without Spring or JPA.
- Every financial data access takes a UserId from the session.
- The AI never writes data; it only builds proposals.
- Tests never call the paid AI API.
- Code, comments, commits and docs in English; user-facing text and AI
  prompts in Brazilian Portuguese.
- Talk to the owner in Portuguese. The owner is learning React: explain first.
- Ask before pushing, installing anything or spending OpenAI credits.
- Never read or print secrets (.env).
