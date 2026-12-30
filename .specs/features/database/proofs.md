# database proofs

**HEAD**: 5d02a60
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

2026-12-30T15:29:47.654-03:00  INFO 34708 --- [budgevity] [ionShutdownHook] j.LocalContainerEntityManagerFactoryBean : Closing JPA EntityManagerFactory for persistence unit 'default'
2026-12-30T15:29:47.655-03:00  INFO 34708 --- [budgevity] [ionShutdownHook] com.zaxxer.hikari.HikariDataSource       : HikariPool-2 - Shutdown initiated...
2026-12-30T15:29:47.688-03:00  INFO 34708 --- [budgevity] [ionShutdownHook] com.zaxxer.hikari.HikariDataSource       : HikariPool-2 - Shutdown completed.

BUILD SUCCESSFUL in 1m 3s
4 actionable tasks: 4 executed
Consider enabling configuration cache to speed up this build: https://docs.gradle.org/9.8.2/userguide/configuration_cache_enabling.html
Java HotSpot(TM) 64-Bit Server VM warning: Sharing is only supported for boot loader classes because bootstrap classpath has been appended
```

`Run bootrun` - exit 0

```
▶ bootRun and its database
  ✔ DB-04 without DB_ADMIN_PASSWORD Compose refuses its file and names the variable (3369.6419ms)
  ✔ DB-21 bootRun with .env.example copied as it is creates no database (9683.7846ms)
  ✔ DB-01 bootRun starts the PostgreSQL 18 of compose.yml and listens on port 8080 (34030.9608ms)
  ✔ DB-03 data written before a restart is still in the database (40712.7591ms)
✔ bootRun and its database (91747.4457ms)
ℹ tests 5
ℹ suites 0
ℹ pass 5
ℹ fail 0
ℹ cancelled 0
ℹ skipped 0
ℹ todo 0
ℹ duration_ms 91840.7216
```

`Run hooks` - exit 0

```
✔ SKEL-14 commit of a .env file is blocked (725.2631ms)
✔ commit of a key inside a file is blocked without printing it (634.2954ms)
✔ commit of .env.example with placeholders passes (930.3785ms)
✔ DB-22 commit of a real database password in .env.example is blocked without printing it (2741.9374ms)
✔ DB-22 commit of the .env.example of the repository passes (723.4124ms)
✔ agent cannot skip or disable the hooks (340.1173ms)
✔ agent can run ordinary commands (280.5154ms)
ℹ tests 7
ℹ suites 0
ℹ pass 7
ℹ fail 0
ℹ cancelled 0
ℹ skipped 0
ℹ todo 0
ℹ duration_ms 6509.9924
```
