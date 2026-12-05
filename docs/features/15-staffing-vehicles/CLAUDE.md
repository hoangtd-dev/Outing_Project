# 15 Staffing, Ratios, Vehicles & Work Records

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version (root R8). Owner of XF-11. Captures staff work data for SCHADS-based payroll; no pay calculation (A-357). |
| R1 | 2026-12-05 | Root R8.1 (review round 1): measurable driver-counting rule (A-317); ratio override by Coordinator or Administrator with reason and Admin notification (A-352 revised); state machines for roster entries and work records (incl. Submitted → Draft return); XF-02 effects on rosters, private vehicles and open work records (A-319); payroll employee ID (A-336); venue state/timezone in work records for export; unsubmitted work records warn at Complete (A-359). New ACs AC-SV-21..AC-SV-34. No disagreements. |
| R2 | 2026-12-05 | Root R8.2: children flag note references the under-18 client booking warning (A-368, owned by 08 T08-13). |

---

## 1. Purpose & Scope
**Purpose:** roster staff (support workers, team leaders, drivers) to sessions, enforce staff:client ratios, manage vehicles and route capacity, and capture staff work records (actual times, breaks, travel, kilometres) for export to payroll.

**In scope:** SV-01..SV-13. **Out of scope:** pay rates, award interpretation, minimum engagement/broken shift/overtime/allowance calculation, timesheet approval beyond SV-10, vehicle maintenance, telematics (A-357).

---

## 2. Actors & Permissions
| Resource / Feature / Action | Seed role | Scope |
|---|---|---|
| Session / Staffing / View | Admin, Coordinator, Case manager: All. Support worker, Driver: Own | – |
| Session / Staffing / Roster | Coordinator | All |
| Session / Sessions / Start with ratio override | Coordinator, Administrator (A-352); requires Session Start | All |
| Vehicle / Vehicles / Create, View, Edit, Deactivate, Delete | Admin: all. Coordinator: C V E X. Driver: View | – |
| Work / Work records / Record own | Support worker, Driver, Coordinator | Own |
| Work / Work records / View | Admin, Coordinator: All; others Own | – |
| Work / Work records / Edit, Approve, Return | Coordinator | All |

Work records and payroll IDs are not client-sensitive; they are staff personal data visible per the table.

---

## 3. Data fields
### 3.1 Session staffing (fields on the session, owned here)
| Field | Required | Type | Default | Validation |
|---|---|---|---|---|
| Group ratio | Required before Publish | "1:N", N integer 1..15 | Event default, else 1:4 (A-350) | – |
| Children/young people attending | Yes | Yes/No | No | Feeds WWCC (12 WS-04.1); booking a client under 18 while No warns (08 BK-01.5, A-368) |
| Required staff | Auto | Integer | – | A-350 |
| Counting staff | Auto | Integer | – | A-317, XF-08.2 |

### 3.2 Roster entry
| Field | Required | Type | Validation |
|---|---|---|---|
| Staff user | Yes | Reference | Active, not deleted, compliant for the role kind on the session date (XF-08); no overlap with other roster entries or routes driven (A-353) |
| Role on session | Yes | Support worker / Team leader / Driver | Compliance kind |
| Rostered start / end | Yes | Datetime (venue timezone) | end > start; may cross midnight |
| Counts toward ratio | Auto | Yes/No | A-317 |
| Status | Auto | Rostered / Started / Removed | §4 |

### 3.3 Vehicle
| Field | Required | Type/Length | Validation | Unique |
|---|---|---|---|---|
| Registration | Yes | Text ≤10, upper-cased, trimmed | – | Among non-deleted vehicles |
| State of registration | Yes | AU state/territory | – | – |
| Description | No | Text ≤100 | – | – |
| Ownership | Yes | Provider fleet / Staff private vehicle (owner staff user required) / Hired | – | – |
| Passenger seats (excl. driver) | Yes | Integer 1..60 | – | – |
| Wheelchair spaces | Yes | Integer 0..10 | – | – |
| Rego expiry | Yes | Date | – | – |
| Insurance expiry | Yes (A-354) | Date | – | – |
| Active | Yes | Yes/No | GEN-03 | – |

### 3.4 Route additions (09 §3.1)
Vehicle, Other staff travelling, Odometer start/end or Kilometres travelled (A-356).

### 3.5 Work record (per staff user per session or route)
| Field | Required | Validation |
|---|---|---|
| Context | Yes | Session (roster entry) or Route (driver) |
| Venue state and timezone | Auto | From the session venue (export) |
| Rostered start/end | Auto | From roster/route |
| Actual start / actual end | Required to Submit | Datetime in the venue timezone (A-306) with offset; end > start (compared as instants, DST-safe); not in future; may cross midnight (A-358) |
| Breaks | Repeatable: start/end, Paid/Unpaid | Within actual start/end; no overlap |
| Travel segments | Repeatable: from ≤100, to ≤100, start/end, km (decimal 1 place, 0..2000), vehicle type (Provider / Private), between-clients/locations flag | end > start |
| Private vehicle km | Derived | Sum of private segments + route km of private-vehicle routes |
| Sleepover | Fixed "Not applicable" in v1 (A-357) | – |
| Status | Draft / Submitted / Approved | §4 |
| Returned reason | On Return | Text ≤255 |
| Notes | No | Text ≤500 |

Staff user profile addition (stored with the staff user, A-336): **Payroll employee ID** (optional, ≤50, unique among non-deleted users), editable by Administrators, exported in EX-02.

---

## 4. Status lifecycle
### 4.1 Roster entry
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| (new) → Rostered | Roster | Coordinator | Session Draft/Published/In progress; compliant; no overlap | Required vs counting staff recalculated |
| Rostered → Started | Actual start recorded on the work record | Staff (own), Coordinator | Session In progress | – |
| Rostered → Removed | Remove | Coordinator | No actual start recorded | Recalculated; audit |
| Rostered (any) → flagged | Staff deactivated/deleted (XF-02.8) | System | – | Not counted; warning on the session |

Forbidden: Started → Removed; adding entries to Completed/Cancelled sessions; Removed → Rostered (add a new entry).

### 4.2 Work record
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| (new) → Draft | Created automatically at roster/route Start, or by the worker | System / worker | – | Prefilled (SV-09) |
| Draft → Submitted | Submit | Worker; Coordinator on behalf when the worker is inactive/deleted (A-319) | Actual start/end; private-vehicle routes need km | Audit |
| Submitted → Draft | Return | Coordinator | Reason | Worker notified in-app |
| Submitted → Approved | Approve | Coordinator ≠ worker | – | Audit |
| Approved → Submitted | Reopen for correction | Coordinator | Reason | Audit old → new on later edits |

Forbidden: Draft → Approved; worker edits while Submitted/Approved; approving own record; deleting Submitted/Approved records (a Draft can be deleted by its worker or a coordinator).

### 4.3 Vehicle
Active ↔ Inactive (Deactivate permission). Soft delete blocked while assigned to a route in Draft, Optimised or In progress (XF-03). Owner deactivated/deleted → private vehicle not selectable (XF-02.8).

---

## 5. Functional requirements
- **SV-01** Required staff = ceil(Confirmed Group-need clients / N) + 1 × 1:1 clients + 2 × 2:1 clients (A-350; needs from 13 CC-08).
- **SV-02** Roster per §3.2/§4.1. The roster gate (XF-08.1) is enforced here.
- **SV-03** `[XF-11.1]` Publish warning when counting staff < required staff computed at Max participants (all Group need).
- **SV-04** `[XF-11.2]` Ratio evaluation API for Start: counting staff = rostered entries not Removed, compliant on the session date, whose user is Active, **excluding a Driver entry whose user is driving an In progress route of this session at the moment of Start** (A-317). Start is blocked when counting < required; override per A-352 (07 EV-05.2). Counting = required is allowed.
- **SV-05** `[XF-11.3]` Ratio API for booking/promotion warnings (08 BK-01.5).
- **SV-06** Vehicles CRUD per §3.3; inactive, or rego/insurance expired on the session date → not selectable, route Start blocked (A-354).
- **SV-07** Route capacity rules per 09 TR-13 (A-355).
- **SV-08** Private-vehicle routes: driver must be the owner; transport-in-private-vehicle consent (13).
- **SV-09** Work records prefilled from roster (sessions) and route Start/Completed times and km (drivers).
- **SV-10** Coordinator returns, approves and corrects work records (§4.2).
- **SV-11** Travel between locations and between clients is recorded as separate segments so payroll can treat it as work time (A-357).
- **SV-12** Session and route screens list staff on duty (role, rostered times, counting flag, compliance indicator) with access to care summaries (13) and emergency contacts per permission.
- **SV-13** `[NEW: from A-359]` Work-record status API for 07 Complete warnings.

---

## 6. Business rules
- BR-SV-1 No pay, minimum engagement (2 hours), broken shift span (12 hours), overtime or allowance computation; data only (A-357, Q142).
- BR-SV-2 Times stored with the venue timezone offset (A-306).
- BR-SV-3 Non-compliant staff never count (XF-08.2).
- BR-SV-4 (XF-02.8) Deactivated/deleted staff: roster entries flagged and not counted; their open work records can be submitted by a coordinator; their private vehicles are not selectable.

---

## 7. Cross-feature impacts
Upstream: 03, 07, 08, 09, 12, 13. Downstream: 07 (Publish/Start/Complete via T07-17), 08 (warnings), 09 (vehicle, capacity, km), 16 (EX-02, EX-07).

---

## 8. Edge cases
1. A 1:1 client cancels → required staff decreases; roster unchanged.
2. Driver who is not driving at Start counts once.
3. Overnight work record → allowed.
4. Vehicle rego expires between assignment and session date → Start blocked.
5. Concurrent overlapping rosters → one succeeds.
6. Work record spanning the DST change → duration from instants.

---

## 9. Acceptance criteria
AC-SV-01 [SV-01] Given ratio 1:4, 9 Group and 1 1:1 Confirmed clients Then required = 3 + 1 = 4.
AC-SV-02 [SV-01, GEN-07] Given ratio 1:0 or 1:16 Then error; 1:1 and 1:15 save.
AC-SV-03 [SV-02, XF-08] Given staff without verified NDIS Worker Screening Check When rostered Then blocked.
AC-SV-04 [SV-02, A-353] Given staff rostered 09:00–15:00 on A When rostered 14:00–17:00 on B the same day Then blocked "overlapping roster".
AC-SV-05 [SV-03] Given Max 12, ratio 1:4, 2 rostered When Publish Then warning "3 required at full capacity, 2 rostered"; Publish succeeds.
AC-SV-06 [SV-04] Given 8 Confirmed Group clients, ratio 1:4, 1 compliant rostered When the ratio API is called Then required 2, counting 1, result "unmet".
AC-SV-07 [SV-04, XF-08.2] Given 2 rostered, one with first aid expired on the session date Then counting 1.
AC-SV-08 [SV-05] Given 4 Confirmed, 1:4, 1 rostered When booking a 5th Then the API returns "would exceed"; the booking is saved by 08 with a warning.
AC-SV-09 [SV-06, A-354] Given a vehicle whose insurance expires before the session date When assigned to a route Then blocked.
AC-SV-10 [SV-06, GEN-03] Given an inactive vehicle Then not selectable.
AC-SV-11 [§3.3] Given rego "abc 123 " Then stored "ABC 123"; a second vehicle "ABC 123" rejected.
AC-SV-12 [SV-07] Given 7 seats, 1 wheelchair space, 7 seated and 2 wheelchair stops When Optimise Then blocked naming wheelchair capacity.
AC-SV-13 [SV-07] Given capacity exceeded When adding a stop Then warning; added.
AC-SV-14 [SV-08] Given a private vehicle of U When V is driver Then blocked.
AC-SV-15 [SV-09, SV-11] Given a completed route When the driver opens the work record Then actual start/end from the route and a travel segment with route km.
AC-SV-16 [§3.5] Given break 12:00–12:30 outside actual 13:00–17:00 Then error; overlapping breaks rejected.
AC-SV-17 [SV-10] Given a Submitted record When the worker approves own record Then blocked; coordinator approves; later correction records old → new.
AC-SV-18 [§3.5, A-358] Given actual 18:00 10/03 to 01:00 11/03 Then saved.
AC-SV-19 [Edge 5] Given concurrent overlapping rosters Then exactly one succeeds.
AC-SV-20 [§2, GEN-08] Given a driver When opening another staff member's work record Then "not found".
AC-SV-21 [SV-04, A-317] Given ratio 1:4, 8 Group clients, 1 support worker and 1 driver rostered, the driver's route In progress at Start Then counting 1, unmet; with the route Completed before Start Then counting 2, met.
AC-SV-22 [SV-04] Given required 2 and counting 2 Then met (equal allowed).
AC-SV-23 [§4.1] Given a roster entry with actual start recorded When the coordinator removes it Then blocked; without actual start removed.
AC-SV-24 [§4.3, XF-03] Given a vehicle on an Optimised route When deleting Then blocked naming the route; with only Completed routes deleted.
AC-SV-25 [§3.3] Given rego of 11 characters Then error; 10 saves. Seats 0 or 61 error, 1 and 60 save. Wheelchair spaces 11 error, 0 and 10 save.
AC-SV-26 [§3.5] Given a travel segment of 2000.1 km Then error; 2000 saves.
AC-SV-27 [§3.5, Edge 6] Given a Sydney venue and actual 01:00–04:00 on the first Sunday of October Then duration 2 hours (DST), stored with offsets +10:00 and +11:00.
AC-SV-28 [§4.2] Given a Submitted record When the coordinator returns it without reason Then error; with reason Then Draft and the worker can edit.
AC-SV-29 [§4.2, BR-SV-4] Given the worker is deactivated with a Draft record When the coordinator submits on behalf Then Submitted with audit naming the coordinator.
AC-SV-30 [SV-12] Given session X with 3 rostered staff When a coordinator opens staffing Then each shows role, rostered times, counting flag and compliance indicator.
AC-SV-31 [§2, GEN-06] Given a deleted vehicle or a non-existent roster entry When accessed directly Then "not found".
AC-SV-32 [A-336] Given payroll employee ID "E100" on U When saving "E100" on V Then rejected; 51 characters rejected.
AC-SV-33 [SV-13, A-359] Given two rostered staff, one Draft and one Submitted record When the API is called Then it names the Draft one.
AC-SV-34 [BR-SV-4, XF-02.8] Given a rostered staff member is deactivated Then the entry is flagged, not counted, and the session shows a warning.

---

## 10. Assumptions
Root: A-306, A-317, A-319, A-336, A-350, A-352..A-359, A-332, A-351.

## 11. Open questions
Q130, Q131, Q132, Q133, Q142.
