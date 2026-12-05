# 07 Events & Sessions: Task breakdown

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version, split from `CLAUDE.md` 07 (R3 final). Service: outing-service (with 08). Every requirement and AC in exactly one task. XF-01, XF-05, XF-07 have their own tasks; route effects (09) split so booking parts can merge first. |
| R1 | 2026-12-05 | Tasks-review round 1: session events (created/updated, Published, Started, Completed, Cancelled, Deleted) in T07-2, 3, 5, 6, 8, 11, 12; session-by-venue API in T07-2 for T05-3, T06-8; real IDs as dependencies; seed removed from T07-1; T07-12 depends on T07-10; atomic guard owned by T09-8. No disagreements. |
| R2 | 2026-12-05 | Root R8: T07-15, T07-16, T07-17 added. |
| R3 | 2026-12-05 | Root R8.1: **translated to English**. T07-17 is the single owner of the Publish/Start/Complete hooks (review #27); T15-3, T13-7, T14-4, T15-6 only provide APIs. ACs AC-EV-58..60 to T07-17, AC-EV-61 to T07-16. T07-13 also checks roster entries (EV-02.2). |
| R4 | 2026-12-05 | Root R8.2: AC-EV-62 added to T07-17. |

General notes:
- outing-service holds 07, 08, 10, 14, 15 (staffing/work records). Event/Session permissions are seeded in identity-service (R8 grants by T12-0); 07 tasks only check them.
- **Session events (provider for 09, 11, 15, 16):** T07-2, T07-3, T07-5, T07-6, T07-8, T07-11, T07-12, each with contract tests.
- **Session-by-venue API (T05-3, T06-8):** T07-2.
- **Atomicity with Start route (A-178):** owned by T09-8; T07-7, T07-9, T07-12 only call it.
- **Email suggestion boundary:** T07-10 emits the suggestion (A-166); T11-8 opens the form.
- **Lifecycle hooks (review #27):** Publish/Start/Complete checks from 12/13/14/15 are wired only in T07-17.

| ID | Name | Scope | Difficulty | Estimated files | Depends on |
|---|---|---|---|---|---|
| T07-1 | event-crud | EV-01, EV-01.1 (Name ≤100, A-87; delete blocked with sessions). AC-EV-01, 02, 03, 04, 05 | 2 | 8 non-test; tests: 4 | 03 implemented |
| T07-2 | session-crud-draft | EV-02, EV-04 (create/view/list/edit Draft per event; Active venue; Date A-86, End > Start, Max 1..999; token A-80; Registration closes A-82, A-43; overdue flag). Events created/updated/deleted (Draft). Session-by-venue API. AC-EV-06, 07, 08, 09, 10 | 3 | 14 non-test; tests: 6 | T07-1, T05-2 |
| T07-3 | session-publish | EV-03 (Date/Venue/Max; Active venue XF-05.4, A-150; RA-13 and overdue warnings A-99). Publishes Published. AC-EV-11, 12, 13, 40 | 3 | 7 non-test; tests: 5 | T07-2, T06-7, T05-2 |
| T07-4 | session-assessment-warning | EV-02.3, EV-09 (A-71, A-44). AC-EV-14, 37, 38, 52 | 3 | 4 non-test; tests: 4 | T07-2, T06-7 |
| T07-5 | session-start-overdue | EV-05, EV-05.1, EV-08, EV-08.1 (Start when today ≥ Date in the organisation timezone until T07-16; Actual start A-83; waitlist warning; overdue/not completed; inactive venue after Publish). Publishes Started. AC-EV-15, 16, 17, 47, 48, 49 | 3 | 7 non-test; tests: 5 | T07-3, T08-2 |
| T07-6 | session-complete | XF-07.1..XF-07.3, BR-XF07 (block with Confirmed; Wait-listed → Cancelled via T08-5; Actual end; forbidden Draft → In progress/Completed). Publishes Completed. AC-EV-18, 19, 20 | 4 | 6 non-test; tests: 5 | T07-5, T08-5 |
| T07-7 | session-complete-route-cascade | XF-07.4, BR-XF07.4 (via T09-8 guard). AC-EV-50, 53 | 4 | 4 non-test; tests: 4 | T07-6, T09-8, T09-6 |
| T07-8 | session-cancel-booking-cascade | EV-06, EV-06.3, BR-XF01 (cancel Draft/Published; A-01, A-84; atomic; concurrent booking; forbidden transitions). Publishes Cancelled. AC-EV-21, 22, 23, 27, 35, 39, 41 | 5 | 8 non-test; tests: 6 | T07-3, T08-5 |
| T07-9 | session-cancel-route-guard | EV-06.1, XF-01.2 (via T09-8 guard). AC-EV-24, 25 | 4 | 4 non-test; tests: 4 | T07-8, T09-8 |
| T07-10 | session-email-prompt | EV-06.2 (suggestion after cancel and date/venue/time changes; A-166). AC-EV-26, 51 | 2 | 3 non-test; tests: 2 | T07-8, T11-3 |
| T07-11 | session-published-edit | EV-02.1, EV-07, BR-XF05.1, BR-XF05.2 (non-route part), BR-Ref. Publishes updated. AC-EV-30, 31, 34, 36, 43 | 5 | 8 non-test; tests: 6 | T07-4, T08-2 |
| T07-12 | session-edit-route-impact | XF-05.2 (route part), XF-05.5/BR-Time (A-98) via T09-8 guard; updated event with change type. AC-EV-32, 33, 42, 46 | 4 | 6 non-test; tests: 5 | T07-11, T07-10, T09-8 |
| T07-13 | session-delete | EV-02.2 (Draft and no booking/route/email/roster entry, A-45). AC-EV-28, 29 | 3 | 5 non-test; tests: 3 | T07-2, T08-1, T09-8, T11-3, T15-2 |
| T07-14 | session-driver-scope | §2 Driver View Own (A-66) using route events/API of 09. AC-EV-45 | 3 | 3 non-test; tests: 3 | T07-2, T09-2 |
| T07-15 | session-support-item | EV-10, A-305 (event default, session override, lookup for 08). AC-EV-54 | 2 | 7 non-test (2 migrations, event/session fields, validator, 2 DTO field sets, lookup field); tests: 3 | T07-2, T04-11 |
| T07-16 | session-venue-timezone | EV-11, A-306: venue timezone for Date validity, overdue, Start, Registration closes limit; provider of "session local date/time and offset" for 08, 12, 13, 14, 15; venue change across timezones. Also the Support worker Own-rostered View scope on sessions (A-332). AC-EV-44, 55, 61 | 4 | 9 non-test (timezone resolver, venue lookup field, overdue query, start guard, registration validator, provider API, event payload offset, roster scope resolver, config); tests: 6 | T07-5, T07-12, T05-9, T15-2 |
| T07-17 | lifecycle-ndis-checks | EV-03 staffing warning, EV-05.2 (ratio block/override with reason and Admin notification, compliance list, care warnings), EV-05.3 (incidents, work records). Single owner of these hooks. AC-EV-56, 57, 58, 59, 60, 62 | 4 | 8 non-test (publish hook, start hook, complete hook, override endpoint + DTO, notification sender, 3 client ports); tests: 6 | T07-6, T15-3, T13-7, T14-4, T15-6, T12-3 |

## Summary
- 17 tasks, max difficulty 5 (T07-8, T07-11), max 14 non-test files.
- Requirements: EV-01, EV-01.1, EV-02, EV-02.1..02.3, EV-03, EV-04, EV-05, EV-05.1..05.3, EV-06, EV-06.1..06.3, EV-07, EV-08, EV-08.1, EV-09, EV-10, EV-11. ACs AC-EV-01..62, each in exactly one task.
- Note: AC-EV-44 moved from T07-5 to T07-16 (venue timezone).
