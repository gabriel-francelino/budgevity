# Continuous Integration Specification

**Approved**: 2026-12-30 - user: "Aprovado, autorizo as três ações no GitHub"

## Problem Statement

The tests run only when someone remembers to run them, only on Windows, and anyone with write access can push straight to `main`. Feature 1.3 (`docs/ROADMAP.md`) makes GitHub run every check on Linux for each pull request, and refuse the merge when one fails.

## Goals

- [ ] A pull request with a failing test cannot be merged.
- [ ] Outdated and vulnerable dependencies are reported without anyone looking for them.

## Out of Scope

| Feature | Reason |
| --- | --- |
| Front-end checks, npm in Dependabot | Feature 1.5 creates `frontend/` |
| Detecting outdated generated API types | Feature 1.5 (decision 9.5) |
| End-to-end tests in the browser | Feature 2.2 brings the first one |
| AI evaluation in CI | Stays manual (decisions 7.8, 9.5) |
| Dependabot for the PostgreSQL image | Decision 9.13 covers Gradle, npm and GitHub Actions |
| Building and publishing a Docker image | Predefined for publishing (decision 9.9) |

---

## Must never

| # | Must never | Criterion |
| --- | --- | --- |
| N1 | A pull request with a failing test, format or build enters `main` | CI-01, CI-05, CI-06, CI-07 |
| N2 | A pull request is released because a check was skipped, cancelled or did not run | CI-04, CI-05, CI-06 |
| N3 | A real password or key shows in the CI or in its logs | CI-11 |
| N4 | The code of a pull request changes the repository through the CI | CI-12, CI-13 |
| N5 | The CI calls the paid OpenAI API | CI-11 |

## External behavior

| Behavior relied on | Verified by | Evidence |
| --- | --- | --- |
| A required check of a workflow skipped by a path filter stays pending; a job skipped by a condition counts as success; a job that needs others uses `always()` | doc | https://docs.github.com/en/pull-requests/collaborating-with-pull-requests/collaborating-on-repositories-with-code-quality-features/troubleshooting-required-status-checks |
| A ruleset can require a pull request, status checks and the merge method, and block force pushes and deletion | doc | https://docs.github.com/en/repositories/configuring-branches-and-merges-in-your-repository/managing-rulesets/available-rules-for-rulesets |
| Dependabot updates Gradle and GitHub Actions monthly, on the first day, in groups; groups cover version or security updates | doc | https://docs.github.com/en/code-security/dependabot/working-with-dependabot/dependabot-options-reference |
| Dependabot updates actions pinned to a commit but sends no security alert for them | doc | https://docs.github.com/en/actions/reference/security/secure-use |
| The Ubuntu 26.04 runner has Docker with Compose and Node.js 24 | doc | https://github.com/actions/runner-images/blob/main/images/ubuntu/Ubuntu2604-Readme.md |
| The repository has no ruleset, branch protection or workflow, and Dependabot security updates are off | production | 2026-12-30, read with `gh api` |

## Assumptions & Open Questions

Only what no quoted reply settles.

| Assumption / decision | Chosen default | Rationale | Confirmed? |
| --- | --- | --- | --- |

**Open questions:** none - all resolved above.

## Answers

- Q1 Whether the protection of `main` also applies to the administrator: "Vale para todos (Recommended)" - criteria CI-06, CI-07
- Q2 Whether a pull request must be updated when `main` changes: "Não exigir (Recommended)" - criteria CI-10
- Q3 Whether GitHub deletes the branch after the merge: "Apagar sozinho (Recommended)" - criteria CI-09
- Q4 What must never happen (five items proposed): "A lista está boa (Recommended)" - criteria CI-01, CI-04, CI-05, CI-06, CI-07, CI-11, CI-12, CI-13

## User Stories

### P1: Every pull request is tested ⭐ MVP

**User Story**: As the developer, I want GitHub to test each pull request so that I know it works on a machine other than mine.

**Why P1**: The protection of `main` depends on it.

**Acceptance Criteria**:

1. **CI-01** WHEN a pull request to `main` is opened or updated THEN GitHub SHALL run on Linux the back-end build (tests, boundaries and format), the `bootRun` test and the secret hook tests.
2. **CI-02** WHEN a merge reaches `main` THEN GitHub SHALL run the same checks on it.
3. **CI-03** WHEN a pull request changes only documentation (`docs/`, `.specs/` or Markdown files that no test reads) THEN the CI SHALL run no test and report the check `CI` as passed.
4. **CI-04** IF a pull request changes any other file THEN the CI SHALL run every check.
5. **CI-05** IF a check fails, is cancelled, or is skipped in a pull request that CI-03 does not cover, THEN the check `CI` SHALL fail.

**Independent Test**: The pull request of this feature shows the checks running on Linux.

### P1: `main` accepts only tested pull requests ⭐ MVP

**User Story**: As the owner, I want `main` protected so that a failing change cannot enter by mistake.

**Why P1**: Without it the CI only warns.

**Acceptance Criteria**:

1. **CI-06** IF the check `CI`, reported by GitHub Actions, did not pass on a pull request THEN GitHub SHALL refuse its merge into `main`, for administrators too.
2. **CI-07** IF someone pushes to `main` without a pull request, force-pushes to it or deletes it THEN GitHub SHALL refuse it, for administrators too.
3. **CI-08** The repository SHALL accept merge commits only, with no squash and no rebase.
4. **CI-09** WHEN a pull request is merged THEN GitHub SHALL delete its branch.
5. **CI-10** WHEN `main` changes while a pull request is open THEN GitHub SHALL not require the pull request to be updated before its merge.

**Independent Test**: A trial pull request with a failing test shows the merge blocked.

### P1: The CI is not a way in ⭐ MVP

**User Story**: As the owner of a public repository, I want the CI to have nothing worth stealing so that a malicious pull request or action gains nothing.

**Why P1**: Anyone can open a pull request.

**Acceptance Criteria**:

1. **CI-11** The CI SHALL use no repository secret and hold no OpenAI key.
2. **CI-12** The CI SHALL run with a token that only reads the repository contents, and never on `pull_request_target`.
3. **CI-13** The CI SHALL use only actions published by GitHub (`actions/`), each pinned to a full commit SHA.

**Independent Test**: Read the workflow file.

### P2: Dependencies stay up to date

**User Story**: As the developer, I want to be told about updates so that the project does not age without notice.

**Why P2**: The protection works without it.

**Acceptance Criteria**:

1. **CI-14** WHEN a dependency has a known vulnerability THEN GitHub SHALL alert the owner and open a pull request with the fix.
2. **CI-15** WHEN a month starts THEN Dependabot SHALL open at most one version update pull request for Gradle and one for GitHub Actions.

**Independent Test**: The Dependabot page of the repository lists both ecosystems.

Implicit-requirement dimensions: failure states CI-05, CI-06; auth boundaries CI-07, CI-11 to CI-13; ordering CI-10; external-dependency failure: a GitHub or download failure counts as a failed check (CI-05) and is run again by hand; remaining dimensions N/A for this scope (no user data, endpoint or business state).

## Sources

- `docs/ROADMAP.md` 1.3 - goal, completion criterion and the separate `bootRun` step
- `docs/PLANNING.md` 7.8, 9.2, 9.5, 9.6, 9.12, 9.13, 12.4, 12.5, 12.6

## Execution plan

- [x] **S1** Each pull request runs the checks on Linux, with one final check `CI` - CI-01, CI-02, CI-03, CI-04, CI-05, CI-11, CI-12, CI-13
- [ ] **S2** GitHub refuses to merge into `main` what did not pass - CI-06, CI-07, CI-08, CI-09, CI-10
- [ ] **S3** Dependabot reports outdated and vulnerable dependencies - CI-14, CI-15

**Slice gate**: `node --test .github/ci.test.cjs`
**Run ci**: `node --test --test-reporter=spec .github/ci.test.cjs`
**Run github**: `node --test --test-reporter=spec .github/github.test.cjs`
**Build**: `cd backend && ./gradlew build`
