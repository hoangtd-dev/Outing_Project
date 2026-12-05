# 14 Incident Management: Task breakdown

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version (root R8). |
| R1 | 2026-12-05 | Root R8.1: incidents live in **outing-service** (review #29). Scope extended to A-346..A-349 and the new fields; tasks re-cut (T14-3 split into T14-3 and T14-5). AC-TR-72 (entry point from route) assigned to T14-1. New ACs assigned. Grants by T12-0. |
| R2 | 2026-12-05 | Root R8.2: AC-IN-33 to T14-1; AC-IN-12 (T14-4) is API level. |

| ID | Name | Scope | Difficulty | Estimated files | Depends on |
|---|---|---|---|---|---|
| T14-1 | incident-create-submit | IN-01, IN-02, §3 report fields, §4 Draft/Submit, A-315, A-341, A-343, A-348 (report part), view audit via T13-2. AC-IN-01, 02, 03, 10, 11, 16, 17, 18, 19, 20, 28, 29, 33, AC-TR-72 | 4 | 18 non-test (incident entity, party entity, witness entity, 2 repos, service, scope resolver, controller, 4 DTO, mapper, migration, numbering, catalogue entries, notification hook); tests: 9 | T07-2, T09-2, T04-2, T13-2 |
| T14-2 | incident-classify-deadline | IN-03, IN-04, IN-05, A-340, A-345, A-346, A-349 (business-day calendar with configurable public holidays; DST-safe elapsed hours), edge 5. AC-IN-04, 05, 06, 14, 15, 30, 31 | 5 | 12 non-test (classification service, deadline calculator, holiday entity/repo/admin endpoint, overdue projection, controller, 2 DTO, migration, care-info client); tests: 8 | T14-1, T13-1, T07-16 |
| T14-3 | incident-notify-reports | IN-06, IN-07, A-347 (Commission notification, other notifications, follow-up/final reports). AC-IN-23, 24, 25 | 3 | 8 non-test (notification entity, report fields, repo, service, controller, 2 DTO, migration); tests: 4 | T14-2 |
| T14-5 | incident-close-amend-void | IN-08, IN-10, §4 Close/Reopen/Void, A-344, A-348 (investigation, actions, views). AC-IN-07, 08, 09, 21, 22, 26, 27 | 4 | 10 non-test (amendment entity, action entity, repo, state guard, service, controller, 3 DTO, migration); tests: 7 | T14-3 |
| T14-4 | incident-cross-feature | IN-09, BR-IN-1..4, XF-10.1 (API for T07-17), XF-10.2 (API for T04-6). AC-IN-12, 13, 32 | 3 | 5 non-test (list queries, open-incident API, controller, DTO, config); tests: 4 | T14-5 |

## Coverage
IN-01..IN-10, BR-IN-1..4 each in one task; AC-IN-01..33 each in exactly one task. Max difficulty 5 (T14-2); max 18 non-test files.
