# 04 Client Management: Task breakdown

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version, per feature 04 `CLAUDE.md` R3. |
| R1 | 2026-12-05 | Tasks-review R1. #1 client events (created, updated incl. address change, deactivated/reactivated, case manager changed, deleted) in T04-2, T04-4, T04-5, T04-6; T04-2 adds a client lookup API and a count API of non-deleted clients per case manager for T03-9. #2 price lookup in T04-1, client lookup in T04-2; T04-8 integration tests only; T04-6 depends on T08-11. #3 real task IDs. #13 T04-2 minimal masking; list/sort/Own scope split into T04-9. |
| R2 | 2026-12-05 | Root R8: added T04-10, T04-11, T04-12. |
| R3 | 2026-12-05 | Root R8.1: **translated to English**. T04-3 no longer covers A-155 (Superseded); T04-12 is the only owner of sensitive-data view audit (A-307). T04-10 adds the claiming system client ID (A-336) and AC-CL-51; T04-13 adds Support worker Own-rostered scope (AC-CL-52); T04-6 adds the open-incident guard (AC-CL-53). AC-CL-54 added to T04-10. |

## Tasks
| ID | Name | Scope | Difficulty | Estimated files | Depends on |
|---|---|---|---|---|---|
| T04-1 | service-price-crud | CL-05, lifecycle §4.2, A-37, A-60. Service price lookup API for 08 (Active, not deleted, current price, BR-2). AC-CL-16, 17, 18, 21, 35, 37 | 2 | 11 non-test (controller, 3 DTO, mapper, service, repo, entity, migration, lookup endpoint, lookup DTO); tests: 4 | – (03 auth/seed done) |
| T04-2 | client-profile-core | CL-01 (create, view, edit), CL-01.1, A-25 case manager Own on view/edit, GEN-09/A-39/A-152, A-55, A-58, A-59, A-67. Minimal masking on detail. Client lookup API for 08, 10; count API for T03-9. Publishes client created/updated (incl. address-change flag for A-172). AC-CL-01, 02, 03, 04, 05, 06, 23, 24, 33, 34, 39, 41 | 4 | 13 non-test (controller, 3 DTO, masking mapper, service, scope check, address/EC validator, repo, entity, migration, lookup/count endpoint, event publisher); tests: 7 | T03-8 |
| T04-9 | client-list-scope | CL-01 (list), GEN-04, A-25 Own on lists, masking on lists. AC-CL-15, 22, 30 | 2 | 4 non-test; tests: 3 | T04-2 |
| T04-3 | client-sensitive-data | CL-03, CL-03.1, CL-04, CL-04.1..04.3, BR-3, A-57 (writing sensitive fields, audit-trail masking, sort guard). AC-CL-14, 25, 26, 27, 43, 44 | 3 | 4 non-test; tests: 7 | T04-2, T04-9 |
| T04-4 | client-deactivate-reactivate | Lifecycle §4.1 Active ↔ Inactive, CL-01.2, A-51. Publishes deactivated/reactivated. AC-CL-36, 38 | 2 | 3 non-test; tests: 4 | T04-2, T04-9 |
| T04-5 | client-reassign | CL-02, CL-02.1, CL-02.2, XF-02.2, XF-02.3, A-65. Publishes case manager changed. AC-CL-10, 11, 12, 13, 32, 42 | 3 | 6 non-test; tests: 6 | T04-2, T04-4, T03-8 |
| T04-6 | client-delete-guard | CL-01 (delete), XF-03 (client), A-154, XF-10.2 (open-incident guard via T14-4 API). Publishes deleted. AC-CL-08, 09, 45, 53 (feedback part of AC-CL-09 end-to-end after T10-5) | 3 | 6 non-test (service, booking port, incident port, error DTO, event payload, config); tests: 7 | T04-2, T08-11, T14-4 |
| T04-7 | driver-scope-own | A-25, A-66 driver Own via route/stop data of 09. AC-CL-28, 29 | 3 | 2 non-test; tests: 4 | T04-3, T09-3, T09-7 |
| T04-8 | booking-integration-tests | Integration tests only: BR-1, BR-2, CL-03.2, CL-03.3, CL-06, A-23, A-65. AC-CL-07, 19, 20, 31, 40 | 2 | 0 non-test; tests: 5 | T04-1, T04-3, T04-4, T08-1, T08-6, T09-5 |
| T04-10 | client-ndis-fields | CL-07, CL-03.4, A-302, A-303, A-336; plan-end lookup for 08; masking via the existing mapper. AC-CL-46, 47, 48, 51, 54 | 3 | 8 non-test (migration, entity fields, validator, 3 DTO field sets, mapper masking, lookup fields); tests: 5 | T04-3 |
| T04-11 | support-item-fields | CL-05.1, A-304; lookup API returns support item and unit. AC-CL-49 | 2 | 5 non-test; tests: 2 | T04-1 |
| T04-12 | sensitive-view-audit | BR-4, A-307 for client sensitive data using the shared view-audit component (T13-2). AC-CL-50 | 2 | 3 non-test (hook, context mapping, config); tests: 2 | T04-3, T13-2 |
| T04-13 | support-worker-scope | §2 Own-rostered scope (A-332) on client profile and sensitive data via roster API (T15-2). AC-CL-52 | 3 | 3 non-test (scope resolver, roster client, config); tests: 3 | T04-3, T15-2 |

## Coverage
- CL-01..CL-07 and children, BR-1..BR-5 each in exactly one task (CL-01 split: create/view/edit T04-2, list T04-9, delete T04-6; BR-5 is a soft-delete rule already implemented, verified in T04-6).
- AC-CL-01..54: each in exactly one task.
- Providers: price lookup (T04-1), client lookup/count (T04-2), client events (T04-2, T04-4, T04-5, T04-6).
- Q15 (blocking) and Q17/Q104/Q106 (go-live) do not block tasks.
