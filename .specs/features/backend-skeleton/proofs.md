# backend-skeleton proofs

**HEAD**: 3011383
**Tree**: clean
**Shell**: C:/Program Files/Git\bin\bash.exe -o pipefail
**Result**: 16 pass, 6 fail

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
| SKEL-11 | `(none)` | **no test names it** - name a test after the requirement |
| SKEL-12 | `run backend` | pass |
| SKEL-13 | `run backend` | pass |
| SKEL-14 | `run hooks` | pass |
| SKEL-15 | `run remote` | pass |
| SKEL-16 | `run backend` | pass |
| SKEL-17 | `run backend` | pass |
| Run format | `cd backend && f=src/main/java/com/budgevity/BadlyFormatted.java && printf 'package com.budgevity; class BadlyF` | **fail** - exit 1 |
| Build | `if [ -d backend ]` | **fail** - /usr/bin/bash: -c: line 2: syntax error: unexpected end of file |
| Build | `then cd backend` | **fail** - /usr/bin/bash: -c: line 1: syntax error near unexpected token then' |
| Build | `fi` | **fail** - /usr/bin/bash: -c: line 1: syntax error near unexpected token fi' |
| Build | `./gradlew build` | **fail** - /usr/bin/bash: line 1: ./gradlew: No such file or directory |

## Output

`Run backend` - exit 0

```
BoundaryRuleFixtureTests > SKEL-05 SKEL-10 using an internal type of another module is rejected PASSED

ModuleBoundaryTests > SKEL-09 production layers depend only inwards PASSED

ModuleBoundaryTests > SKEL-04 the four modules exist, each with domain, application and infrastructure PASSED

ModuleBoundaryTests > SKEL-08 no production domain depends on Spring or JPA PASSED

ModuleBoundaryTests > SKEL-05 SKEL-06 SKEL-07 the production modules keep their boundaries PASSED

ModuleBoundaryTests > SKEL-06 each module declares only the dependencies that AD-006 allows PASSED

BUILD SUCCESSFUL in 14s
4 actionable tasks: 4 executed
Consider enabling configuration cache to speed up this build: https://docs.gradle.org/9.8.2/userguide/configuration_cache_enabling.html
```

`Run hooks` - exit 0

```
✔ SKEL-14 commit of a .env file is blocked (725.922ms)
✔ commit of a key inside a file is blocked without printing it (638.4809ms)
✔ commit of .env.example with placeholders passes (784.3245ms)
✔ agent cannot skip or disable the hooks (342.8254ms)
✔ agent can run ordinary commands (265.2494ms)
ℹ tests 5
ℹ suites 0
ℹ pass 5
ℹ fail 0
ℹ cancelled 0
ℹ skipped 0
ℹ todo 0
ℹ duration_ms 2851.1894
```

`Run format` - exit 1

```
(no output)
```

`Run remote` - exit 0

```
PASS SKEL-15 origin holds v0-bootcamp at 029acdf
```
