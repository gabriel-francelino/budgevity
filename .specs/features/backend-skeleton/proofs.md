# backend-skeleton proofs

**HEAD**: 16139e0
**Tree**: clean
**Shell**: C:/Program Files/Git\bin\bash.exe -o pipefail
**Result**: 18 pass, 0 fail

| Check | Proof | Result |
| --- | --- | --- |
| SKEL-01 | `run backend` | pass |
| SKEL-02 | `run backend` | pass |
| SKEL-03 | `run backend` | pass |
| SKEL-04 | `run backend` | pass |
| SKEL-05 | `run backend` | pass |
| SKEL-06 | `run backend` | pass |
| SKEL-07 | `run backend` | pass |
| SKEL-08 | `run backend` | pass |
| SKEL-09 | `run backend` | pass |
| SKEL-10 | `run backend` | pass |
| SKEL-11 | `run format` | pass |
| SKEL-12 | `run backend` | pass |
| SKEL-13 | `run backend` | pass |
| SKEL-14 | `run hooks` | pass |
| SKEL-15 | `run remote` | pass |
| SKEL-16 | `run backend` | pass |
| SKEL-17 | `run backend` | pass |
| Build | `cd backend && ./gradlew build` | pass |

## Output

`Run backend` - exit 0

```
BoundaryRuleFixtureTests > SKEL-05 SKEL-10 using an internal type of another module is rejected PASSED

ModuleBoundaryTests > SKEL-09 production layers depend only inwards PASSED

ModuleBoundaryTests > SKEL-04 the four modules exist, each with domain, application and infrastructure PASSED

ModuleBoundaryTests > SKEL-08 no production domain depends on Spring or JPA PASSED

ModuleBoundaryTests > SKEL-05 SKEL-06 SKEL-07 the production modules keep their boundaries PASSED

ModuleBoundaryTests > SKEL-06 each module declares only the dependencies that AD-006 allows PASSED

BUILD SUCCESSFUL in 20s
4 actionable tasks: 4 executed
Consider enabling configuration cache to speed up this build: https://docs.gradle.org/9.8.2/userguide/configuration_cache_enabling.html
```

`Run hooks` - exit 0

```
✔ SKEL-14 commit of a .env file is blocked (801.9285ms)
✔ commit of a key inside a file is blocked without printing it (649.2998ms)
✔ commit of .env.example with placeholders passes (764.0486ms)
✔ agent cannot skip or disable the hooks (322.6503ms)
✔ agent can run ordinary commands (287.2909ms)
ℹ tests 5
ℹ suites 0
ℹ pass 5
ℹ fail 0
ℹ cancelled 0
ℹ skipped 0
ℹ todo 0
ℹ duration_ms 3019.9258
```

`Run format` - exit 0

```
PASS SKEL-11 a badly formatted file fails the build
```

`Run remote` - exit 0

```
PASS SKEL-15 origin holds v0-bootcamp at 029acdf
```
