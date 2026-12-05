# 10 Feedback: Task breakdown

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version, per `CLAUDE.md` 10 R-final and root R5.1. Service: outing-service. Each requirement and AC in exactly one task. |
| R1 | 2026-12-05 | Tasks-review round 1: real IDs as dependencies; BR-03 in T10-1; A-128 only in T08-8 (T10-3 reuses). |
| R2 | 2026-12-05 | Root R8: T10-7 progress notes. |
| R3 | 2026-12-05 | Root R8.1: **translated to English**. T10-7 covers FB-04.1..04.3, BR-08 and ACs AC-FB-28..34. |
| R4 | 2026-12-05 | Root R8.2: AC-FB-35 added to T10-7. |

## General notes
- Upstream: 08 (T08-7, T08-8 incl. A-128), 07 (T07-2, T07-5, T07-6), 04 (T04-2, T04-4, T04-5, T04-6), 03 (Edit after Completed seeded), 13 (T13-2 shared view-audit component), 14 (T14-1 incident create).

| ID | Name | Scope | Difficulty | Estimated files | Depends on |
|---|---|---|---|---|---|
| T10-1 | feedback-create-list | FB-01 (create, view, list by session), FB-01.1, FB-02, BR-01, BR-02, BR-03 (A-120), BR-05. AC-FB-01, 02, 03, 06, 07, 08, 14, 24, 25 | 3 | 10 non-test; tests: 6 | T08-7; T07-5, T07-6 |
| T10-2 | feedback-edit-delete | FB-01.2, BR-04, BR-07 (A-126, A-129). AC-FB-04, 05, 22, 26 | 3 | 5 non-test; tests: 3 | T10-1 |
| T10-3 | booking-feedback-guards | FB-02.1, FB-02.2, BR-06 (reuses T08-8's A-128 mechanism). AC-FB-09, 21 | 3 | 3 non-test; tests: 3 | T10-1, T08-8 |
| T10-4 | case-manager-history | FB-03, FB-03.1, FB-01.4 (A-123, A-125). AC-FB-10, 11, 12, 13, 27 | 3 | 6 non-test; tests: 4 | T10-1, T04-2, T04-5 |
| T10-5 | deleted-inactive-client | FB-03.2 (A-65, A-154). AC-FB-15, 16, 17, 18, 23 | 3 | 4 non-test; tests: 4 | T10-2, T10-4, T04-4, T04-6 |
| T10-6 | missing-feedback-indicator | FB-01.3 feedback count (A-127). AC-FB-19, 20 | 2 | 4 non-test; tests: 2 | T10-5, T07-2, T07-6 |
| T10-7 | progress-notes | FB-04, FB-04.1..04.3, BR-08, progress-note count of FB-01.3, A-307 view audit via T13-2, A-312. AC-FB-28, 29, 30, 31, 32, 33, 34, 35 | 4 | 9 non-test (version entity, repo, migration, service, DTO fields, masking mapper, view-audit hook, indicator query change, incident link); tests: 6 | T10-2, T10-6, T13-2, T14-1 |

## Coverage
- FB-01..FB-04 with children, BR-01..BR-08: each in exactly one task (BR-08 retention is soft-delete behaviour verified in T10-7).
- AC-FB-01..AC-FB-35: each in exactly one task. Max difficulty 4; max 10 non-test files.
