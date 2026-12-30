# database proofs

**HEAD**: 1bb71fd
**Tree**: clean
**Shell**: C:/Program Files/Git\bin\bash.exe -o pipefail
**Result**: 24 pass, 0 fail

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
| DB-21 | `run backend` | pass |
| DB-22 | `run hooks` | pass |
| DB-23 | `run backend` | pass |
| Build | `cd backend && ./gradlew build` | pass |

## Output

`Run backend` - exit 0

```

ModuleBoundaryTests > SKEL-08 no production domain depends on Spring or JPA PASSED

ModuleBoundaryTests > SKEL-05 SKEL-06 SKEL-07 the production modules keep their boundaries PASSED

ModuleBoundaryTests > SKEL-06 each module declares only the dependencies that AD-006 allows PASSED

2026-12-30T13:24:09.188-03:00  INFO 17192 --- [budgevity] [ionShutdownHook] j.LocalContainerEntityManagerFactoryBean : Closing JPA EntityManagerFactory for persistence unit 'default'
2026-12-30T13:24:09.189-03:00  INFO 17192 --- [budgevity] [ionShutdownHook] com.zaxxer.hikari.HikariDataSource       : HikariPool-2 - Shutdown initiated...
2026-12-30T13:24:09.219-03:00  INFO 17192 --- [budgevity] [ionShutdownHook] com.zaxxer.hikari.HikariDataSource       : HikariPool-2 - Shutdown completed.

BUILD SUCCESSFUL in 1m 3s
4 actionable tasks: 4 executed
Consider enabling configuration cache to speed up this build: https://docs.gradle.org/9.8.2/userguide/configuration_cache_enabling.html
Java HotSpot(TM) 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`Run bootrun` - exit 0

```
▶ bootRun and its database
  ✔ DB-04 without DB_ADMIN_PASSWORD Compose refuses its file and names the variable (3445.2695ms)
  ✔ DB-21 bootRun with .env.example copied as it is creates no database (9986.3922ms)
  ✔ DB-01 bootRun starts the PostgreSQL 18 of compose.yml and listens on port 8080 (37493.4598ms)
  ✔ DB-03 data written before a restart is still in the database (38941.4646ms)
✔ bootRun and its database (93429.3591ms)
ℹ tests 5
ℹ suites 0
ℹ pass 5
ℹ fail 0
ℹ cancelled 0
ℹ skipped 0
ℹ todo 0
ℹ duration_ms 93558.0002
```

`Run hooks` - exit 0

```
✔ SKEL-14 commit of a .env file is blocked (904.1275ms)
✔ commit of a key inside a file is blocked without printing it (735.9984ms)
✔ commit of .env.example with placeholders passes (775.9948ms)
✔ DB-22 commit of a real database password in .env.example is blocked without printing it (2560.7784ms)
✔ DB-22 commit of the .env.example of the repository passes (897.5011ms)
✔ agent cannot skip or disable the hooks (327.2084ms)
✔ agent can run ordinary commands (328.8098ms)
ℹ tests 7
ℹ suites 0
ℹ pass 7
ℹ fail 0
ℹ cancelled 0
ℹ skipped 0
ℹ todo 0
ℹ duration_ms 6895.3213
```
