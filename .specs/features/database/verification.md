# Database verification

verified_sha: bb159d7af26dbc67bf65e274f0bfd1382082f276
fix_pass_sha: 8c7efd8023034a4eab40279b9fd5b1bb5ad29339
**Verdict**: FAIL
**Proofs**: `proofs.md` at 8cd831d
**Verifier**: independent sub-agent (author != verifier)

## Findings

| Finding | Probe | Fix | Closed |
| --- | --- | --- | --- |
| A database password that contains `${name}` is printed in the log when the startup fails (N3, DB-19) | packaged jar with the environment variable `DB_APP_PASSWORD='Aa1app${nope}x'`: does not start, and logs twice `Could not resolve placeholder 'nope' in value "Aa1app${nope}x"`, thrown from `RequiredDatabasePasswords.java:27` (expected no password in the log) | in `RequiredDatabasePasswords`, catch the placeholder failure and refuse with a message that names only the variable, without the original exception as cause | 8c7efd8 |

## Notes

- The finding needs a password outside the "letters and digits" that `.env.example` and `CLAUDE.md` ask for, so it is unlikely in development. It is reported because N3 and DB-19 make no exception, and a password set as an environment variable elsewhere may not follow that advice.
- Behaved in the probes, on a copy with its own Compose project and ports: `bootRun` without each password, and without all three, does not start and names the variable; a full `bootRun` answers on its port with the database published only on 127.0.0.1; a pending migration older than an applied one, a changed one and a broken one (twice in a row) each stop the startup; the migration user as application user is refused; no password in the `bootRun` or container logs with letters-and-digits passwords.
- The DB-04 test for `DB_ADMIN_PASSWORD` checks `docker compose config`, not `bootRun`; the probe through `bootRun` behaved.
- By reading, not probed: if the init script fails or is interrupted, the data directory is no longer empty and the image does not run it again. The next start then fails on the login of the users until `docker compose down -v`.
- `.env.example` asks for letters and digits only, and its own dummy value `change-me` has a hyphen. DB-17 fixes that value, and it is harmless.
