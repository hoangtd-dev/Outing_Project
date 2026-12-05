# 15 Staffing, Ratios, Vehicles & Work Records: Task breakdown

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version (root R8). Staffing/work records in outing-service; vehicles in transport-service. |
| R1 | 2026-12-05 | Root R8.1: T15-2 is the sole owner of the roster credential gate (AC-WS-10, AC-WS-12 moved here). T15-3 provides ratio APIs only; Publish/Start hooks are in T07-17, booking hook in T08-13 (review #27). AC-CC-14 → T15-1; AC-SV-09 → T15-5. New T15-7 (payroll employee ID, A-336) and ACs AC-SV-21..34 assigned. Grants by T12-0. |

| ID | Name | Scope | Difficulty | Estimated files | Depends on |
|---|---|---|---|---|---|
| T15-1 | session-ratio-fields | SV-01, §3.1, A-350; catalogue entries; Support worker role definition for T12-0. AC-SV-01, AC-SV-02, AC-CC-14 | 3 | 9 non-test (migration, session fields, ratio value object, calculator, care-facts client, DTO fields, catalogue entries, event payload field, config); tests: 4 | T07-2, T13-7 |
| T15-2 | roster-staff | SV-02, §3.2, §4.1, A-353, XF-08.1 roster gate via T12-3 (passing the session local date), BR-SV-4 roster part; roster API for T13-5, T12-5, T04-13, T08-15, T07-16. AC-SV-03, 04, 19, 23, 34, AC-WS-10, AC-WS-12 | 4 | 14 non-test (roster entity, repo, service, overlap checker, compliance client, state guard, controller, 3 DTO, mapper, migration, lookup API, user-event consumer); tests: 8 | T15-1, T12-3 |
| T15-3 | ratio-apis | SV-03, SV-04, SV-05, A-317, A-352 override record support, BR-SV-3. AC-SV-05, 06, 07, 08, 21, 22 | 4 | 6 non-test (evaluator, route-status client, controller, 2 DTO, config); tests: 6 | T15-2, T09-6 |
| T15-4 | vehicle-crud | SV-06 vehicle part, §3.3, §4.3, A-354, GEN-03, owner XF-02.8 effect. AC-SV-10, 11, 24, 25, 31 | 3 | 13 non-test (entity, repo, service, controller, 3 DTO, mapper, migration, validator, lookup API, catalogue entry, user-event consumer); tests: 6 | T03 (implemented) |
| T15-5 | route-vehicle-capacity | SV-06 route part, SV-07, SV-08, §3.4, A-355, A-356, 09 TR-13. AC-SV-09, 12, 13, 14, AC-TR-62, 63, 64, 69, 70 | 4 | 10 non-test (route fields migration, vehicle selection guard, capacity evaluator, wheelchair-facts client, optimise/start guards, DTO fields, km fields, vehicle-change reset); tests: 8 | T15-4, T09-4, T09-8, T13-7 |
| T15-6 | work-records | SV-09, SV-10, SV-11, SV-12, SV-13, §3.5, §4.2, BR-SV-1, BR-SV-2, BR-SV-4 work-record part, A-357, A-358, A-359. AC-SV-15, 16, 17, 18, 20, 26, 27, 28, 29, 30, 33 | 5 | 18 non-test (work record, break, travel entities, 2 repos, service, state guard, validator, prefill from roster/route, controller, 4 DTO, mapper, migration, status API); tests: 9 | T15-2, T15-5, T09-8 |
| T15-7 | payroll-employee-id | A-336 staff payroll employee ID (identity-service field and lookup for EX-02). AC-SV-32 | 2 | 5 non-test (migration, entity field, DTO field, validator, lookup field); tests: 2 | T03 (implemented) |

## Coverage
SV-01..SV-13, BR-SV-1..4 each in one task; AC-SV-01..34 each in exactly one task. Max difficulty 5 (T15-6); max 18 non-test files.
