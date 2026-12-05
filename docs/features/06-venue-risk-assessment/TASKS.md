# 06 Venue Risk Assessment: Task breakdown

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version, split from 06 `CLAUDE.md` (R2 final). Service: venue-service (with 05). Every requirement ID and AC belongs to exactly one task. |
| R1 | 2026-12-05 | Tasks-review round 1. **#3**: T06-1 depends on T05-1; T06-4 depends on T05-2; T06-8 depends on T07-2's sessions-by-venue API. **#4**: T06-4 adds an interim guard "block every question change on a used version" (RA-03.1 checked at save time) so T06-4/T06-5 merge independently before T06-6; T06-6 replaces the guard with creating version n+1. **#6**: permission seeding removed from T06-1, uses the permissions already seeded in identity-service (incl. `RiskAssessment / Assessments / Deactivate`, A-70); T06-1 file estimate reduced from 14 to 12. No disagreements. |
| R2 | 2026-12-05 | Translated to English. Permissions are granted to the Outing coordinator (root A-369, no Risk assessor role); task scope unchanged. |

General notes:
- 06 lives in venue-service with 05. T06-1 depends on T05-1 (Venue entity with Active, soft delete).
- RiskTemplate/RiskAssessment permissions (incl. Deactivate, A-70) are seeded in identity-service (UM-07, the single system-defined list) and granted to the Outing coordinator (A-369). 06 tasks only check permissions, they do not seed.
- "Estimated files" include controller, DTO, mapper, service, repository, entity, Flyway migration, Kafka event (if any) and tests.
- Versioning guard (review #4): from T06-4 on (once assessments reference versions), question changes on a used version are blocked with a clear message until T06-6 replaces the guard with creating version n+1. So questions of a created assessment never change (RA-03, A-27).

| ID | Name | Scope | Difficulty | Estimated files | Depends on |
|---|---|---|---|---|---|
| T06-1 | template-crud | RA-01 (create/view/list/edit/deactivate/reactivate/delete template, template-level: Name, Description, Global, Active). Uses permissions seeded in identity-service. AC-RA-01, AC-RA-02, AC-RA-03, AC-RA-42 | 2 | 12 (entity, repo, service, controller, 3 DTO, mapper, 1 migration, 3 tests) | T05-1 |
| T06-2 | template-questions | RA-04, RA-05, RA-06 (question CRUD/reorder on the latest version, no versioning yet; category grouping A-105; validation A-103). AC-RA-08, AC-RA-09, AC-RA-10, AC-RA-34 | 3 | 15 | T06-1 |
| T06-3 | template-copy | RA-02 (create from a source template, BR-3b, A-79; parent "deleted"). AC-RA-04, AC-RA-05 | 2 | 8 | T06-2 |
| T06-4 | assessment-create-answer | RA-07, RA-08 (Start assessment: venue Active, template Active, version with ≥1 question A-106; answers by answer type A-104; edit OutingCo reference, Expert analysis, Valid until while draft; BR-3a, BR-4). **Interim versioning guard:** saving a question change (T06-2) on a version referenced by any assessment (RA-03.1, incl. deleted drafts, checked at save time) is blocked. AC-RA-11, AC-RA-12, AC-RA-13, AC-RA-33, AC-RA-35 | 4 | 19 (2 entities: assessment, answer; guard + guard test) | T06-2, T05-2 |
| T06-5 | risk-score-publish | RA-09, RA-10 (interim formula A-100, label "interim, pending Q4"; Publish preconditions §4.1; locked after Publish A-27; BR-5; deleted/Inactive venue A-102; deleted template A-44; Valid until A-76). AC-RA-14, AC-RA-15, AC-RA-16, AC-RA-17, AC-RA-32, AC-RA-36, AC-RA-37, AC-RA-38, AC-RA-41, AC-RA-44 | 4 | 14 | T06-4 |
| T06-6 | template-versioning | RA-03, RA-03.1..RA-03.7 (replaces T06-4's interim guard with: used per version incl. deleted drafts, create version n+1 on save, old versions read-only, checked at save time incl. concurrency). AC-RA-06, AC-RA-07, AC-RA-29, AC-RA-30, AC-RA-31 | 4 | 12 | T06-5 |
| T06-7 | current-assessment-indicator | RA-11, RA-13, RA-13.1..RA-13.5, BR-1 (current by session date or today, A-26, A-50, A-101, timezone A-36; A-71 indicator API for 05 VN-04 and 07; display only, no notification). AC-RA-18, AC-RA-19, AC-RA-20, AC-RA-26, AC-RA-39, AC-RA-40, AC-RA-43, AC-RA-45 | 4 | 12 | T06-5. Note: AC-RA-18/20/39/40/43/45 are verified end-to-end once T07-3, T07-4, T07-11 exist; in this task the tester tests at indicator API level (venue + date, view permission) |
| T06-8 | assessment-list-delete-deactivate | RA-12, RA-14 (list by venue, view by permission GEN-06/A-41, A-109; delete/deactivate/reactivate; A-108/BR-7 warning with the number of affected Draft/Published sessions, using outing-service's sessions-by-venue API (T07-2); inactive cannot be answered/Published A-78; deleting a used template XF-03). AC-RA-21, AC-RA-22, AC-RA-23, AC-RA-24, AC-RA-25, AC-RA-27, AC-RA-28 | 4 | 16 | T06-7, T07-2 |

## Summary
- 8 tasks, maximum difficulty 4, at most 19 files per task.
- Requirement coverage: RA-01..RA-14 (incl. RA-03.1..03.7, RA-13.1..13.5). AC coverage: AC-RA-01..AC-RA-45, each AC in exactly one task.
