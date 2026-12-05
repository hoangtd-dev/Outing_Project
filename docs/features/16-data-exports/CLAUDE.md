# 16 Data Exports

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version (root R8). Owner of XF-12. No payroll logic, no claim generation, no PRODA/portal integration. |
| R1 | 2026-12-05 | Root R8.1 (review round 1): register references aligned with root (A-360..A-366; R0 cited A-365/A-366 before they existed). EX-01 adds transport columns (transported, route ID, route km, passenger count), counting staff, absence category, claiming client ID; EX-02 adds venue state/timezone, payroll employee ID, default status filter Approved (A-365); EX-05 includes restrictive practice uses (08 BK-12); EX-07 adds feedback and progress notes, routes and stops, roster entries; per-dataset permissions incl. EX-03, EX-04; shared export library in the common module with per-service datasets (A-366); EX-06 collects each service's view-audit store. New ACs AC-EX-13..AC-EX-22. No disagreements. |
| R2 | 2026-12-05 | Root R8.2: EX-07 single-client redaction (A-335, Q119); AC-EX-23 (transport datasets, T16-8), AC-EX-24 (staff users without password, T16-9), AC-EX-25 (redaction, T16-7). |

---

## 1. Purpose & Scope
**Purpose:** export complete, standards-aligned records so payroll (SCHADS-based), NDIS claiming systems, auditors and migrations can consume them.

**In scope:** EX-01..EX-08. **Out of scope:** import (Q140), scheduled delivery, API integrations, claim/bulk-payment files, pay calculations, Commission reporting.

---

## 2. Actors & Permissions
| Resource / Feature / Action | Seed role |
|---|---|
| Export / Attendance dataset / Run (EX-01) | Administrator |
| Export / Staff work dataset / Run (EX-02) | Administrator |
| Export / Credential dataset / Run (EX-03) | Administrator |
| Export / Care dataset / Run (EX-04) | Administrator; also requires `Client / Care information / View` All (A-361) |
| Export / Incident register / Run (EX-05) | Administrator |
| Export / Access log / Run (EX-06) | Administrator |
| Export / Migration datasets / Run (EX-07) | Administrator |

Each run is audited (who, when, dataset, filters, row count) and counts as a view of every sensitive record included (A-307).

---

## 3. Common format (A-360)
CSV, UTF-8, comma separated, header row, RFC 4180 quoting; dates `YYYY-MM-DD`; date-times ISO 8601 with the session venue offset (A-306); money 2 decimals without symbol (AUD, A-37); durations in minutes (integer) and hours (2 decimals); booleans `Y`/`N`; documented stable column names; system IDs included; deterministic ordering (date, then ID). Implemented by a shared export library in the common module; each service produces the datasets for its own data (A-366).

---

## 4. Functional requirements
- **EX-01 Attendance & cancellation dataset** (claiming). Filter: session date range (required, ≤93 days, A-362); option "include all cancellations". One row per booking that is Attended, Absent, or Cancelled with short-notice = Y (all Cancelled when the option is set). Columns: booking ID; client ID; client name; claiming system client ID (A-336); NDIS participant number; plan management type; plan manager name/email; session ID; event name; session date; scheduled start/end; actual check-in/out; duration minutes and hours; duration source (actual/scheduled); support item number and unit; price (informational); group ratio; group size (Attended clients on the session); counting staff at Start (A-317); client support ratio need; attendance status; absence category; absence reason; cancelled at; cancellation initiator; short-notice flag; applied notice period (days); transported (Y if the client had a Picked up stop); route ID; route km (total of that route); passenger count (Picked up stops on that route); venue name, state, timezone; case manager name.
- **EX-02 Staff work dataset** (payroll). Filters: date range (required) and status (default **Approved**, A-365). Main file: one row per work record — staff ID, payroll employee ID (A-336), staff name, email, context (Session/Route), session/route ID, event name, venue name, venue state, venue timezone, role on session, rostered start/end, actual start/end, total paid/unpaid break minutes, private vehicle km, sleepover = N/A, status, approved by/at. Linked files by work record ID: breaks (start, end, paid) and travel segments (from, to, start, end, km, vehicle type, between-clients flag). No pay values (A-357).
- **EX-03 Credential dataset:** staff ID, name, type, number, issuing state, issue/expiry dates, verification status, verified by/at/method, revoked at/reason, compliance per kind today.
- **EX-04 Client care & consent dataset** (migration): care items, single-value fields, consents with history; requires A-361; every client row view-audited.
- **EX-05 Incident register:** one row per incident (number, context IDs, dates, type, category, deadline, notification date/reference, follow-up/final report dates, status, closed at, Voided flag); Description and investigation text only when "include narrative" is chosen. Linked file: restrictive practice uses (08 BK-12: booking, client, session, practice type, authorised, start, end, staff, description) for the provider's monthly reporting.
- **EX-06 Access log export:** view-audit records collected from every service's store (13 CC-09) plus export-run audit, filtered by date range.
- **EX-07 Migration datasets:** clients (04 incl. NDIS fields), staff users (no passwords; incl. payroll employee ID), venues, events/sessions, bookings, feedback and progress notes (with versions), routes and stops, roster entries, vehicles; inactive included; soft-deleted only when "include deleted" is chosen (flagged). Filter "single client" produces all records of one client (interim support for APP 12 access requests, A-335, Q119) with **redaction**: rows and columns about other clients are excluded (e.g. other stops of the route, other bookings of the session, group lists); staff personal information is excluded (staff names replaced by their role on the record; no staff emails, phones, payroll IDs, credential data or work records); incident narrative is excluded unless it concerns only this client.
- **EX-08** Exports never change data; identical filters on unchanged data give identical files.

---

## 5. Business rules
- BR-EX-1 Stored values only, never recomputed (A-363).
- BR-EX-2 Large exports run in the background; downloadable by the requester only for 24 hours (A-364).

---

## 6. Cross-feature impacts
Upstream: 03, 04, 07, 08, 09, 10, 12, 13, 14, 15. No downstream.

---

## 7. Acceptance criteria
AC-EX-01 [EX-01] Given 3 Attended, 1 Absent, 1 short-notice and 1 normal cancellation When exporting Then 5 rows; group size 3 on each.
AC-EX-02 [EX-01, A-362] Given Attended without check-out Then duration uses scheduled end, source "scheduled".
AC-EX-03 [EX-01, A-360] Given a Perth venue Then times carry +08:00.
AC-EX-04 [EX-01] Given a 94-day range Then error; 93 days runs.
AC-EX-05 [EX-02] Given an approved record with a 30-minute unpaid break and 2 travel segments Then unpaid break minutes 30; the travel file has 2 linked rows; no pay column.
AC-EX-06 [§2, GEN-08] Given a Coordinator When running any export Then "permission denied".
AC-EX-07 [§2, A-307] Given an admin exports EX-04 Then an export-run audit entry and per-client view-audit entries exist.
AC-EX-08 [EX-07] Given a soft-deleted client When exporting without "include deleted" Then excluded; with it included and flagged.
AC-EX-09 [EX-08] Given unchanged data When EX-01 runs twice Then identical files.
AC-EX-10 [BR-EX-1] Given the price changed after booking Then EX-01 shows the copied price.
AC-EX-11 [BR-EX-2] Given user B When downloading A's export Then "not found"; after 24 hours A also gets "not found".
AC-EX-12 [EX-06, A-307] Given a coordinator viewed X's care information yesterday When exporting the access log for yesterday Then the row is present.
AC-EX-13 [EX-01] Given client X Picked up on route R (42.0 km, 5 Picked up stops) and Attended Then transported Y, route ID R, route km 42.0, passenger count 5; client Y not transported Then N and empty route columns.
AC-EX-14 [EX-01, A-313] Given an Absent booking with category Client no-show Then absence category, short-notice Y and applied period 7 are exported.
AC-EX-15 [EX-02, A-365] Given 1 Approved and 1 Submitted record in range When exporting with the default filter Then only the Approved one; with status "All" both.
AC-EX-16 [EX-02] Given a record at a Brisbane venue Then venue state QLD and timezone Australia/Brisbane; payroll employee ID included.
AC-EX-17 [EX-03] Given U with a Verified NDIS check and a Revoked first aid When exporting credentials Then 2 rows with statuses Verified and Revoked and revoked reason.
AC-EX-18 [EX-05] Given an Administrator When running the incident register Then succeeds; narrative columns absent by default and present with "include narrative".
AC-EX-19 [EX-05] Given 2 restrictive practice uses recorded (1 unauthorised) Then the linked file has 2 rows with authorised Y/N.
AC-EX-20 [A-361] Given an Administrator whose role lacks Care information View All When running EX-04 Then "permission denied".
AC-EX-21 [EX-07] Given client X with 2 feedback entries (one progress note with 2 versions), 1 stop and a roster of 3 on X's session When exporting migration datasets for single client X Then feedback, progress-note versions, the stop and the related session rows are included.
AC-EX-23 [EX-07] Given a route R with vehicle V and 3 stops When exporting transport migration datasets Then the routes file has R with vehicle ID, status, km and odometer; the stops file has 3 rows with Order, status, Actual pick-up; the vehicles file has V with rego, seats, wheelchair spaces, expiries and Active.

AC-EX-24 [EX-07] Given staff users including one deactivated and one with a Local login When exporting staff users Then each row has ID, names, email, phone, DOB, Active, payroll employee ID, roles; no password or password-hash column exists.

AC-EX-25 [EX-07, A-335] Given client X shares session S and route R with client Y When exporting single client X Then no row or column contains Y's data, staff appear only by role (no names, emails, phones), and X's own bookings, stops, feedback and care data are present.

AC-EX-22 [§3, A-366] Given EX-01 run across outing-service and transport-service data Then one file is produced with the documented column order.

---

## 8. Assumptions
Root: A-37, A-301, A-302, A-304..A-307, A-313, A-317, A-336, A-357, A-360..A-366.

## 9. Open questions
Q119, Q140, Q141, Q142.
