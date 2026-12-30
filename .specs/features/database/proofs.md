# database proofs

**HEAD**: 8cd831d
**Tree**: clean
**Shell**: C:/Program Files/Git\bin\bash.exe -o pipefail
**Result**: 21 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| DB-01 | `run backend` | pass |
| DB-02 | `run backend` | pass |
| DB-03 | `run bootrun` | pass |
| DB-04 | `run backend` | pass |
| DB-05 | `run backend` | pass |
| DB-06 | `run backend` | pass |
| DB-07 | `run backend` | pass |
| DB-08 | `run backend` | pass |
| DB-09 | `run backend` | pass |
| DB-10 | `run backend` | pass |
| DB-11 | `run backend` | pass |
| DB-12 | `run backend` | pass |
| DB-13 | `run backend` | pass |
| DB-14 | `run backend` | pass |
| DB-15 | `run backend` | pass |
| DB-16 | `run backend` | pass |
| DB-17 | `run backend` | pass |
| DB-18 | `run backend` | pass |
| DB-19 | `run backend` | pass |
| DB-20 | `run backend` | pass |
| Build | `cd backend && ./gradlew build` | pass |

## Output

`Run backend` - exit 0

```

ModuleBoundaryTests > SKEL-08 no production domain depends on Spring or JPA PASSED

ModuleBoundaryTests > SKEL-05 SKEL-06 SKEL-07 the production modules keep their boundaries PASSED

ModuleBoundaryTests > SKEL-06 each module declares only the dependencies that AD-006 allows PASSED

2026-12-30T08:56:54.302-03:00  INFO 11268 --- [budgevity] [ionShutdownHook] j.LocalContainerEntityManagerFactoryBean : Closing JPA EntityManagerFactory for persistence unit 'default'
2026-12-30T08:56:54.303-03:00  INFO 11268 --- [budgevity] [ionShutdownHook] com.zaxxer.hikari.HikariDataSource       : HikariPool-2 - Shutdown initiated...
2026-12-30T08:56:54.348-03:00  INFO 11268 --- [budgevity] [ionShutdownHook] com.zaxxer.hikari.HikariDataSource       : HikariPool-2 - Shutdown completed.

BUILD SUCCESSFUL in 1m 21s
4 actionable tasks: 4 executed
Consider enabling configuration cache to speed up this build: https://docs.gradle.org/9.8.2/userguide/configuration_cache_enabling.html
Java HotSpot(TM) 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`Run bootrun` - exit 0

```
▶ bootRun and its database
  ✔ DB-04 without DB_ADMIN_PASSWORD Compose refuses its file and names the variable (4582.8471ms)
  ✔ DB-01 bootRun starts the PostgreSQL 18 of compose.yml and listens on port 8080 (44861.0029ms)
  ✔ DB-03 data written before a restart is still in the database (45850.1432ms)
✔ bootRun and its database (99509.7017ms)
ℹ tests 4
ℹ suites 0
ℹ pass 4
ℹ fail 0
ℹ cancelled 0
ℹ skipped 0
ℹ todo 0
ℹ duration_ms 99615.8282
```
