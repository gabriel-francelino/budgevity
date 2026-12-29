---
paths:
  - "backend/**"
---

# Back-end rules

- Root package `com.budgevity`; each module is a direct sub-package with `domain`, `application` and `infrastructure` (AD-005, AD-006).
- Only the types in a module's base package are visible to other modules.
- A new dependency between modules changes `allowedDependencies` and needs a decision that amends AD-006.
- `domain` has no Spring, JPA or Hibernate types. Layers depend inwards only.
- Boundary rules are defined once, in `BoundaryRules`; a new rule also gets a violating fixture in `boundaryfixtures`.
- Lombok only in `infrastructure/persistence`. Mappers are written by hand, each with a test.
- A test name starts with the ID of the requirement it proves. A test is never skipped to get a green build.
