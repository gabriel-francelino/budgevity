# LESSONS - auto-maintained by scripts/lessons.py

> Machine-owned. Do NOT hand-edit. Changes are overwritten on the next `lessons.py` write.
> Canonical state lives in `.specs/lessons.json`. Edit lessons only via the script.
> promote_threshold=2 distinct features · window_days=45 · quarantine_threshold=2

## Confirmed (load these at Plan/Checks)

Corroborated across multiple features. Safe to apply as guidance.

_none_

## Candidates (under observation - do NOT load as guidance yet)

Seen once or not yet corroborated. Tracked, not trusted.

### L-001 - Check the executable bit git records for shell scripts (git ls-files -s): a Windows checkout hides that they cannot run on Linux.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `build` · harmful: 0
- features: backend-skeleton
- evidence: SKEL-03 backend/gradlew mode (build)
- last seen: 2026-12-28T18:58:05Z

### L-002 - Test that a secret stays out of the logs with a value the framework rejects or interprets, such as one with ${name}: its error message may quote the value.
- signal: `ac_gap` · recurrence: 1 feature(s) · scope: `security` · harmful: 0
- features: database
- evidence: DB-19 RequiredDatabasePasswords.java:27 (security)
- last seen: 2026-12-30T16:26:50Z

## Quarantined (failed when applied - ignore)

A confirmed lesson that recurred alongside failure. Kept for the maintainer to review.

_none_
