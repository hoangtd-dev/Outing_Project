# 16 Data Exports: Task breakdown

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version (root R8). |
| R1 | 2026-12-05 | Root R8.1: shared export library in the common module (T16-1, review #30); datasets implemented per owning service; T16-4 split into T16-4 (credentials, identity-service) and T16-10 (incident register, outing-service); T16-5 split per service into T16-5 (client-service), T16-7 (outing-service), T16-8 (transport-service), T16-9 (identity-service). T16-6 dependencies T16-1, T13-2, T04-12, T10-7, T14-4 (review #10). AC-EX-09 moved to T16-2. New ACs assigned. Export catalogue entries in T16-1; grants by T12-0. |
| R2 | 2026-12-05 | Root R8.2: AC-EX-23 → T16-8, AC-EX-24 → T16-9, AC-EX-25 (single-client redaction) → T16-7. |

| ID | Name | Scope | Difficulty | Estimated files | Depends on |
|---|---|---|---|---|---|
| T16-1 | export-library | §3 (A-360, A-366), BR-EX-2 (background job, 24-hour requester-only download), export-run audit, catalogue entries for all Export permissions. AC-EX-06, AC-EX-11 | 4 | 14 non-test (common-module job API, CSV writer, column spec, runner, storage port, cleanup job, job entity, repo, migration template, controller, 2 DTO, catalogue entries, audit recorder); tests: 6 | T03 (implemented) |
| T16-2 | attendance-dataset | EX-01, EX-08, BR-EX-1, A-362 (outing-service; transport columns via T16-8 API). AC-EX-01, 02, 03, 04, 09, 10, 13, 14, 22 | 4 | 8 non-test (query, row mapper, client-fields client, route-facts client, ratio snapshot read, column spec, filter validator, registration); tests: 7 | T16-1, T08-13, T08-14, T15-3, T04-10, T16-8 |
| T16-3 | staff-work-dataset | EX-02, A-365 (outing-service). AC-EX-05, 15, 16 | 3 | 7 non-test (query, 3 mappers, payroll-ID client, column spec, registration); tests: 4 | T16-1, T15-6, T15-7 |
| T16-4 | credential-dataset | EX-03 (identity-service). AC-EX-17 | 2 | 3 non-test (query, mapper, registration); tests: 2 | T16-1, T12-3 |
| T16-10 | incident-register-dataset | EX-05 incl. restrictive practice uses (outing-service). AC-EX-18, 19 | 3 | 5 non-test (2 queries, 2 mappers, registration); tests: 3 | T16-1, T14-4, T08-16 |
| T16-5 | client-service-datasets | EX-04, EX-07 client part (clients, care, consents), A-361, per-record view audit. AC-EX-07, 08, 20 | 4 | 8 non-test (3 queries, 3 mappers, include-deleted option, registration); tests: 5 | T16-1, T13-4, T04-12 |
| T16-7 | outing-service-migration | EX-07 outing part (events/sessions, bookings, feedback + progress-note versions, roster entries), single-client filter with redaction across services (A-335). AC-EX-21, 25 | 4 | 9 non-test (4 queries, 4 mappers, registration); tests: 4 | T16-1, T10-7, T15-2, T16-5, T16-8 |
| T16-8 | transport-service-datasets | EX-07 transport part (routes, stops, vehicles) and route-facts API for EX-01. AC-EX-23 | 3 | 6 non-test (2 queries, 2 mappers, route-facts API, registration); tests: 3 | T16-1, T15-5 |
| T16-9 | identity-service-migration | EX-07 staff users (no passwords; payroll employee ID). AC-EX-24 | 2 | 3 non-test; tests: 2 | T16-1, T15-7 |
| T16-6 | access-log-export | EX-06: collects view-audit stores of client-, outing- and transport-service plus export audit. AC-EX-12 | 3 | 5 non-test (3 store readers, merger, registration); tests: 3 | T16-1, T13-2, T04-12, T10-7, T14-4 |

## Coverage
EX-01..EX-08, BR-EX-1..2 each in one task (EX-07 split per service as listed). AC-EX-01..25 each in exactly one task. Max difficulty 4; max 14 non-test files. T16 tasks are delivered last (root §9 order).
