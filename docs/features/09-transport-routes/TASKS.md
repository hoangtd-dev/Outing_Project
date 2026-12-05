# 09 Transport & Routes: Task breakdown

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version, per `CLAUDE.md` 09 R-final and root R5.1. Service: transport-service. Each requirement and AC in exactly one task. |
| R1 | 2026-12-05 | Tasks-review round 1: route events (T09-2) and stop events plus "booking has stop" API (T09-3); real IDs as dependencies; T09-8 sole owner of the cross-service atomic mechanism (A-178); T09-1 split, new T09-12 (client/booking projections); AC moves (AC-TR-10, 51 to T09-4; 19, 49 to T09-7). |
| R2 | 2026-12-05 | Review round 2 #1: cycle T08-9 → T09-3 → T09-12 → T08-9 removed (booking deleted consumed in T09-10). APPROVED. |
| R3 | 2026-12-05 | Root R8.1: **translated to English**. R8 transport-service changes mapped to tasks (review #12): driver compliance TR-15 → T12-4; consent checks TR-14 → T13-6; vehicle/capacity/km TR-13 → T15-5; care summary TR-16 → T13-5; incident entry TR-16 → T14-1; venue timezone for Start route and the timezone-change reset → new T09-13. New ACs assigned: AC-TR-60 T12-4; AC-TR-61, 65, 66, 67, 68 T13-6; AC-TR-62, 63, 64, 69, 70 T15-5; AC-TR-71 T13-5; AC-TR-72 T14-1; AC-TR-30 moved from T09-6 to T09-13. |
| R4 | 2026-12-05 | Root R8.2: TR-16.1 → T13-5, TR-16.2 → T14-1; T09-13 owns AC-VN-46 (route reset on venue timezone change). |

## General notes
- Upstream: user events (T03-8, T03-1, T03-3, T03-6, T03-7); client events/API (T04-2, T04-3, T04-4, T04-6, T04-7); venue (T05-6, T05-9); session events (T07-2, T07-3, T07-5, T07-6, T07-8, T07-11, T07-12, T07-16); booking events (T08-1, T08-2, T08-4, T08-5, T08-6 in T09-12; T08-9 in T09-10).
- Providers: T09-2 (route events for T04-7, T07-14), T09-3 (stop events, "booking has stop" API for T04-7, T08-9), T09-8 (route checks and the atomic mechanism A-178 for 07/08).
- **R8 tasks implemented in transport-service but listed under their owning feature:** T12-4 (driver compliance gate), T13-6 (consents), T15-5 (vehicle, capacity, km), T13-5 (care summary scope uses route data), T14-1 (incident entry point).
- Geocoding/routing is external; T09-3, T09-4 use mockable adapters. Sending client data externally is subject to A-318 (T13-6) and Q72/Q104 (go-live).
- "Fixture" = test data set up directly in the database for states produced by later tasks.

| ID | Name | Scope | Difficulty | Estimated files | Depends on |
|---|---|---|---|---|---|
| T09-1 | user-session-projections | XF-02.2. User (Active/deleted, Route permissions A-110) and session (status, date, Start time, venue) projections; eligible driver list with warnings. No own AC (AC-TR-02 in T09-2); consumer contract tests | 3 | 8 non-test; tests: 4 | T03-8, T03-1, T03-3, T03-6, T03-7; T07-2, T07-3, T07-5, T07-6, T07-8, T07-11 |
| T09-12 | client-booking-projections | Client (name, address, Active/deleted, case manager) and booking projections. No own AC (AC-TR-04, 41 in T09-3); consumer contract tests | 3 | 8 non-test; tests: 4 | T04-2, T04-4, T04-6; T08-1, T08-2, T08-4, T08-5, T08-6 |
| T09-2 | route-crud | TR-01, TR-01.2, TR-01.3, TR-01.4, BR-09, BR-11. Route events. AC-TR-01, 02, 03, 23 (fixture), 45, 46, 48 (fixture), 52, 54 | 3 | 12 non-test; tests: 6 | T09-1 |
| T09-3 | stop-management | TR-01.1, TR-02, TR-02.1, TR-03.3 (geocode adapter; consent filter hook provided by T13-6), BR-02, BR-03, BR-04, BR-07. Stop events; "booking has stop" API. AC-TR-04, 05, 06, 28, 41, 47 | 4 | 14 non-test; tests: 6 | T09-2, T09-12 |
| T09-4 | route-optimise | TR-03, TR-03.1, TR-03.2 (routing adapter, A-171). AC-TR-07, 08, 09, 10, 34, 51 | 4 | 10 non-test; tests: 6 | T09-3 |
| T09-5 | route-view-sensitive | TR-04, TR-04.1 (Own, A-66, A-119, CL-03.2). AC-TR-24, 25, 26, 38, 39, 40, 59 | 3 | 6 non-test; tests: 7 | T09-3, T04-3, T04-7 |
| T09-6 | route-start | TR-09 (organisation timezone until T09-13), TR-09.1, TR-01.5, BR-01. AC-TR-11, 12, 13, 14, 29, 53 | 4 | 7 non-test; tests: 6 | T09-3 |
| T09-7 | pickup-skip-complete | TR-05, TR-05.1, TR-05.2, TR-06, TR-06.1, BR-05, BR-08. AC-TR-15, 16, 17, 18, 19, 27, 49, 50 | 4 | 7 non-test; tests: 8 | T09-6 |
| T09-8 | session-cancel-complete-cascade | TR-07, TR-10, BR-06, BR-10 (sole owner of A-178). Route checks for 07. AC-TR-20, 31, 32, 33 | 5 | 10 non-test; tests: 6 | T09-7, T07-6, T07-8 |
| T09-9 | session-edit-cascade | TR-08, TR-08.1, TR-08.2, TR-08.3 via T09-8. AC-TR-22, 43, 57, 58 | 4 | 6 non-test; tests: 4 | T09-8, T07-11, T07-12, T07-2 |
| T09-10 | booking-cancel-cascade | TR-02.2; booking deleted events (T08-9); A-178 via T09-8. AC-TR-21, 35, 36, 37, 44 | 5 | 7 non-test; tests: 5 | T09-7, T09-8, T08-4, T08-9 |
| T09-11 | address-change-cascade | TR-11 (A-172), TR-12 (XF-05.3, A-151); end-to-end AC-VN-40. AC-TR-42, 55, 56 | 3 | 6 non-test; tests: 4 | T09-4, T04-2, T05-6 |
| T09-13 | transport-venue-timezone | TR-09 and TR-10 in the venue timezone (A-306) via the session projection; venue timezone change → Optimised routes Draft (05 VN-05). AC-TR-30, AC-VN-46 | 3 | 5 non-test (projection field, start guard change, midnight rule change, venue event consumer, config); tests: 4 | T09-6, T09-8, T05-9, T07-16 |

## Coverage
- TR-01..TR-12 and children, BR-01..BR-11: each in exactly one task above. TR-13 (T15-5), TR-14 (T13-6), TR-15 (T12-4), TR-16.1 (T13-5), TR-16.2 (T14-1) are owned by the listed R8 tasks.
- AC-TR-01..AC-TR-72: each in exactly one task (R8 ACs as listed in R3).
- Max difficulty 5 (T09-8, T09-10); max 14 non-test files (T09-3).
