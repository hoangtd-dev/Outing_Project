---
name: clean-code-architecture
description: Checklist & principles for writing clean code, good architecture and performance-optimized code — compiled from reputable GitHub repos (ryanmcdermott/clean-code-javascript, labs42io/clean-code-typescript, zedr/clean-code-python, thangchung/clean-code-dotnet, Sairyss/domain-driven-hexagon, ardalis/CleanArchitecture, alibaba/COLA, mehdihadeli/awesome-software-architecture, system-design-primer). Use when writing new code, reviewing code, or refactoring.
---

# Clean Code, Architecture & Performance Skill

This skill compiles principles from highly starred, well-regarded GitHub repos (sources listed at the end of the file). Use it when: writing new code (`developer-be`/`developer-fe`), reviewing code (`code-reviewer`), or refactoring.

Do not apply the whole checklist mechanically to every small piece of code — prioritize by importance: **Correctness > Readability > Architecture > Performance**, unless performance is an explicit requirement in the spec.

---

## 1. Clean Code — function/variable/class level

Compiled from `clean-code-javascript`, `clean-code-typescript`, `clean-code-python`, `clean-code-dotnet`.

### Naming
- Variable/function names must express their **purpose** without needing a comment to understand them (`d` → `elapsedTimeInDays`).
- Function names are verbs (`getUser`, `calculateTotal`); variable/class names are nouns (`User`, `invoiceList`).
- Avoid magic numbers/strings — use clearly named constants (`MAX_RETRY = 3` instead of `3` scattered through the code).
- Use one word per concept consistently across the codebase (do not mix `fetch`, `get` and `retrieve` for the same thing).

### Functions
- A function does **one thing** (Single Responsibility at function level). If the function name contains "and" → split it.
- Functions should be short (recommended < 20-30 lines) — if long, consider extracting sub-functions.
- Few parameters (max 2-3) — if more, group them into one object/struct.
- Avoid flag arguments (`function createUser(isAdmin: boolean)`) — split into 2 separate functions with clearer intent.
- No hidden side effects — a function named `getX` must not modify other state.

### Objects / Classes
- Apply **SOLID**:
  - **S**ingle Responsibility — a class has only one reason to change.
  - **O**pen/Closed — open for extension, closed for modification (add features without changing old code).
  - **L**iskov Substitution — a subclass can replace its parent without breaking logic.
  - **I**nterface Segregation — small, specific interfaces; do not force implementing things that are not used.
  - **D**ependency Inversion — depend on abstractions, not on concrete implementations.
- **DRY** (Don't Repeat Yourself) — but do not overdo it by creating the wrong abstraction just to avoid repeating 2 similar lines (premature abstraction is also a smell).
- **KISS** (Keep It Simple) & **YAGNI** (You Aren't Gonna Need It) — do not build features/abstractions for a future that may never happen.

### Error Handling
- Never swallow errors silently (empty catch block).
- Use explicit exception/error types; do not use generic strings to distinguish error kinds.
- Fail fast — validate input early and return the error immediately instead of letting it propagate deep into the logic before being detected.

### Comments
- Code should be self-explanatory — comments only explain **"why"** (design decisions, trade-offs), not **"what"** (the code already shows that).
- Delete commented-out code instead of keeping it "just in case" — use git to recover it if needed.

---

## 2. Architecture — system/module level

Compiled from `Sairyss/domain-driven-hexagon`, `ardalis/CleanArchitecture`, `alibaba/COLA`, `mehdihadeli/awesome-software-architecture`.

### Layering principles (Clean/Hexagonal/Onion Architecture)
- Clearly separate at least 3 layers:
  1. **Domain/Core** — pure business logic, independent of frameworks, DB, or external libraries.
  2. **Application** — use cases, orchestrates logic, calls the domain + outbound ports.
  3. **Infrastructure/Adapter** — DB, API, framework-specific code — implements the interfaces defined by domain/application.
- **Dependencies always point inward**: Infrastructure depends on Application/Domain, never the reverse. Domain must not import frameworks or ORMs.
- Business logic must be testable **without** spinning up a real DB or real HTTP server (thanks to proper layering).

### Module & Boundary
- Split modules by **business capability** (vertical slice: Order, Payment, User...) rather than purely by technical layer (Controllers/, Services/, Repositories/) once the system is large enough — avoid having to touch many scattered folders to change one feature.
- Modules communicate through clear interfaces/contracts; avoid directly accessing another module's internals.
- Apply **Dependency Inversion** at module level: the high-level module defines the interface, the low-level module implements it.

### Design Patterns (use when truly needed, not mechanically)
- Repository pattern — separates business logic from data query details.
- Factory/Builder — when object construction logic is complex.
- Strategy — when there are several interchangeable algorithms/approaches for the same task.
- Avoid "pattern for pattern's sake" — a pattern must solve a real problem, not just "look like enterprise code".

---

## 3. Performance / Optimization

Compiled from `system-design-primer` and general best practices.

### General principles
- **Measure before optimizing** — do not optimize on gut feeling; if possible, profile/benchmark before and after the change.
- Optimize the right place: find the real bottleneck (usually I/O, N+1 queries, nested loops over large data) instead of micro-optimizing code that has no impact.
- Algorithmic complexity first, micro-optimization later: going from O(n²) → O(n log n) matters far more than tuning each line inside an O(n) loop.

### Common concrete checklist
- **Database**: avoid N+1 queries (use join/batch/eager-loading); index the columns commonly used for filter/sort; avoid `SELECT *` when only a few columns are needed.
- **Caching**: cache expensive computations or rarely changing data; always have a clear invalidation strategy (stale cache causes silent bugs).
- **Loops/Collections**: avoid iterating the same list multiple times when the passes can be merged; beware of unnecessarily copying/cloning large data.
- **Concurrency**: run independent (I/O-bound) work in parallel but watch out for race conditions/shared state; do not block the main thread with unnecessary synchronous work.
- **Memory**: avoid holding unnecessary references that cause memory leaks (especially in listeners/callbacks/closures); release resources (file handles, connections) at the right time.

---

## 4. How to use this skill in the agent workflow

- **`developer-be` / `developer-fe`**: apply section 1 (Clean Code) when writing new code; apply section 2 (Architecture) when deciding the file/module structure for a new feature; apply section 3 (Performance) only when the spec has performance requirements or when data/load is known to be large.
- **`code-reviewer`**: use sections 1 and 2 to detect code that duplicates or underperforms existing code (alongside checking for regressions against existing features); severity `critical/important/nit` per `code-reviewer.md`.
- Do not block a merge just because a piece of code does not apply some pattern from section 2 if the code is still correct, readable, and the current codebase does not follow that architecture — avoid out-of-scope refactor creep.

---

## References (GitHub)

| Topic | Repo |
|---|---|
| Clean code JS | [ryanmcdermott/clean-code-javascript](https://github.com/ryanmcdermott/clean-code-javascript) |
| Clean code TS | [labs42io/clean-code-typescript](https://github.com/labs42io/clean-code-typescript) |
| Clean code Python | [zedr/clean-code-python](https://github.com/zedr/clean-code-python) |
| Clean code .NET | [thangchung/clean-code-dotnet](https://github.com/thangchung/clean-code-dotnet) |
| Clean code Ruby | [uohzxela/clean-code-ruby](https://github.com/uohzxela/clean-code-ruby) |
| Clean/Hexagonal Architecture (TS, 13.9k+ stars) | [Sairyss/domain-driven-hexagon](https://github.com/Sairyss/domain-driven-hexagon) |
| Clean Architecture template (.NET, 17.5k+ stars) | [ardalis/CleanArchitecture](https://github.com/ardalis/CleanArchitecture) |
| Clean/Layered Architecture (Java, 12.6k+ stars) | [alibaba/COLA](https://github.com/alibaba/COLA) |
| Software Architecture resource collection | [mehdihadeli/awesome-software-architecture](https://github.com/mehdihadeli/awesome-software-architecture) |
| System design & performance | [donnemartin/system-design-primer](https://github.com/donnemartin/system-design-primer) |
