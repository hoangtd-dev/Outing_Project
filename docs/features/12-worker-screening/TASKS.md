# 12 Worker Screening & Credentials: Task breakdown

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version (root R8). Service: identity-service. |
| R1 | 2026-12-05 | Root R8.1 (review round 1): new T12-0 owns all R8 role/permission grants (review #19, A-367) after every R8 catalogue entry; catalogue entries stay in each feature's first task. T12-4 is transport-service only; the roster gate and AC-WS-10, AC-WS-12 belong to T15-2; AC-WS-19 moved to T12-4. New ACs AC-WS-20..26 assigned. Dependencies re-checked: acyclic. |

| ID | Name | Scope | Difficulty | Estimated files | Depends on |
|---|---|---|---|---|---|
| T12-1 | credential-type-crud | WS-01, A-320, A-322, A-328 (Team leader flag); permission catalogue entries (Worker/*). AC-WS-01, AC-WS-02, AC-WS-18 | 2 | 12 non-test (entity, repo, service, controller, 3 DTO, mapper, migration, seed types, catalogue entries, validator); tests: 4 | T03 (implemented) |
| T12-2 | credential-crud-verify | WS-02, WS-03, WS-07, §4, A-321, A-324, A-325, BR-WS-3, BR-WS-4. AC-WS-03, 04, 05, 06, 07, 15, 16, 17, 20, 21, 22, 23, 26 | 4 | 15 non-test (entity, repo, service, lifecycle guard, controller, 4 DTO, masking mapper, migration, verify/revoke endpoint, own-view endpoint, event publisher); tests: 9 | T12-1 |
| T12-3 | compliance-evaluation-api | WS-04, WS-04.1, WS-04.2, WS-04.3, BR-WS-1 (API "is user U compliant for kind K on local date D [+ children flag]" with reasons and under-18 warning; credential-changed events). AC-WS-24, AC-WS-25 | 3 | 8 non-test (evaluator, query, controller, 2 DTO, DOB lookup, event payload, config); tests: 5 | T12-2 |
| T12-4 | driver-assignment-gate | WS-05 transport-service part, XF-08.1/08.2 for routes (driver assignment and Start route; caller passes the session local date from T07-16), 09 TR-15. AC-WS-08, 09, 11, 19, AC-TR-60 | 4 | 6 non-test (compliance client, assignment guard, start guard, error DTO, local-date provider client, config); tests: 6 | T12-3, T09-2, T09-6, T07-16 |
| T12-5 | expiry-warnings | WS-06, XF-08.3 (expiring list; warnings on future sessions/routes). AC-WS-13, AC-WS-14 | 3 | 8 non-test (list query, controller, DTO, scheduled evaluation, warning projection, 2 event consumers, config); tests: 4 | T12-3, T15-2, T09-2 |
| T12-0 | r8-roles-grants | A-367: one-off R8 seed for new and existing installations: creates Support worker if absent, grants R8 permissions to Administrator and the R8 seed role per root §3.3; never alters custom roles or removed grants (A-211). No AC of its own beyond integration tests of root §3.3 | 3 | 4 non-test (seed migration, grant definitions, idempotency guard, config); tests: 4 | T12-1, T13-1, T14-1, T15-1, T15-4, T15-6, T16-1, T08-16 |

## Coverage
- WS-01..WS-07 (WS-05 roster part owned by T15-2), BR-WS-1..4: each in one task.
- AC-WS-01..26 each in exactly one task (AC-WS-10, AC-WS-12 in T15-2).
- Max difficulty 4; max 15 non-test files. T12-0 is listed last because it depends on all R8 catalogue entries.
