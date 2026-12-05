# OutingCo

Internal web platform for managing outings: clients, venues and risk assessments, sessions, bookings, pick-up routes, feedback and approved email notifications. The backend lives in `backend/` (Spring Boot 3, Java 21, microservices, MySQL, Kafka, Gradle); see `backend/README.md` for how to run it.

## Documentation
- `docs/requirements/SYSTEM_REQUIREMENTS.md`: system-wide requirements, including an appendix with the original spec.
- `CLAUDE.md`: root requirement index (glossary, cross-feature rules XF, assumptions A-xx, open questions Q-xx).
- `docs/features/<NN>-<slug>/CLAUDE.md`: requirements per feature; `TASKS.md`: remaining tasks (deleted once all are done).

## Agents (`.claude/agents/`)
| Agent | Model | Role |
|---|---|---|
| pm-writer | sonnet | Writes requirements + `TASKS.md` (difficulty ≤5, ≤20 non-test files per task) |
| pm-reviewer | opus | Reviews requirements and breakdown, at most 2 rounds, no saved review files |
| tester | sonnet | Writes unit and integration tests for **one task** before any code (TDD) |
| developer-be / developer-fe | sonnet | Implements until every test passes, following the skills |
| code-reviewer | sonnet | Checks regressions, duplication and performance; commits and pushes |

## Skills (`.claude/skills/`)
`clean-code-architecture` (shared) · `spring-boot-backend` · `microservice-architecture` · `react-frontend`.

## Workflow
```
pm-writer ⇄ pm-reviewer (max 2 rounds) ─APPROVED─► TASKS.md
  └─ per task T<NN>-<k> (difficulty ≤5, ≤20 non-test files):
       tester (unit + integration tests, failing)
         → developer (code until old and new tests pass)
         → code-reviewer ─CHANGES NEEDED─► developer
         → PASS: branch feat/<NN>-<task-slug> from develop, commit "feat(<scope>): ...",
                 push, remove the task from TASKS.md (delete the file after the last task)
```

## Conventions
- All repository content is written in English.
- Base branch: `develop`. Branches: `feat/<NN>-<slug>`, `fix/<NN>-<slug>`, `chore/...`, `docs/...`.
- Commits: Conventional Commits with scope (`feat(booking): ...`).
- One PR = one task, ≤20 non-test files.
- No cross-schema queries between services; never commit `.env` or secrets.
