# backend-skeleton verification

verified_sha: 5a9fe4cab66a936fa459c6490637504c6a53662e
fix_pass_sha: 9b882f4f3cc3d7508f6dd2961c7c55df50c698b5
**Verdict**: FAIL
**Proofs**: `proofs.md` at 5a9fe4c
**Verifier**: independent sub-agent (author != verifier)

## Findings

| Finding | Probe | Fix | Closed |
| --- | --- | --- | --- |
| `backend/gradlew` is committed as `100644` (not executable), so `./gradlew bootRun`, `build` and `test` do not run on a Linux or macOS checkout (SKEL-03, SKEL-16; CI in feature 1.3 would hit it). The bootcamp `gradlew` had the same mode and was moved as it was | `git archive HEAD` extracted in WSL Ubuntu, `./gradlew bootRun` in `backend/`: mode `-rw-r--r--`, `Permission denied`, exit 126 (expected: the application starts) | `git update-index --chmod=+x backend/gradlew` | 9b882f4 |

## Probes that behaved

- Violations injected into the production modules of a copy (internal type of another module used in a method body, `identity` using `transactions`, `@Component` in a domain, domain using infrastructure): `./gradlew build` failed, in the SKEL-05/06/07, SKEL-08 and SKEL-09 tests.
- `./gradlew bootRun` on a copy (Windows), no database: started on port 8080 and answered 404 on `/`.

## Notes

- `RepositoryFilesTests` (SKEL-13, 16, 17) and the SKEL-02 test read files outside `backend/` that are not declared as inputs of the `test` task. By Gradle's up-to-date rule, a change only to those files does not rerun them without `--rerun-tasks` (read from `build.gradle.kts`, not probed).
- The SKEL-03 test binds the real port 8080, so `./gradlew build` fails while a `bootRun` is running. This is deliberate and the failure message says so.
- SKEL-14 works only once the hooks directory `.githooks/` has been enabled in the clone (the setup line is at the top of `.githooks/pre-commit`); the back-end section of `CLAUDE.md` does not mention it. This clone has it set.
- `proofs.md` had an uncommitted change (the run at 5a9fe4c) before this verification; the gate asks for a clean tree.
