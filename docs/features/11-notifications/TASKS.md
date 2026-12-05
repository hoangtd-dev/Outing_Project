# 11 Notifications: Task breakdown

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version, per `CLAUDE.md` 11 R2 and root R5.1. Service: notification-service (skeleton), sending via SMTP. Each requirement and AC in exactly one task. |
| R1 | 2026-12-05 | Tasks-review round 1: real IDs as dependencies (T11-1 → seeded permissions; T11-2 → T03-8, T03-1, T03-3, T03-6, T03-7; T11-3 → T07-2, T07-8; T11-8 → T07-8, T07-11, T07-12). T11-2 also depends on T11-1. Basic Send lock moved to T11-5; T11-7 keeps the rest of NT-06.6. Boundary with 07: T07-10 emits the suggestion (A-166), T11-8 opens the form. |
| R2 | 2026-12-05 | Root R8.2: **translated to English**. NT-04.3 (extended A-162 reminder) and AC-NT-46 added to T11-3. |

## General notes
- Upstream: 03 (user events from T03-8, T03-1, T03-3, T03-6, T03-7; permissions seeded), 07 (T07-2, T07-8 session events; T07-8, T07-11, T07-12 suggestion signals).
- Provider for 07: T11-3 offers the "session has email" check (T07-13) and the compose form (T07-10).
- SMTP is external; T11-5 and T11-6 use a mockable adapter for Delivered/Failed/Unknown (timeout).

| ID | Name | Scope | Difficulty | Estimated files | Depends on |
|---|---|---|---|---|---|
| T11-1 | email-templates | NT-01 (A-130, A-160, A-163). AC-NT-01, 02 | 2 | 8 non-test; tests: 4 | Notification permissions seeded (03 implemented) |
| T11-2 | email-groups-members | NT-02 (CRUD), NT-03, NT-03.1 (A-131, A-167); staff user projection from 03 events. AC-NT-04, 07, 08, 32, 35, 37, 39, 43 | 3 | 12 non-test; tests: 6 | T11-1, T03-8, T03-1, T03-3, T03-6, T03-7 |
| T11-3 | session-email-draft | NT-04, NT-04.2, NT-04.3, NT-02.1, BR-01, BR-06; session projection; "session has email" check for 07. AC-NT-03, 05, 06, 09, 11, 23, 40, 46 | 3 | 12 non-test; tests: 7 | T11-1, T11-2, T07-2, T07-8 |
| T11-4 | email-approval | NT-05, NT-05.1, NT-05.2, BR-02 (A-134, A-165, A-168). AC-NT-12, 13, 24, 29, 36, 38 | 4 | 6 non-test; tests: 5 | T11-3 |
| T11-5 | email-send-smtp | NT-06, NT-06.1, NT-06.2, NT-06.3, NT-06.5, BR-03, BR-04, BR-05; basic Send lock of NT-06.6. AC-NT-14, 15, 16, 18, 28 | 5 | 10 non-test; tests: 6 | T11-4 |
| T11-6 | email-retry | NT-06.4 (A-139, A-164, A-136) using T11-5's lock. AC-NT-17, 26, 27, 42, 44, 45 | 4 | 4 non-test; tests: 5 | T11-5 |
| T11-7 | email-concurrency-delete-history | Rest of NT-06.6, NT-07, BR-07 (A-137, A-165). AC-NT-19, 20, 21, 22, 30, 31, 33, 34, 41 | 4 | 6 non-test; tests: 7 | T11-6 |
| T11-8 | compose-suggestion | NT-04.1 (A-03, A-166): receive 07's suggestion signal and open the form. AC-NT-10, 25 | 2 | 4 non-test; tests: 2 | T11-3, T07-8, T07-11, T07-12 |

## Coverage
- NT-01..NT-07 with children, BR-01..BR-07: each in one task, except NT-06.6 deliberately split between T11-5 (basic lock) and T11-7 (full concurrency).
- AC-NT-01..AC-NT-46: each in exactly one task. Max difficulty 5 (T11-5); max 12 non-test files.
