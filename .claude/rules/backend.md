---
paths:
  - "backend/**"
---

# Back-end rules

- Root package `com.budgevity`; each module is a direct sub-package with `domain`, `application` and `infrastructure` (AD-005, AD-006).
- Only the types in a module's base package are visible to other modules.
- A new dependency between modules changes `allowedDependencies` and needs a decision that amends AD-006.
- `domain` has no Spring, JPA or Hibernate types. Layers depend inwards only.
- A migration that creates a table with a user's financial data also runs `ENABLE ROW LEVEL SECURITY` and creates its policy: the application user can use every new table by default, so nothing fails if this is forgotten (AD-014).
- A view is created with `security_invoker = true`. No function is `SECURITY DEFINER`. Both would run as the owner of the tables and bypass Row Level Security.
- Boundary rules are defined once, in `BoundaryRules`; a new rule also gets a violating fixture in `boundaryfixtures`.
- Lombok only in `infrastructure/persistence`. Mappers are written by hand, each with a test.
- A test name starts with the ID of the requirement it proves. A test is never skipped to get a green build.
