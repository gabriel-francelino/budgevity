# Budgevity roadmap

Vertical slices: each feature delivers database, API and screen together, in dependency order (decision 10.1). Specifications are not written here: `tlc-spec-driven` creates each one in `.specs/features/`. Every feature also meets the definition of done (decision 9.14). Decisions referenced below are in `docs/PLANNING.md` and `.specs/STATE.md`.

## Phase 1. Foundation

- [x] **1.1 Back-end skeleton**
  - Goal: replace the bootcamp code with `backend/`, the four modules and the boundary tests (AD-001, AD-024, decisions 3.x).
  - Also: build and test commands in `CLAUDE.md`, Gradle showing each test name and back-end rules in `.claude/rules/` with `paths:` (decision 11.6).
  - Done when: the application starts, Modulith and ArchUnit tests pass, formatting is checked and `.env.example` exists.
- [ ] **1.2 Database**
  - Goal: PostgreSQL in `compose.yml`, Flyway, a migration user and an application user without special privileges (AD-008, AD-014).
  - Also: the spec replaces three temporary checks of 1.1: no `compose.yml` at the root (SKEL-02), no `DataSource` (SKEL-03) and a comment-only `.env.example` (SKEL-13).
  - Done when: a Testcontainers test applies the migrations and connects as the application user.
- [ ] **1.3 Continuous integration**
  - Goal: GitHub Actions, Dependabot and protection of `main` (decisions 9.2, 9.5, 9.13).
  - Also: `backend/bootrun.test.cjs` is a step of its own, never in parallel with the build: both use port 8080.
  - Done when: a pull request with a failing test cannot be merged.
- [ ] **1.4 API base**
  - Goal: `/api/v1` versioning, `ProblemDetail` errors, OpenAPI, request identifier in logs and health endpoint (decisions 6.x, 9.11).
  - Also: Actuator exposes only `health`, since the environment holds the database passwords (security review of 1.2).
  - Done when: a test shows the error format and the OpenAPI document is generated.
- [ ] **1.5 Front-end skeleton**
  - Goal: `frontend/` with Vite, React Router, TanStack Query, shadcn/ui, i18n, generated API types and the base layout with the menu (AD-020 to AD-023, decisions 8.x).
  - Before starting: the owner approves the screen prototype (8.16); its screens, saved in `docs/design/approved/`, are the visual reference of each feature.
  - Also: front-end commands in `CLAUDE.md` and front-end rules in `.claude/rules/` (decision 11.6).
  - Done when: the empty app opens on phone and computer, CI checks it and outdated API types fail the build.

## Phase 2. Account

- [ ] **2.1 Sign-up and email confirmation**
  - Goal: create and activate an account, with password rules, privacy notice and email limits (decisions 5.2, 5.3, 5.6, 5.7).
  - Done when: the confirmation link from the local mailbox activates the account.
- [ ] **2.2 Sign-in and sign-out**
  - Goal: session cookie, CSRF protection, attempt limits and ending all sessions (AD-013).
  - Done when: protected screens require sign-in and the first end-to-end test (sign-up and sign-in) passes.
- [ ] **2.3 Password recovery**
  - Goal: single-use, short-lived link that ends all sessions.
  - Done when: a used or expired link is refused.
- [ ] **2.4 Profile**
  - Goal: view and edit the profile and change the password.
  - Done when: the changes persist and changing the password ends the sessions.

## Phase 3. Transactions

- [ ] **3.1 Default categories**
  - Goal: each new user receives their own categories, protected by Row Level Security (AD-010, AD-014).
  - Also: a test that reads the database catalog and fails for a table without Row Level Security outside an explicit list, a view without `security_invoker` or a `SECURITY DEFINER` function (security review of 1.2).
  - Done when: a test proves that one user cannot read another's categories, even without a `where`.
- [ ] **3.2 Record a transaction by hand**
  - Goal: expense and income, shown on the home screen with the latest transactions (AD-011).
  - Done when: the manual expense end-to-end test passes.
- [ ] **3.3 List, edit and delete**
  - Goal: filters by date, category and kind, pagination and confirmation before deleting (AD-018, decision 4.9).
  - Done when: another user's transaction answers 404.
- [ ] **3.4 Manage categories**
  - Goal: create, rename, inactivate, reactivate and move transactions (AD-010).
  - Done when: an inactive category leaves new entries and stays in old ones.

## Phase 4. Artificial intelligence

- [ ] **4.1 Expense by text**
  - Goal: consent, up to 5 proposals with individual confirm and "confirm all", usage limits, daily cost cap, failure handling and cost logging (AD-019, decisions 7.x).
  - To confirm first: tool calling on the chosen model (7.2).
  - Done when: the text end-to-end test passes with the fake model and nothing is saved without confirmation.
- [ ] **4.2 Evaluation set**
  - Goal: about 30 Portuguese sentences, including attacks and off-topic requests (7.8).
  - Done when: one command, run only on request, reports the hit count against the real model.
- [ ] **4.3 Expense by voice**
  - Goal: microphone button and transcription, without storing audio.
  - Done when: a recording produces proposals, and a text model failure still shows the transcription.
- [ ] **4.4 Change, delete and create category by AI**
  - Goal: proposals that show the real item read from the database (decision 5.8).
  - Done when: no action happens without confirmation on the card.
- [ ] **4.5 Questions about spending**
  - Goal: natural-language answers with numbers computed by the code.
  - Done when: answers match the database totals in tests.

## Phase 5. Budget

- [ ] **5.1 Monthly budget**
  - Goal: total, optional goal, split by category, repetition and copy from the previous month (AD-012).
  - Done when: past months do not change and the budget end-to-end test passes.
- [ ] **5.2 Monthly summary**
  - Goal: income, expenses, balance and "spent X of Y" on the home screen.
  - Done when: the totals match the transactions of the month.
- [ ] **5.3 Budget questions**
  - Goal: the assistant also reads budgets (decision 5.8).
  - Done when: it answers about the budget and cannot change it.

## Phase 6. Close v1

- [ ] **6.1 Export data**
  - Goal: transactions, categories and budgets (decision 5.7).
  - Done when: the file contains only the signed-in user's data.
- [ ] **6.2 Delete account**
  - Goal: immediate and permanent deletion with password and confirmation email.
  - Done when: no row of the user remains and the sessions are ended.
- [ ] **6.3 Portfolio presentation**
  - Goal: README with a short video, screenshots and how to run locally (decision 9.10).
  - Done when: someone follows the README on a clean machine and runs the app.

## After v1

Unordered; each one becomes a feature when chosen.

- [ ] Google sign-in (first candidate)
- [ ] Metrics with Prometheus and Grafana, as a study phase: concepts first (9.11)
- [ ] MCP server as one more input adapter (AD-004)
- [ ] Publishing to production, following the predefined package (9.9)
- [ ] Recurring expenses and income, savings goals, statement import, alerts
- [ ] Families or groups
- [ ] Reading answers aloud in the browser and short conversation memory
- [ ] Other languages and currencies (AD-003)
- [ ] Redis for limit counters, only if there is more than one instance
