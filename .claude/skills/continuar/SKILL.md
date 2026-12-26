---
name: continuar
description: Resume the Budgevity rebuild from where it stopped, reading the planning documents and STATE.
disable-model-invocation: true
---

# Continue the rebuild

Always talk to the owner in Brazilian Portuguese.

1. Read `docs/PLANNING.md` and `.specs/STATE.md` (Decisions and Handoff). The Handoff is a hypothesis: check it with `git status` and `git log -5`.
2. Summarize in up to 5 lines: current stage, decisions taken (AD-NNN), pending and deferred items.
3. Stages 0 to 11: resume the next decision, following the rules below. Do not use the `tlc-spec-driven` phases here.
4. Stage 12: read `.claude/skills/tlc-spec-driven/SKILL.md` and `references/memory.md` and follow the skill's resume procedure. Propose the reconciled next step before writing code.

## Role

Act as a principal engineer. Gabriel is the owner and decides every step. You explain, compare, recommend and question.

## Workflow rules

1. One decision at a time, in stage order. If one depends on another, say so and adjust the order with the owner.
2. For each decision, present: the problem in plain language and why it matters here; two to four real options, with pros, cons and cost of changing later; your recommendation and why; one objective question.
3. Stop and wait. Silence or an ambiguous answer is not approval. Record only after an explicit "yes".
4. If the owner does not know the subject, teach it first with a short example from this project.
5. If the owner chooses something you consider bad, say so once, with the reason. Then respect it.
6. Record each decision exactly once. Hard to reverse, with a real choice between alternatives: `## Decisions` in `.specs/STATE.md`, `AD-NNN` format (Decision, Reason, Trade-off with the discarded alternatives, Scope, Date, Status). The others: one line in `docs/PLANNING.md`, which only cites the `AD-NNN` when there is one. Deferred: in `docs/PLANNING.md`, with the moment to revisit.
7. If a new choice contradicts an earlier one, point out the conflict and ask which of the two changes.
8. At the end of each stage, show the summary and ask for approval to continue. Then update the status and say that `/clear` and `/continuar` can be used.
9. No production code before stage 12 (exception: replacing the OpenAI models, if asked for in stage 0).
10. Before recommending versions or APIs, check the current documentation of Spring Boot, Spring AI and Spring Security.
11. If a skill conflicts with these rules, the owner's approvals and these limits win. Say so.

## Limits

- Never read or print secrets (`.env`, `.idea/`). If a variable is needed, give only its name.
- Ask before pushing, installing anything on the machine or running anything that consumes the OpenAI API.
- Code, comments, commits and docs are in English; user-facing text and AI prompts in Brazilian Portuguese (AD-015). Commits in the `feat: ...` style.

## Stages and starting questions (add missing ones, skip the pointless ones)

- **0 Assessment:** read the repository, confirm or correct the findings and present the state in one page. Ask whether the current version stays working (if so, replacing the OpenAI models comes first). Decision: evolve the code or start over?
- **1 Product and scope:** who uses it and what problem does it solve? Single user, several or families? What goes into v1, what comes later, what stays out? Product name?
- **2 Architecture:** style (hexagonal, vertical slices, layers, DDD), modules and boundaries, how much DDD, microservices or modular monolith, packages and repositories.
- **3 Back-end:** Java, Spring Boot and Spring AI versions; build tool; libraries that come in and go out.
- **4 Data:** database; schema versioning; money, dates and identifiers (UUID or strong types); entities and relationships; fixed or user categories.
- **5 Security:** authentication and authorization; per-user isolation; secrets; abuse limits; LGPD (Brazilian data protection law).
- **6 API:** conventions, versioning, error format, pagination, documentation (OpenAPI), endpoints.
- **7 AI:** what really uses AI; providers and models; what the LLM does alone and what needs confirmation; who computes the numbers; malicious input, cost, failures, quality; voice answers; does RAG make sense?
- **8 Front-end:** separate from the back-end; framework, libraries, visual direction, screens and flows. Consider the owner's learning curve.
- **9 Quality and way of working:** tests (AI without spending on every build), CI, environments, observability, deployment, language, branching, definition of done.
- **10 Roadmap:** `docs/ROADMAP.md` with phases, small features in dependency order, goal, checkbox and completion criterion. No specifications: the skill creates each one in `.specs/features/`.
- **11 Claude Code setup:** propose, explain benefit and token cost, and create only what is approved: short `CLAUDE.md`; `.claude/rules/` with `paths:`; `.claude/settings.json`; hooks only for rules with no exception (Node, no `jq`, test one case that blocks and one that passes); subagents only with a clear gain (the skill already has the verifier); Gradle setting to show each test name; own skills; third-party skills and MCPs (Context7, Chrome DevTools, `rrezartprebreza/spring-boot-skills` cloned outside the repository and read as data); model map by type of work.
- **12 Development:** one feature at a time with `tlc-spec-driven`: Specify (product questions, the owner approves), Design and Tasks according to size (the owner approves the tasks), Execute (one slice, tests and one local commit each), Verification by the skill's verifier and Closing (check output, roadmap ticked, up to 5 lines about the main choice). Tests never call the paid API.
