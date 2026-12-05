# OutingCo

Nền tảng web nội bộ quản lý outing (client, venue, session, booking, route, feedback, email). Backend: `backend/` (Spring Boot 3, Java 21, microservice, MySQL, Kafka). Hướng dẫn chạy: `backend/README.md`.

## Tài liệu
- `docs/requirements/SYSTEM_REQUIREMENTS.md`: requirement toàn hệ thống (kèm phụ lục spec gốc).
- `CLAUDE.md`: index requirement (glossary, XF, A-xx, Q-xx).
- `docs/features/<NN>-<slug>/CLAUDE.md`: requirement từng feature; `TASKS.md`: task còn lại (xoá khi code xong).

## Agent (`.claude/agents/`)
| Agent | Model | Vai trò |
|---|---|---|
| pm-writer | sonnet | Viết requirement + `TASKS.md` (task độ khó ≤5, ≤20 file) |
| pm-reviewer | opus | Review requirement + breakdown tối đa 2 vòng, không lưu file review |
| tester | sonnet | Viết test cho **1 task** trước khi code (TDD) |
| developer-be / developer-fe | sonnet | Code cho pass hết test, theo skill |
| code-reviewer | sonnet | Chống regression, trùng lặp, chưa tối ưu; commit + push |

## Skill (`.claude/skills/`)
`clean-code-architecture` (chung) · `spring-boot-backend` · `microservice-architecture` · `react-frontend`.

## Luồng
```
pm-writer ⇄ pm-reviewer (tối đa 2 vòng) ─APPROVED─► TASKS.md
  └─ mỗi task T<NN>-<k> (độ khó ≤5, ≤20 file):
       tester (viết test, đang fail)
         → developer (code tới khi pass hết test cũ + mới)
         → code-reviewer ─CẦN SỬA─► developer
         → ĐẠT: branch feat/<NN>-<task-slug>, commit "feat(<scope>): ...", push, xoá task khỏi TASKS.md (hết task thì xoá file)
```

## Quy ước
- Branch: `feat/<NN>-<slug>`, `fix/<NN>-<slug>`. Commit: Conventional Commits (`feat(booking): ...`).
- Mỗi PR = 1 task, ≤20 file.
- Không query chéo schema giữa service; không commit `.env`/secret.
