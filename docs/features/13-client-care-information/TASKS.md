# 13 Client Care Information & Consents: Task breakdown

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version (root R8). Service: client-service. |
| R1 | 2026-12-05 | Root R8.1: T13-2 builds the **shared view-audit component** in the common module (CC-09, review #10) and applies it in client-service. T13-6 implements TR-14 in transport-service incl. the enforcement setting (A-316) and the A-318 exclusion rule. T13-7 provides APIs only; hooks are owned by T07-17 and T08-13 (review #27). AC-CC-14 moved to T15-1. New ACs assigned. Grants by T12-0. |
| R2 | 2026-12-05 | Root R8.2: AC-CC-13 (T13-7) and AC-CC-29 (T13-2) are API/contract level; end-to-end counterparts AC-BK-75 (T08-13), AC-IN-33 (T14-1), AC-FB-35 (T10-7). |

| ID | Name | Scope | Difficulty | Estimated files | Depends on |
|---|---|---|---|---|---|
| T13-1 | care-info-core | CC-01, §3.1, §3.2, BR-CC-1, BR-CC-2, A-332 scope for Admin/Case manager/Coordinator, A-333; catalogue entries. AC-CC-01, 02, 03, 06, 16, 17, 23, 26, 31, 33 | 4 | 18 non-test (4 entities, 2 repos, service, validator, controller, 4 DTO, mapper, migration, catalogue entries, event publisher); tests: 8 | T04-2, T04-5 |
| T13-2 | shared-view-audit | CC-09, A-307: common-module view-audit component (record, store per service, context types) and its use in client-service care views. AC-CC-04, AC-CC-29 (contract level) | 3 | 7 non-test (component API, recorder, store entity, migration template, client-service interceptor, context enum, config); tests: 4 | T13-1 |
| T13-3 | care-review | CC-02, A-330. AC-CC-05 | 2 | 5 non-test; tests: 2 | T13-1 |
| T13-4 | consents | CC-03, CC-04 setting (A-316), §3.3, §4, A-331, A-335; API "consent type C current for client X on date D"; consent-changed events. AC-CC-07, 18, 19, 27, 28, 30 | 4 | 14 non-test (consent entity, history entity, type entity, repo x2, service, state guard, setting endpoint, controller, 3 DTO, migration); tests: 7 | T13-1 |
| T13-5 | care-summary-scoped | CC-06, A-332 support worker/driver windows, emergency contact join, view audit. AC-CC-11, 12, 32, AC-TR-71 | 4 | 9 non-test (summary query, scope resolver, roster client, route client, controller, DTO, mapper, audit hook, config); tests: 6 | T13-2, T13-4, T15-2, T09-3 |
| T13-6 | consent-transport-routing | CC-04, CC-05, XF-09.1, XF-09.2, 09 TR-03.3 filter, TR-14.1..14.3, edge 1 and 5 (transport-service). AC-CC-08, 09, 10, 15, 20, 24, 25, AC-TR-61, 65, 66, 67, 68 | 5 | 10 non-test (consent client, stop guard, optimise/start/vehicle-change checks, exclusion planner, geocode filter, event consumer, warning field migration, error DTO, setting client, config); tests: 9 | T13-4, T09-3, T09-4, T09-6, T15-5 |
| T13-7 | care-warning-fact-apis | CC-07, CC-08, A-310 (warnings API and facts API; no hooks). AC-CC-13, 21, 22 | 3 | 6 non-test (2 query services, controller, 2 DTO, emergency-contact lookup); tests: 4 | T13-3 |

## Coverage
CC-01..CC-09, BR-CC-1..4 each in one task (BR-CC-3 = text change in 11, recorded in root A-162 note; BR-CC-4 by 08 T08-16 and 14). AC-CC-01..33 each in exactly one task (AC-CC-14 in T15-1). Max difficulty 5; max 18 non-test files.
