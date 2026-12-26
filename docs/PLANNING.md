# Rebuild planning

Decisions that are hard to reverse live in `.specs/STATE.md` (`AD-NNN`). The others go here, one line each, together with the deferred ones.

## Stages

- [x] Stage 0. Assessment — done
- [x] Stage 1. Product and scope — done
- [x] Stage 2. Architecture — done
- [x] Stage 3. Backend — done
- [x] Stage 4. Data — done
- [x] Stage 5. Security — done
- [x] Stage 6. API — done
- [x] Stage 7. Artificial intelligence — done
- [x] Stage 8. Front-end — done
- [ ] Stage 9. Quality, delivery and way of working — pending
- [ ] Stage 10. Roadmap — pending
- [ ] Stage 11. Claude Code setup — pending
- [ ] Stage 12. Development (tlc-spec-driven) — pending

## Minor decisions

- 0.1 (2026-12-23): current version frozen, not kept running. Local tag `v0-bootcamp` on commit 029acdf. The OpenAI models will not be replaced now (TTS shuts down on 2027-01-06, chat on 01-14, transcription on 02-26).
- 0.2 (2026-12-23): restart the codebase from scratch in this repository. See AD-001.
- 1.1 (2026-12-23): multi-user product with isolated data. See AD-002.
- 1.2 (2026-12-23): the product focuses on recording expenses without friction, by voice. Per-category budget and understanding one's spending are an evolution, and v1 may combine the best of the three ideas. The exact cut is made in decision 1.3.
- 1.3 (2026-12-23): v1 = sign-up and login; record an expense by voice or text with confirmation before saving; edit and delete; list with date and category filters; categories; monthly summary by category; monthly budget ("spent X of Y", no alerts; shape in 4.8); natural-language questions about spending, with numbers computed by the code. The final vision of the product is the full version (option C).
- 1.5 (2026-12-23): the initial audience is people in Brazil, with the product in Brazilian Portuguese. Internationalization is a future goal: prepare the ground without implementing it. See AD-003.
- 1.4 (2026-12-23): the product name is **Budgevity**, in English and used in the repository, package and interface. TalkBudget and Budgetly were discarded because apps with those names already exist. A web search found no product called Budgevity, but it does not cover trademark registration: before publishing, search INPI (Brazilian trademark office) and check domain and app stores. If there is a conflict, the name changes.
- 2.1 (2026-12-23): modular monolith, with the AI tools as an adapter and MCP as a future adapter. See AD-004.
- 2.2 (2026-12-23): hexagonal per module with pragmatic DDD. See AD-005.
- 2.3 (2026-12-23): four modules (`identity`, `spending`, `budgeting`, `assistant`). See AD-006.
- 3.1 (2026-12-23): Java 25, Spring Boot 4.2.x and Spring AI 2.1.x. See AD-007.
- 3.2 (2026-12-23): build with Gradle and Kotlin DSL (`build.gradle.kts`). Maven and Groovy DSL discarded. Gradle and plugin versions: confirm in the current docs when creating the skeleton.
- 3.3 (2026-12-23): boundaries verified with Spring Modulith (between modules: cycles, access to internal types, `allowedDependencies`) plus ArchUnit (internal rules, such as a domain without Spring or JPA). Modulith only, ArchUnit only and manual review discarded. ArchUnit may come in only with the first slice that has a real domain. Convention: module = package right below the root package, public API in the base package.
- 3.4 (2026-12-23): Lombok kept only in `infrastructure/persistence` (JPA entities), without `@Data` on entities. Domain without Lombok. `record` for DTOs and wherever it makes sense (such as `Money`). No Lombok in the whole codebase and no Lombok at all were discarded.
- 3.5 (2026-12-23): manual mapping between entity, domain and DTO, with one test per mapper. MapStruct discarded; reconsider if the mappers go beyond about 10 and become pure repetition.
- 3.6 (2026-12-23): `groupId` and root package `com.budgevity` (modules in `com.budgevity.identity`, `spending`, `budgeting` and `assistant`). If the product name changes (1.4), the rename is mechanical and Modulith flags whatever is left behind.
- 3.7 (2026-12-23): lean skeleton. In now: web, validation, data-jpa (no database or driver), Modulith (core and test), ArchUnit, Lombok (persistence only) and starter-test. Each remaining library comes in with its stage's decision: database, driver, Flyway and `docker-compose` (4), Security (5), springdoc and error format (6), Spring AI and the OpenAI starter (7), Testcontainers and Actuator (9). Note: `data-jpa` without a driver does not start the application; the first skeleton may postpone the starter until stage 4.
- 4.1 (2026-12-23): PostgreSQL in a container for development. See AD-008.
- 4.2 (2026-12-23): schema versioned with Flyway in plain SQL (`db/migration`, `V<n>__name.sql`), with `spring.jpa.hibernate.ddl-auto=validate`. Liquibase and `ddl-auto=update` discarded. Dependencies: `spring-boot-starter-flyway` and `flyway-database-postgresql` (they come in with the database, in the first slice).
- 4.3 (2026-12-23): money as `BIGINT` in minor units plus an ISO currency `CHAR(3)`. The shared-kernel `Money` is `record Money(long amountMinor, Currency currency)` and offers calculation in `BigDecimal` (percentages, divisions) with explicit rounding. Details AD-003. `NUMERIC` with `BigDecimal` everywhere discarded (it would contradict AD-003); researched in Stripe, PostgreSQL and JSR 354.
- 4.4 (2026-12-23): expense day as `DATE` (`occurred_on`, `LocalDate`, in the user's calendar); creation and update as `TIMESTAMPTZ` (`created_at`, `updated_at`, `Instant`). `TIMESTAMPTZ` for everything discarded; the time of an expense can be added later by migration. `Clock` injected so tests can fix the date. Details AD-003.
- 4.5 (2026-12-23): `UUID` v7 with strong types in the domain. See AD-009.
- 4.6 (2026-12-23): categories always belong to the user, copied from the default list at sign-up; v1 with create, rename, inactivate and move transactions (revised in 4.10). See AD-010. Adds category CRUD to the 1.3 scope.
- 4.7 (2026-12-23): income is part of v1, with a `transactions` table and `kind`. See AD-011. Updates 1.3 (v1 now includes income and the balance in the monthly summary) and renames the `spending` module to `transactions`. Recurring income, goals and statement import remain out.
- 4.8 (2026-12-24): monthly budget with a total, an optional spending goal and an optional split by category. See AD-012. Updates 1.3.
- 4.9 (2026-12-24): real deletion (`DELETE`) for transactions and budgets (categories are inactivated, see 4.10), always with a confirmation that shows the exact item, including when requested from the AI (which only deletes transactions, see 5.8). Soft delete (`deleted_at`) and a history table discarded; a trash bin can be added later by migration. Account deletion: stage 5.
- 4.10 (2026-12-24): composite foreign keys with `user_id`, also across modules (such as `(user_id, category_id, kind)`), so the database refuses to mix data between users; the code also checks the owner. Keys only inside the module and simple keys discarded. A category is not deleted, only inactivated, with optional moving of transactions: see AD-010. Row Level Security: evaluate in stage 5.
- 5.1 (2026-12-24): session stored in PostgreSQL with an `HttpOnly` cookie, no JWT in v1. See AD-013.
- 5.2 (2026-12-24): v1 sign-in is by email and password, with email confirmation to activate the account and password recovery through a single-use, short-lived link (changing the password ends all sessions). The credential is kept apart from the user data, to accept a password, an external provider or both; accounts are never merged just by email without confirmation. Google already in v1 and Google only discarded. Adds confirmation and recovery to the 1.3 scope. In development, a local fake mailbox.
- 5.3 (2026-12-24): password hashed with Argon2id (algorithm stored along with the hash, so it can be changed later), 15 to 128 characters, spaces and accents allowed, no composition rules and no periodic change. At sign-up and password change, leaked passwords are blocked through Have I Been Pwned (only the first 5 characters of a hash of the password leave the system), with a local list of common passwords if the service is down. The screen allows pasting, using a password manager and showing the password. A minimum of 8 and bcrypt with composition rules discarded (NIST SP 800-63B-4 and OWASP). Argon2id library: choose in the slice, after consulting the docs.
- 5.4 (2026-12-24): isolation by a mandatory `UserId` in the code plus Row Level Security on the financial tables; no administrator role in v1. See AD-014.
- 5.5 (2026-12-24): secrets in environment variables, with a local `.env` outside Git and a versioned `.env.example` holding only names and dummy values. No default value: if a secret is missing, the application does not start and says its name. Different keys for development and production, with a spending limit at OpenAI if the account allows it. Logs never record secrets, passwords, cookies, audio or the spoken text. If one leaks, replace the key first. A secrets vault and encrypted secrets in the repository discarded.
- 5.6 (2026-12-24): abuse limits with counters in PostgreSQL, behind an interface so Redis can replace it in the future. Initial values, in configuration: login with 5 consecutive failures per account causes a 1-minute wait, doubling up to 15, with no permanent lock; 3 emails per hour per address for sign-up, confirmation and recovery; a per-IP limit on both (value to be set in the slice); AI and voice with 50 requests per day per user, audio up to 60 seconds and text up to 500 characters; a daily system-wide cap on AI spending, which pauses the AI and keeps manual entry. Excess gets a 429 with the waiting time. Login, sign-up and recovery do not reveal whether the email exists. No CAPTCHA in v1. In-memory counters and Redis already in v1 discarded. Candidate: Bucket4j (Boot 4.2 support to be confirmed in the slice; otherwise, our own table).
- 5.7 (2026-12-24): account deletion is immediate and permanent, asking for the password again, offering to download the data first, ending the sessions and sending a confirmation email. Export of transactions, categories and budgets is part of v1 (adds to 1.3). Audio is never stored, and the transcription is not kept, only the confirmed transaction. OpenAI receives the minimum, without name or email, with `store=false`. Privacy notice at sign-up and consent before the first use of voice or AI; whoever declines uses manual entry. Deactivation with a 7-day window and anonymization discarded.
- 5.8 (2026-12-24): the AI is only for financial operations. It can record, change and delete transactions, always with confirmation; summarize and answer questions, with numbers computed by the code; read categories and budgets; and create a category when there is no suitable one, also with confirmation. Screen only: rename, inactivate and reactivate categories, move transactions in bulk, create, change and delete budgets, account, password, profile, privacy and export. The block is in the code: the AI receives no configuration tools. Restricts the AI's reach in AD-010, AD-012 and 4.9. AI changing budgets and AI without access to categories and budgets discarded.
- 6.1 (2026-12-24): Spring's native versioning through the URL (`/api/v1/...`), already in v1, so the API is born structured like a real application's. A fixed prefix without the mechanism, header versioning and no version discarded. In the first slice with an endpoint, confirm the configuration in the docs and how to leave out unversioned paths (such as Actuator and OpenAPI).
- 6.2 (2026-12-24): repository language, brought forward from stage 9. See AD-015. The existing documents were translated to English right away, and `PLANEJAMENTO.md` became `PLANNING.md`.
- 6.3 (2026-12-24): JSON conventions, with money as a decimal number. See AD-016.
- 6.4 (2026-12-24): error format. See AD-017.
- 6.5 (2026-12-24): texts the back-end sends to the user (such as confirmation and recovery emails) live in message files (`MessageSource`), chosen by the profile language, with only `pt-BR` in v1. Portuguese text inline in the templates discarded. Details AD-003.
- 6.6 (2026-12-24): pagination. See AD-018.
- 6.7 (2026-12-24): OpenAPI generated from the code with springdoc (3.x line), with Swagger UI only in development. Contract-first and Spring REST Docs discarded. In the first slice with an endpoint, confirm support for Boot 4.2 and for the 6.1 versioning. Publishing it for the portfolio can be revisited in stage 9.
- 6.8 (2026-12-24): v1 endpoints under `/api/v1`. Identity: `POST /accounts`, `/accounts/confirm`, `/accounts/confirmation-email`; `POST`, `DELETE /session`; `DELETE /sessions`; `POST /password-recovery`, `/password-reset`; `GET`, `PATCH /me`; `PUT /me/password`, `/me/ai-consent`; `GET /me/export`; `POST /me/deletion`. Transactions: `GET /transactions?from&to&categoryId&kind&page&size`; `POST /transactions`; `GET`, `PUT`, `DELETE /transactions/{id}`; `GET`, `POST /categories`; `PATCH /categories/{id}`; `POST /categories/{id}/inactivate`, `/reactivate`, `/move-transactions`. Budgeting: `GET`, `PUT`, `DELETE /budgets/{month}`; `POST /budgets/{month}/copy-previous`; `GET /monthly-summaries/{month}`. Non-CRUD actions are a `POST` with the action name (a `PATCH` with a status field discarded). `assistant` endpoints come in stage 7.
- 7.1 (2026-12-26): input by text or by voice (a microphone button for whoever wants to speak); answers in text only in v1. Server-side TTS discarded. Reading answers aloud may come later through the browser.
- 7.2 (2026-12-26): OpenAI as the single AI provider, starting with `gpt-6-luna` (text and tool calling) and `gpt-transcribe` (speech to text), model names in configuration. Google Gemini (its free tier lets Google use the content) and Claude plus a separate transcription provider discarded. To confirm in the first AI slice: tool calling on `gpt-6-luna` and `gpt-transcribe` support in Spring AI 2.1. Official prices checked on 2026-12-26: USD 0.10 / 0.50 per 1M input / output tokens and USD 0.0045 per minute.
- 7.3 (2026-12-26): the AI only proposes and the screen saves through the normal endpoints. See AD-019.
- 7.4 (2026-12-26): no conversation memory in v1; each request is independent. Short memory sent by the front-end and server-side history (would contradict 5.7) discarded.
- 7.5 (2026-12-26): daily system-wide AI spending cap of USD 0.30, in configuration, keeping 50 requests per user per day (5.6). USD 0.50 and USD 2.00 discarded: portfolio project. Accepted: a single heavy user can almost pause the AI for everyone (worst case per user is about USD 0.25 a day).
- 7.6 (2026-12-26): when the AI fails, fail fast (timeout and at most one retry), answer with an error `code` (AD-017) and offer manual entry. If only the text model fails, the response carries the transcribed text. Invalid model output is rejected by the same validation as manual entry. Circuit breaker (can be added later without changing the API) and a fallback provider discarded.
- 7.7 (2026-12-26): against malicious and off-topic input, rely on the structure (AD-019, AD-014, 5.8, 5.6) plus a restricted system prompt that refuses non-financial requests, with a maximum answer size and the user's words treated as data. A classifier call before each request and keyword filters discarded.
- 7.8 (2026-12-26): AI quality at two levels. Normal tests use a fake model (every build, no cost); a manual evaluation of about 30 Portuguese sentences with expected results, including attacks and off-topic requests, runs against the real model only on request and reports the hit count. Text first, some audio later. Manual testing only and evaluation in CI (revisit in stage 9) discarded.
- 7.9 (2026-12-26): one request may produce up to 5 transaction proposals. The screen shows all of them together in one list, each with its own confirm (plus edit and cancel), and a "confirm all" button at the end. "Confirm all" calls `POST /transactions` item by item (AD-019): what was saved stays saved and failed items remain on screen with their error. One transaction per request and an atomic batch endpoint discarded.
- 7.10 (2026-12-26): two assistant endpoints with the same response shape (`transcription`, `answer`, `proposals`): `POST /api/v1/assistant/text-requests` (JSON) and `POST /api/v1/assistant/voice-requests` (audio file). A single endpoint for both and transcribing in a separate call discarded. Adds to 6.8.
- 7.11 (2026-12-26): no RAG in the application: the data is structured and totals come from queries computed by the code.
- 8.1 (2026-12-26): front-end in React with TypeScript. See AD-020. The owner is new to React: each stage 8 decision comes with a short explanation first.
- 8.2 (2026-12-26): Vite with React Router as a library, static single-page application. See AD-021.
- 8.3 (2026-12-26): API data with TanStack Query. See AD-022.
- 8.4 (2026-12-26): API types generated from the OpenAPI document with `openapi-typescript`, using the `openapi-fetch` client, TypeScript in `strict` mode and the generated file versioned in Git. Handwritten types and a fully generated client with hooks discarded. How CI detects an outdated file: stage 9.
- 8.5 (2026-12-26): shadcn/ui with Tailwind CSS. See AD-023.
- 8.6 (2026-12-26): forms with React Hook Form and Zod. The back-end stays the authority on validation. Handwritten `useState` validation and TanStack Form discarded.
- 8.7 (2026-12-26): texts with react-i18next (required by AD-003); money and dates formatted with the browser `Intl`. react-intl and Lingui discarded.
- 8.8 (2026-12-26): layout C (rounded shapes, each item in a card, month summary on top), chosen "for now". Colors not decided: shortlist 2 (indigo), 4 (graphite and lime), 7 (market), 8 (dark market) and 9 (light notebook). Mockups in `docs/design/`.
- 8.9 (2026-12-26): the home screen is where expenses are recorded (month summary, text and voice input, items to confirm, latest transactions). Menu: Home, Transactions, Budget, Account (bottom bar on phones, side on desktop). Inside Account: categories, profile, password, privacy, export. Before login: sign in, create account, confirm email, recover password. Dashboard-first and chat-first discarded.
- 8.10 (2026-12-26): front-end folders by feature (`src/features/<feature>/`), with `components/ui` (shadcn) and `api` (generated types) shared. Folders by file type and Feature-Sliced Design discarded.
- 11.1 (2026-12-26, brought forward from stage 11): `frontend-design` skill installed in the project (`.claude/skills/`, from anthropics/skills) and Playwright MCP added in local scope (this machine only), to help with front-end design and testing.
- 11.2 (2026-12-26): the `brainstorming` skill (obra/superpowers) was not installed: it conflicts with `tlc-spec-driven` (claims every creative task, writes specs elsewhere, chains to another planning skill and commits on its own).

## Deferred

- Color palette (8.8): choose among 2, 4, 7, 8 and 9 in `docs/design/` before the first front-end screen slice. Also open: dashed border on items waiting for confirmation.
- Short conversation memory in the assistant (7.4): revisit if real use shows the need; it only adds an optional field to the request.
- Versioning `.claude/` and `.agents/` (without local files such as `settings.local.json`; check the contents first): stage 11. `Claude outputs/` is not part of the source.
- RAG to help the development agents work on the project (not an application feature): evaluate in stage 11, comparing with plain code search, short docs and Context7.
- Reading answers aloud with the browser's speech synthesis (7.1): out of v1, revisit in the roadmap (stage 10).
- Single or separate repositories for back-end and front-end, and branching flow: stage 9. The direction of a separate front-end has already been stated and is addressed in stage 8.
- Savings goals (the monthly spending goal came in with 4.8), recurring expenses and income, statement import, alerts and families or groups: out of v1 (income came in with 4.7), but part of the final vision. Revisit when building the later phases of the roadmap (stage 10). In stage 4, model the database to receive them without rework.
- Google login (first candidate after v1): revisit in the roadmap (stage 10).
- Email delivery service in production: stage 9.
- A tool that looks for secrets before commit and in CI: stages 9 and 11. Where production secrets live (hosting panel): stage 9.
- Redis for the limit counters (and, if it makes sense, sessions and cache): revisit when there is more than one instance or PostgreSQL gets heavy; comes in as a later phase of the roadmap (stage 10).
- AI quota and daily cap value: reviewed in 7.5 with list prices; compare with the measured cost after the first AI slice.
- Legal review of the privacy notice and of the international data transfer (LGPD, Brazilian data protection law): before opening to the public.
- Backup retention period, which defines when the data of a deleted account is gone for good: stage 9.

## Stated directions, not yet decided

- Back-end as a microservice with a well-defined architecture (stage 2).
- Front-end separate from the back-end: confirmed by the owner on 2026-12-26. It talks to the back-end only through the REST API (see AD-021). Whether it lives in this repository or in another one is decided in stage 9.
- AI proposals shown together in one list, not one card at a time, with a confirm button beside each and "confirm all" at the end (7.9; layout in stage 8).
- A dedicated budget screen, with the current budget and the list of expenses; in a month without a budget, buttons to create a new one or use the previous month's (stage 8).
- Preference for `UUID` as the identifier (stage 4).
- Evaluate supporting MCPs and skills, such as Context7 and Chrome DevTools (stages 3, 8 and 11).
