# STATE

## Decisions

### AD-001
- **Decision**: Restart the codebase from scratch in the same repository; the current code is preserved under the `v0-bootcamp` tag.
- **Reason**: The current code is a Spring AI demo with a 4-field domain, and the decisions of stages 1 to 9 will replace almost everything. A clean skeleton is born from the decisions instead of inheriting known problems.
- **Trade-off**: Discarded "evolve the current code" (constant refactoring, mixed history) and "new repository" (loses the commit history). Accepted cost: about one extra slice before having something running. Reusable: `compose.yml`, the Portuguese transcription prompt and the design of the voice flow.
- **Scope**: The whole project. The front-end repository will be decided in stages 8 and 9.
- **Date**: 2026-12-23
- **Status**: active

### AD-002
- **Decision**: Multi-user product: each user has their own account and accesses only their own data. The owner of the data is always an entity (not a loose string), to allow groups or families in the future.
- **Reason**: Authentication, authorization and data isolation are what is expected to set a backend portfolio apart, and LGPD (Brazilian data protection law) becomes truly relevant.
- **Trade-off**: Discarded "single user without login" (changes all data and queries later) and "families from the start" (roles, invitations and visibility widen the first version too much). Accepted cost: more work in v1 (sign-up, login, isolation).
- **Scope**: Data, security, API and AI (the LLM tools also respect the user).
- **Date**: 2026-12-23
- **Status**: active

### AD-003
- **Decision**: Prepare the ground for internationalization without implementing it in v1: money stored in minor units with an ISO currency code; dates in UTC with time zone and language (`pt-BR`) in the user profile; API errors as stable codes, without translated text; categories identified by key; front-end texts always through an i18n library; language of transcription, prompts and AI answers as parameters.
- **Reason**: The initial audience is Brazil, but the final vision includes other countries. These choices cost little now and avoid data migration and rewriting of texts and prompts later.
- **Trade-off**: Discarded "ignore internationalization for now", which is simpler today but forces migrating all values and redoing texts and prompts. Accepted cost: one extra currency and language field, and discipline with texts. Multi-language, multi-currency and country-specific legal rules are out of v1.
- **Scope**: Data (stage 4), API (stage 6), AI (stage 7) and front-end (stage 8).
- **Date**: 2026-12-23
- **Status**: active

### AD-004
- **Decision**: Modular monolith: one service and one deployment, with modules that have strict boundaries (users, expenses, budget, AI and voice). Each module only uses the public interface of the others, verified by an automated test. The LLM tools are a thin adapter over the use cases, never annotations on them, and the AI and voice module calls the core through an interface. An MCP server will be added later as one more input adapter, without touching the use cases.
- **Reason**: One person develops it, v1 is small and recording an expense needs a single database transaction. Strict boundaries make it cheap to extract the AI module as a separate service, or as an MCP server, when there is a reason.
- **Trade-off**: Discarded "two services from the start" (authentication between services, two deployments and writes crossing the network, too early) and "full microservices" (excessive infrastructure and risk of not finishing). Accepted cost: the portfolio shows distribution only as a possibility, and the boundaries depend on discipline and tests.
- **Scope**: All modules and the package structure. An MCP server and the extraction of the AI module go into the roadmap as future slices.
- **Date**: 2026-12-23
- **Status**: active

### AD-005
- **Decision**: Each module follows hexagonal architecture with pragmatic DDD: `domain`, `application` and `infrastructure`. The domain is rich only where there is a business rule (such as `Money` and the budget) and knows nothing about Spring or JPA. Only what the domain needs gets a port (interface), such as repositories. Modules that are just CRUD stay simple.
- **Reason**: Keeps what was good in the current code (isolated domain, repository as a port) and adds what was missing, which is rules in the domain, testable without Spring or a database. Fits the AI tool adapter and the future extraction (`AD-004`).
- **Trade-off**: Discarded vertical slices (the rule gets mixed with data access), full DDD (ceremony without return in a small domain) and classic layers (rules spread across services, the problem of the current code). Accepted cost: more classes than necessary in simple modules.
- **Scope**: All modules. Identifiers (`UUID` or strong types) are left for stage 4.
- **Date**: 2026-12-23
- **Status**: active

### AD-006
- **Decision**: Four modules: `identity` (users, sign-up, login, profile with language and time zone), `transactions` (expenses, income and categories; it was called `spending` until `AD-011`), `budgeting` (monthly budget by category and monthly summary) and `assistant` (voice, AI, natural-language questions and tool adapter). Allowed dependencies: `budgeting` uses `transactions`; `assistant` uses `transactions` and `budgeting`; all of them use `identity` only to know who the user is. There is a minimal shared kernel (`Money`, user identifier), with no business rules. Nothing depends on `assistant`.
- **Reason**: The cut follows the product concepts and leaves `assistant` as a leaf of the dependency tree, the shape that a future extraction as a service or MCP server calls for (`AD-004`).
- **Trade-off**: Discarded three modules (`finance` joining expenses and budget grows too much and is expensive to split later) and a finer cut with separate categories and summaries (ceremony without return in v1). Accepted cost: the monthly summary in `budgeting` depends on `transactions`, and that boundary must be well defined.
- **Scope**: Package structure, boundary tests, API, data model and AI. Categories live in `transactions` (decided in stage 4, `AD-010`).
- **Date**: 2026-12-23
- **Status**: active

### AD-007
- **Decision**: Stack on Java 25 (latest LTS), Spring Boot 4.2.x and Spring AI 2.1.x, with Spring Modulith 2.2.x as the candidate for the boundaries (still to be confirmed). Exact patches will be checked in the current docs via Context7 before going into the build.
- **Reason**: New project, no migration to pay for. The most recent line avoids migrating right at the start, Spring AI 2.1 requires Boot 4.2 and brings the newest MCP support, useful for the adapter planned in `AD-004`.
- **Trade-off**: Discarded Boot 4.1 with Spring AI 2.0 (one line behind, support ends earlier and the later migration touches the AI API) and Java 21 (no gain, since Boot 4.2 accepts 25). Accepted cost: versions released in November 2026, with less published material and risk of early bugs.
- **Scope**: The whole back-end. Build tool and libraries are covered by decisions 3.2 and 3.3.
- **Date**: 2026-12-23
- **Status**: active

### AD-008
- **Decision**: PostgreSQL database, running in a container in development through `compose.yml`.
- **Reason**: Native `uuid` type (stated preference for `UUID`), Row Level Security as an optional layer of per-user isolation (`AD-002`), date types with time zone (`AD-003`) and more free or cheap hosting options for a portfolio.
- **Trade-off**: Discarded MySQL (already known and with a ready compose file, but without native `uuid`, without Row Level Security and with less hosting) and embedded H2 or SQLite (not suitable for real multi-user, and testing on a database other than the real one hides bugs). Accepted cost: adjust `compose.yml` and leave the familiar database.
- **Scope**: Persistence of all modules, schema versioning, integration tests and deployment.
- **Date**: 2026-12-23
- **Status**: active

### AD-009
- **Decision**: Identifiers are `UUID` version 7 (`uuid` column in PostgreSQL), generated by the application so the domain is born with the id (the database `DEFAULT uuidv7()` is only a fallback). In Java, strong types per entity (`UserId`, `TransactionId`, `CategoryId`), as a `record` wrapping the `UUID`.
- **Reason**: A `UUID` is not guessable, which matters in a multi-user system (`AD-002`), and v7 keeps the primary key index efficient. Strong types make the compiler catch swapped ids, a real risk in the LLM tools, which receive several ids. Completes `AD-005`.
- **Trade-off**: Discarded `UUID` v4 (fragments the index, no gain), raw `UUID` in Java (accepts swapped ids without error) and sequential ids (guessable, against the stated preference). Accepted cost: one `record` per entity, conversion in the mappers and a small library to generate v7 (to be chosen in the skeleton, after consulting the documentation), since Java 25 has no generator.
- **Scope**: All entities, the schema, the API and the AI tools.
- **Date**: 2026-12-23
- **Status**: active

### AD-010
- **Decision**: Categories always belong to the user. When the account is created, the user gets a copy of the system's default list, and each category keeps its source key (such as `groceries`, or null if created by the user) for translation (`AD-003`) and so the LLM recognizes it even after a rename. In v1 the user can create, rename, inactivate and reactivate categories, and move transactions between them. A category is never deleted (except on account deletion, stage 5). Inactivating (`inactivated_at`) applies from then on: it leaves the options for new transactions, including in the AI, and old ones stay in it. Moving is optional, only to an active category of the same kind, with a confirmation that shows the count. A category's kind does not change. In the budget (`AD-012`), the share of an inactive category holds until the end of the month of inactivation and then shows as "unallocated". Categories live in the `transactions` module (`AD-006`, renamed in `AD-011`). Each category has a kind (expense or income), and the default list copied at sign-up includes both (`AD-011`).
- **Reason**: Meets the request to edit existing categories without changing what other users see, keeps the isolation of `AD-002` and always gives the LLM the user's own list. A single CRUD covers what the system ships and what the user creates.
- **Trade-off**: Discarded shared rows with a per-user override table (every query combines two tables, complexity without gain in v1), fixed system categories (do not meet the request), deleting categories (loses history) and requiring transactions to be moved before inactivating (rewrites the past and is hard to undo). Accepted cost: a new default category in the future needs a migration that copies it to existing users, and inactive categories keep showing in past months. Life cycle revised on 2026-12-24 (decision 4.10).
- **Scope**: `transactions` and `identity` modules (copy at sign-up), database, API, AI tools and roadmap (category CRUD is part of v1).
- **Date**: 2026-12-23
- **Status**: active

### AD-011
- **Decision**: Income is part of v1. A `transactions` table stores expenses and income, with a `kind` column (`EXPENSE` or `INCOME`); `amount_minor` is always positive and `kind` gives the sign. Each category has a `kind`, and the database guarantees that a transaction uses a category of the same kind, with a composite foreign key `(category_id, kind)`. The monthly budget considers only expenses (shape defined in `AD-012`). The monthly summary shows income, expenses and balance. The `spending` module is renamed to `transactions`, and the transaction date is `occurred_on` (`DATE`). Recurring income, goals and statement import remain out of v1.
- **Reason**: With income in v1, separate tables would have almost the same columns and the balance would require joining both. One table with `kind` avoids duplication, and the composite key stops, in the database, an expense in an income category.
- **Trade-off**: Discarded an expenses-only table with income in another table or module (duplication and cross-module balance) and postponing income (the user asked for it in v1). Accepted cost: larger v1 scope (entry, summary and voice with both kinds), expense-only rules (budget) filter by `kind`, and the module rename touches decisions `AD-006` and `AD-010`.
- **Scope**: v1 scope (1.3), modules, schema, API, AI (stage 7) and roadmap.
- **Date**: 2026-12-23
- **Status**: active
- **Amends**: `AD-006` (module name) and `AD-010` (categories with a kind); updates decision 1.3 in `docs/PLANNING.md`.

### AD-012
- **Decision**: The budget belongs to a month, with a total amount (limit), an optional spending goal (target, never greater than the total) and an optional split across expense categories. Tables `monthly_budgets` (user, month, total, goal, repeat) and `budget_allocations` (each category's share). The sum of the shares does not exceed the total, and the remainder shows as "unallocated". The budget registered for the month applies; without one, the most recent earlier one marked as "repeat"; with none, the user registers a new one or copies the previous month's. When changing a repeating budget, the user chooses between "this month only" (the default applies again the following month) and "this month and the next ones" (becomes the new default); in both cases past months do not change.
- **Reason**: It is the flow the product owner asked for: whoever wants simplicity enters only the total. The validity rule preserves history, needs no scheduled task and allows a different month without affecting what repeats.
- **Trade-off**: Discarded a fixed amount per category (changing it rewrites the past), one row per category and month (requires a monthly copy), amount per category with a starting month (has no monthly total) and treating the budget as available money (would duplicate income). Accepted cost: two tables, the validity rule in the domain and a slightly larger v1 scope.
- **Scope**: `budgeting` module, schema, API, AI tools and budget screen (stage 8).
- **Date**: 2026-12-24
- **Status**: active
- **Amends**: `AD-011` (budget only by category) and decision 1.3 in `docs/PLANNING.md`.

### AD-013
- **Decision**: Authentication by a session stored in PostgreSQL (Spring Session JDBC), with an `HttpOnly`, `Secure` and `SameSite` cookie that carries only a random code. No JWT in v1. With CSRF protection, code rotation at login and ending of one or all of the user's sessions. Any way of signing in ends in the same session and the same internal `UserId`, which is never the email nor an external provider's id.
- **Reason**: The product owner does not want an access token visible in the browser's requests and wants well-structured authentication already in v1. With a single back-end (`AD-004`), the session gives the browser the same protection as a BFF, with immediate revocation and less home-grown code. Leaves the door open for an identity provider next to direct login.
- **Trade-off**: Discarded short-lived JWT with refresh token, with the access token in memory or in a cookie (the JWT shows up in the inspector, and issuance, rotation and revocation would be home-grown code), a separate BFF with JWT (one more component, against `AD-004`) and an identity provider already in v1 (one more service to operate). Accepted cost: CSRF protection, one database query per request, and front-end and API on the same main domain or behind a proxy. JWT may come in later only for a mobile app or MCP server.
- **Scope**: `identity` module, schema, API (stage 6), front-end (stage 8) and deployment (stage 9).
- **Date**: 2026-12-24
- **Status**: active

### AD-014
- **Decision**: Isolation with two barriers. In the code, every access to financial data requires a `UserId`, which always comes from the session (`AD-013`), never from the URL, the request body or the LLM. In the database, Row Level Security on the tables of the `transactions` and `budgeting` modules, with the user given by a transaction-local setting; with no user set, no row shows up. The `identity` tables are outside RLS. Two database users: one only for migrations and another, without special privileges, for the application. Another user's item answers 404. v1 has a single role, with no administrator.
- **Reason**: This is financial data of several users (`AD-002`), and a forgotten `where` would leak it. The composite keys (4.10) stop mixed data from being written, but not other people's data from being read. Enabling RLS with an empty database costs less than later.
- **Trade-off**: Discarded isolation in the code only (one slip becomes a leak) and Hibernate's automatic filter with `@TenantId` (not very visible; coverage of native SQL not confirmed in the documentation). Accepted cost: two database users, configuration on every transaction and risk of data "disappearing" through misconfiguration. A superuser and, by default, the table owner bypass RLS, so the application cannot use either.
- **Scope**: Schema and migrations, repositories, API, AI tools, `compose.yml`, deployment and tests (two users trying to read, change and delete each other's data, and a test that proves RLS without a `where`).
- **Date**: 2026-12-24
- **Status**: active

### AD-015
- **Decision**: English for everything on the development side: identifiers (code, database, API), comments, commit messages and documentation. What the product's user sees and the AI prompts (system and transcription) stay in Brazilian Portuguese (decision 1.5, `AD-003`).
- **Reason**: The project is also a portfolio, and in English it can be read for international job openings. Before the skeleton is the cheapest moment to adopt it.
- **Trade-off**: Discarded English identifiers with Portuguese commits and docs (two languages mixed in the repository) and everything in Portuguese (hybrid names, and contradicts the names already decided). Accepted cost: more effort to write, and translating the existing documents.
- **Scope**: The whole repository. Brings forward the language part of stage 9.
- **Date**: 2026-12-24
- **Status**: active

### AD-016
- **Decision**: JSON conventions: money as a decimal number with its currency (`{"amount": 12.50, "currency": "BRL"}`), in requests and responses. The back-end reads it straight into `BigDecimal`, never `double`; more decimal places than the currency allows is an error, with no silent rounding; the front-end only displays and sends amounts, and every total comes from the API. Fields in `camelCase`, plural resources, ISO 8601 dates (`2026-12-24`, `2026-12-24T15:30:00Z`), `UUID` as text and enums in upper case.
- **Reason**: The product owner prefers the most natural and, for an application of this size, usual format. Totals are computed by the back-end, so JavaScript floating point is not used in calculations.
- **Trade-off**: Discarded integer in minor units (same as the database, but the front-end converts both ways) and decimal string (no floating point, but parsing on both ends). Accepted cost: conversion in the mappers to the minor units of the database (4.3) and discipline in the front-end. Changing the format later breaks the contract and calls for a new API version.
- **Scope**: API, front-end and the data exported or exchanged as JSON.
- **Date**: 2026-12-24
- **Status**: active

### AD-017
- **Decision**: API errors use `ProblemDetail` (RFC 9457) with a stable `code` field and, for validation, an `errors` list of `{field, code}`. `title` and `detail` are in English, for developers; the front-end picks the user's text by `code`. Unexpected errors answer 500 without exposing internal details.
- **Reason**: It is the market standard, Spring produces it natively and it accepts extra fields. Stable codes without translated text follow `AD-003`.
- **Trade-off**: Discarded using only `type` as the code (the front-end would compare URLs) and a custom envelope (Spring's own errors would have to be converted, and nobody outside knows the format). Accepted cost: fields the front-end barely uses (`type`, `title`). Changing the envelope later breaks the contract.
- **Scope**: All API endpoints and the front-end.
- **Date**: 2026-12-24
- **Status**: active

### AD-018
- **Decision**: Page-number pagination on the transaction list (`?page=0&size=20`), default size 20, maximum 100, fixed order from newest to oldest with `id` as tiebreaker. Response in the Spring Data `PagedModel` shape (`content` plus `page` with `size`, `number`, `totalElements`, `totalPages`). Categories and budgets are not paginated.
- **Reason**: Personal finance volume with date and category filters; simple, shows the total, allows jumping between pages and Spring Data supports it out of the box.
- **Trade-off**: Discarded cursor pagination (no total or page jump, and more code) and no pagination with a mandatory period filter (a large period could return too much). Accepted cost: an item may repeat if a transaction is created while browsing, and distant pages get slower. Changing the style later breaks the contract.
- **Scope**: API list endpoints and the front-end.
- **Date**: 2026-12-24
- **Status**: active

### AD-019
- **Decision**: The AI never writes data. The assistant's tools only read or build proposals; the front-end shows the proposal as a card (confirm, edit, cancel) and, on confirmation, calls the same endpoints as manual entry. The server keeps no pending proposal. For changes and deletions, the card shows the real item read from the database, not the model's text.
- **Reason**: The model can get values wrong or receive malicious input. With no write tool, confirmation is enforced by code (decisions 1.3 and 5.8), validation is the same as manual entry and there is no pending state to expire or clean.
- **Trade-off**: Discarded a proposal stored on the server with a confirmation endpoint (atomic and no repeat on double click, but one more table, expiry and cleanup) and confirmation by conversation (the model would decide whether the user confirmed). Accepted cost: creating a category and a transaction takes two calls, so the category may remain if the second fails.
- **Scope**: `assistant` module, API (stage 7 endpoints), front-end (stage 8) and the MCP adapter later.
- **Date**: 2026-12-26
- **Status**: active

### AD-020
- **Decision**: The front-end is built with React and TypeScript. How the project is created and which libraries it uses are separate stage 8 decisions.
- **Reason**: The product owner wants one of the most used and most requested technologies in current hiring processes, which matters for a portfolio project.
- **Trade-off**: Discarded Angular (recommended: router, forms and HTTP client built in, and a structure familiar to a Spring developer) and Vue (easier to learn in the assistant's judgment). Accepted cost: the owner knows little React and has to learn it, and routing, data fetching and forms are libraries chosen one by one. Changing later means rewriting the front-end.
- **Scope**: The whole front-end.
- **Date**: 2026-12-26
- **Status**: active

### AD-021
- **Decision**: The front-end is a single-page application created with Vite (React and TypeScript), with React Router used as a library, not as a framework. The build output is static files.
- **Reason**: The owner is new to React, and few, visible pieces help to learn it before any framework conventions. The app sits behind login, so server rendering brings no gain.
- **Trade-off**: Discarded React Router framework mode in SPA mode (closer to the official recommendation of using a framework, but more conventions to learn at once) and Next.js (its main features revolve around its own server, a role Spring already has here). Accepted cost: more pieces chosen and assembled by hand.
- **Scope**: The whole front-end and its build and deployment.
- **Date**: 2026-12-26
- **Status**: active

### AD-022
- **Decision**: The front-end reads and writes API data with TanStack Query (cache, loading and error states, invalidation after a write). React Router handles navigation only, without loaders or actions for data.
- **Reason**: A write in one place changes several screens (list, monthly summary, budget), and invalidating cached queries covers that.
- **Trade-off**: Discarded React Router loaders and actions (ties data to routes and fits "confirm all" poorly) and plain `fetch` in `useEffect` (cache, errors and repetition written by hand). Accepted cost: one more library to learn and deciding what to invalidate. Changing later means reviewing every screen that reads data.
- **Scope**: All front-end screens that talk to the API.
- **Date**: 2026-12-26
- **Status**: active

### AD-023
- **Decision**: Front-end components from shadcn/ui, styled with Tailwind CSS. The component code is copied into the project.
- **Reason**: The app gets its own look, which counts for a portfolio, and the owner can read and change the component code while learning.
- **Trade-off**: Discarded Material UI (ready components, but a Material Design look that is hard to leave) and CSS Modules with own components (accessible dialogs and pickers by hand, much slower v1). Accepted cost: maintaining the copied code and learning Tailwind classes. Changing later means redoing the look of every screen.
- **Scope**: All front-end screens. The visual direction is a separate decision.
- **Date**: 2026-12-26
- **Status**: active

### AD-024
- **Decision**: One repository (monorepo) for back-end and front-end, in `backend/` and `frontend/`. Project documents (`docs/`, `.specs/`) stay at the root.
- **Reason**: One person develops it and most features touch both sides, so one commit changes the API and the screen together, CI can detect outdated generated API types (decision 8.4), and a portfolio reader finds everything in one place. The front-end stays separate because it only talks to the back-end through the REST API (`AD-021`).
- **Trade-off**: Discarded two repositories (an API change becomes two commits and two PRs, and the front-end must fetch the OpenAPI document from elsewhere) and back-end at the root with a `frontend/` subfolder (lopsided structure). Accepted cost: CI must run only the side that changed, and Gradle and npm live in the same repository. Changing later means redoing CI and deployment.
- **Scope**: Repository layout, CI, branching and deployment.
- **Date**: 2026-12-26
- **Status**: active

### AD-025
- **Decision**: Back-end tests on two levels besides the boundary tests (decision 3.3): unit tests of the domain without Spring or a database, and integration tests against a real PostgreSQL started by Testcontainers (`@ServiceConnection`). The AI is a fake model in these tests (decision 7.8). No coverage percentage target: each requirement has a test that proves it.
- **Reason**: Row Level Security (`AD-014`), composite keys and Flyway migrations can only be proven on the real database.
- **Trade-off**: Discarded H2 (no PostgreSQL RLS, and SQL may pass in tests and fail in production) and unit tests with mocks only (leave database, security and configuration untested). Accepted cost: Docker must be running and integration tests are slower. Changing later means rewriting the integration tests.
- **Scope**: All back-end modules and CI.
- **Date**: 2026-12-26
- **Status**: active

### AD-026
- **Decision**: The tables of all modules live in one PostgreSQL schema, with a single Flyway migration history.
- **Reason**: One developer and one deployment (`AD-004`). Spring Modulith already protects the module boundaries in the code, and one schema keeps the grants, the composite keys across modules (decision 4.10) and the migrations simple.
- **Trade-off**: Discarded one schema per module (boundaries visible in the database and an easier extraction, but grants and configuration per schema). Accepted cost: the database does not show which module owns a table, and splitting later means moving every table.
- **Scope**: Schema and migrations of all modules, database users.
- **Date**: 2026-12-29
- **Status**: active

## Handoff

- **Feature**: continuous-integration (roadmap 1.3), `.specs/features/continuous-integration/`
- **Phase / Slice**: Execute; spec and the three actions on GitHub approved on 2026-12-30 (push and pull request of this branch, trial pull request, repository settings); S1 done, S2 next
- **Completed**: feature 1.2 merged (pull request 4)
- **In-progress** (file:line): none
- **Next step**: see the checks pass on Linux in the pull request, then build S2
- **Blockers**: none
- **Uncommitted files**: none
- **Branch**: feat/continuous-integration
