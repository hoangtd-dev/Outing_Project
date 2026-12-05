# 09 Transport & Routes

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-03 | First version. Sources: original spec §9 (TR-01..TR-06), root R3 (XF-01.2, XF-02.4, XF-04, XF-05.2, D-3, A-02, A-11, A-16, A-25, A-29..A-31, A-45), files 07 and 08 R0. Proposed A-110..A-119, Q50..Q52. |
| R1 | 2026-12-03 | Review round 1 vs root R4: TR-10 (proposed XF-07 route handling); Optimise while Published or In progress; Picked up/Skipped stops never removed (TR-02.2); Date change clears Departure time; routes end at the venue (A-171); client address change (A-172); Map link sensitive (A-119); Driver View Own; fallback Start from Draft (A-114); more ACs. No disagreements. |
| R2 | 2026-12-03 | Review round 2: TR-11 only A-172; TR-12 venue address change (XF-05.3, A-151); AC-TR-44 rewritten. |
| R2.1 | 2026-12-03 | Review round 2 (correct copy): invariants BR-10/A-178; A-179; TR-02.2 cancel only; Start time change (A-98); TR-08.1 Draft sessions; TR-09.1 warning; TR-04 map rule for drivers; A-155 referenced. No disagreements. |
| R3 (final) | 2026-12-03 | APPROVED round 3 with 4 final recommendations. |
| R-final | 2026-12-03 | Synced with root R5 (XF-07.4, XF-05.5, A-98). |
| R4 | 2026-12-05 | Root R8 addendum (driver credentials, vehicle, consents, care summary, incidents). |
| R5 | 2026-12-05 | Root R8.1: **whole file translated to English**, addendum merged. Driver rule A-110 amended: the driver must be compliant for kind Driver on the session date (XF-08); organisation timezone (A-36) replaced by the venue timezone (A-306). New TR-13 (vehicle and capacity), TR-14 (consent checks at add stop, Optimise, Start route and vehicle change; transport consent enforcement setting A-316, default warn; third-party sharing consent A-318), TR-15 (driver compliance), TR-16 (care summary, incident entry, km for work records). A-155 references replaced by A-307. New ACs AC-TR-60..AC-TR-72. No disagreements. |
| R6 | 2026-12-05 | Root R8.2: TR-16 split into TR-16.1 (care summary, T13-5) and TR-16.2 (incident entry, T14-1); TR-14.3 states that the excluded stop is fixed at its manual index and later estimates are computed skipping its legs (A-318); AC-TR-66 updated. |

---

## 1. Purpose & Scope
**Purpose:** plan transporting clients to a session: route (driver, vehicle, departure, stop order, destination = venue), optimise the order, the driver runs the route and records pick-up/skip, and kilometres are captured for staff work records.

**In scope**
- Route and stop CRUD (TR-01), stops only from Confirmed bookings (TR-02).
- Optimise (TR-03), map view (TR-04), Start route, Pick-up (TR-05), Skip (D-3), route completion (TR-06).
- Cascades: XF-01.2, XF-02.4, XF-04.2, XF-05.2, XF-05.3, XF-05.5, XF-07.4, client address change (A-172).
- R8: vehicle assignment and capacity (TR-13, owner of rules: 15), consent checks (TR-14, XF-09), driver compliance (TR-15, XF-08), care summary and incident entry (TR-16).

**Out of scope**
- Drop-off routes (A-31, Q27); route status Cancelled (A-02, Q11); Picked up → Attended (A-11, Q26).
- Real-time tracking, turn-by-turn navigation; client/family notifications (Q8).
- Choice of routing/geocoding provider (technical design); data residency of that provider (Q104).
- Search/filter (Q30).

---

## 2. Actors & Permissions
| Resource / Feature / Action | Seed role | Scope |
|---|---|---|
| Route / Routes & stops / View | Coordinator: All. Admin: All. Driver: Own | Own = routes the user drives (A-25, Q15) |
| Route / Routes & stops / Create, Edit, Delete | Coordinator | All |
| Route / Routes & stops / Optimise | Coordinator | All |
| Route / Routes & stops / Start | Coordinator: All. Driver: Own | A-25 |
| Route / Routes & stops / Pick-up, Skip stop | Driver: Own. Coordinator: All (A-115) | A-25 |
| Session / Sessions / View (Own) | Driver | Sessions with a route the driver drives (07) |
| Incident / Incidents / Create | Driver, Coordinator (14) | – |

**Sensitive fields (NF-02, CL-03, CL-04):**
- Stop Location (lat/long), pick-up address, **Map link**, and the **map with stop pins** are sensitive (A-119, Q33): only with `Client / Sensitive data / View` (Coordinator All, Driver Own per A-66). Others see client name, Order, status, Estimated pick-up as a list.
- A driver running a route opens the client's phone and emergency contact from a stop in **1 action** (CL-03.2) and the care summary (13 CC-06) with `Client / Care information / View` (Own).
- A-66: driver sensitive access only while the route is Draft/Optimised/In progress. On a Completed route, or a route of a Completed session, the driver sees only name, Order, status, Actual pick-up.
- Stop note not sensitive (A-119). Views of sensitive data and care summaries are audited (A-307).
- GEN-06/A-41: another driver's route → "not found"; A-52 for actions.

---

## 3. Data fields

### 3.1 Route
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Session | Yes | Reference | – | Draft/Published, not deleted at creation (A-110). Not changeable | – | No |
| Driver | Yes | Staff user | – | Active, not deleted (XF-02.2) **and compliant for kind Driver on the session date** (XF-08, A-110 amended, A-321). Warning if the user lacks Route View/Pick-up | – | No |
| Vehicle | Required before Optimise and Start (A-354) | Reference | – | Active; rego and insurance valid on the session date (A-354); private vehicle only when the driver is its owner (15 SV-08) | – | No |
| Other staff travelling | No | Integer 0..59 | 0 | Reduces seated capacity (A-355) | – | No |
| Status | Auto | Draft / Optimised / In progress / Completed | Draft | Only via §4 | – | No |
| Departure address | Required to Optimise (A-112) | GEN-09, A-152 | – | A-39 | – | No |
| Departure time | Required to Optimise | Datetime | – | Date = session date in the venue timezone (A-306); cleared on session Date change (A-170); warning if after session Start time (A-174) | – | No |
| Destination | Auto | = session venue (A-171) | – | Not editable | – | No |
| Total distance | Auto on Optimise | km, 2 decimals (A-112), to the venue | – | – | – | No |
| Estimated duration | Auto on Optimise | minutes, integer | – | – | – | No |
| Map link | No | URL ≤2048 (A-119) | – | Valid URL | – | **Yes** |
| Odometer start / end, or Kilometres travelled | No; required for private vehicles to Complete the driver's work record (15) | Integer km / decimal 1 place 0..2000 (A-356) | – | end ≥ start | – | No |
| Actual start / Completed at | Auto | Datetime | – | On Start / on completion (A-117) | – | No |
| Audit (GEN-01) | Auto | – | – | – | – | No |

### 3.2 Stop
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Route | Yes | Reference | – | – | – | No |
| Client | Yes | Reference | – | Confirmed booking on the route's session (TR-02); inactive clients allowed (A-65); transport consent per TR-14 | 1 stop per client across **all non-deleted routes of the session** (A-31) | Name: no |
| Location (lat/long) | Required to be included in Optimise (A-30) | lat -90..90, long -180..180, ≤6 decimals (A-119) | Geocoded from the client address only with current information-sharing consent (A-318) | Manual entry allowed (A-30); not editable while In progress/Completed (A-173) | – | **Yes** |
| Order | Auto / manual while Draft | Integer 1..n | End | Contiguous 1..n (A-113) | Unique in route | No |
| Estimated pick-up | Auto on Optimise | Datetime | – | Empty when Started from Draft (A-114) or for stops excluded from optimisation (A-318) | – | No |
| Actual pick-up | Auto on Pick-up | Datetime | Action time | TR-05.1 | – | No |
| Status | Auto | Pending / Picked up / Skipped (D-3, A-29) | Pending | §4.2 | – | No |
| Note | Required when Skipped (A-29) | Text ≤255 | – | GEN-07 | – | No |
| Consent warning | Auto | Text | – | Set when transport consent is not current and the setting is warn (A-316) | – | No |
| Audit (GEN-01) | Auto | – | – | – | – | No |

---

## 4. Status lifecycle

### 4.1 Route
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| (new) → Draft | Create | Coordinator | Session Draft/Published (A-110); driver Active and compliant (XF-08) | – |
| Draft → Optimised; Optimised → Optimised | Optimise (TR-03) | Coordinator | ≥1 stop; vehicle set and valid; capacity met (A-355); Departure address/time (A-112); session Published or In progress; consents re-checked (TR-14); every stop included in optimisation has a Location | Order, distance, duration, Estimated pick-up computed |
| Optimised → Draft | Add/remove/reorder stop, change Location or Departure (A-113, BR-02); cancel booking with stop (XF-04.2); session date/venue change (XF-05.2); Start time change (XF-05.5, A-98); venue address change (XF-05.3, A-151); venue timezone change (05 VN-05); client address change (A-172); vehicle change; consent withdrawn (XF-09.1) | Coordinator / system | – | Distance, duration, Estimated pick-up cleared (A-113) |
| Draft → In progress | Start (fallback, A-114) | Driver (Own), Coordinator | As Start from Optimised | Actual start; manual Order, no estimates |
| Optimised → In progress | Start | Driver (Own), Coordinator | Session Published or In progress; today = session date in the venue timezone (A-111, A-306); driver Active, not deleted (XF-02.4) and compliant (XF-08.2); vehicle valid and capacity met (A-354, A-355); consents re-checked (TR-14); ≥1 stop; driver has no other In progress route (A-176) | Actual start |
| In progress → Completed | Automatic when the last stop becomes Picked up/Skipped (TR-06) | System | All stops Picked up or Skipped | Completed at (A-117); driver loses sensitive access (A-66); km prompt for the driver's work record (15) |
| Draft/Optimised → (soft deleted) | Delete (A-118); session cancel (XF-01.2); session Completed (XF-07.4) | Coordinator / system | – | Audit reason |

**Forbidden:** In progress → Draft/Optimised; Completed → anything; delete In progress/Completed (A-118); Start with an inactive/deleted/non-compliant driver, invalid vehicle, unmet capacity, session Draft/Completed/Cancelled, another day than the session date (incl. overdue), 0 stops, or another In progress route of the same driver.

### 4.2 Stop
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| (new) → Pending | Add stop | Coordinator | Route Draft/Optimised (session Published or In progress); TR-02; A-31; transport consent per TR-14 | Optimised route → Draft; capacity warning (A-355) |
| Pending → Picked up | Pick-up (TR-05) | Driver (Own), Coordinator | Route In progress; confirmation (A-116) | Actual pick-up; booking unchanged (A-11) |
| Pending → Skipped | Skip (D-3) | Driver (Own), Coordinator | Route In progress; Note; confirmation | – |
| Pending → (removed) | Remove stop | Coordinator / system (XF-04.2, XF-09.1) | Route Draft/Optimised | Order compacted; Optimised → Draft |

**Forbidden:** Picked up/Skipped → anything (A-116, Q50); removing Picked up/Skipped stops (A-175); add/remove/reorder/Location edits while In progress/Completed (A-115, A-173).

---

## 5. Functional requirements
- **TR-01** Coordinators create/view/list/edit/delete routes and stops. Routes listed by session, stops by route (A-42), paginated/sortable.
  - **TR-01.1** `[NEW: from A-31]` Several routes per session; each client at most one stop across the session's non-deleted routes.
  - **TR-01.2** `[NEW: from A-113]` Draft/Optimised: Driver, Vehicle, Other staff travelling, Departure, Map link and stops editable. In progress: Map link and odometer/km only; Driver and Vehicle **not** changeable (A-115). Completed: odometer/km only (for work records), nothing else.
  - **TR-01.3** `[NEW: from A-118]` Delete only Draft/Optimised.
  - **TR-01.4** `[NEW: from XF-02.4, XF-08]` Driver change allowed while Draft/Optimised; only Active, non-deleted, compliant users. No route reset. Warning if the user lacks Route View/Pick-up.
  - **TR-01.5** `[NEW: from A-176]` A driver may have several routes but at most one In progress at a time.
- **TR-02** Only clients with a **Confirmed** booking on the route's session can be stops; the picker shows only those without a stop on another route of the session. Inactive clients allowed (A-65).
  - **TR-02.1** Attended/Absent changes after Start do not affect stops.
  - **TR-02.2** `[NEW: from XF-04.2, A-16, A-175]` Cancel only (deleting a booking with a stop is blocked, A-15). On cancel: Pending stop on Draft/Optimised → removed, Order compacted, Optimised → Draft; Pending or Picked up stop on In progress → cancel blocked; Skipped stop or any stop on a Completed route → cancel allowed, stop kept.
- **TR-03** Optimise reorders stops and computes distance, duration and Estimated pick-up per stop (to the venue, A-171); route → Optimised. Overrides manual order.
  - **TR-03.1** `[NEW: from A-30, A-112]` Blocked when an included stop lacks a Location (message names the client) or Departure address/time is missing.
  - **TR-03.2** `[NEW: from A-112]` Routing failure: route keeps its previous state, error, retry allowed; no partial results.
  - **TR-03.3** `[NEW: from A-30, A-318]` On adding a stop the Location defaults from geocoding the client address **only when** the client's "Share information with third parties" consent is current on the session date; otherwise (or without address, or on geocode failure) the Location is empty and entered manually.
- **TR-04** Drivers see their route: stops in Order, Estimated pick-up, stop status. Map/pins only with Sensitive View (A-119); for drivers hidden once the route or session is Completed (A-66). Drivers see Own routes only (A-25).
  - **TR-04.1** `[NEW: from CL-03.2]` From a stop the driver opens phone and emergency contact in 1 action.
- **TR-05** Pick-up: stop → Picked up with Actual pick-up, after confirmation (A-116).
  - **TR-05.1** Actual pick-up = action time, not editable in v1 (Q52).
  - **TR-05.2** Pick-up does not check in (A-11, Q26).
- **TR-06** Route Completed automatically when all stops are Picked up or Skipped.
  - **TR-06.1** `[NEW: from D-3, A-29]` Skip: stop → Skipped with a mandatory Note ≤255 and confirmation. A mistaken skip of the last stop completes the route; no undo (Q50).
- **TR-07** `[NEW: from XF-01.2, A-02]` Session Cancelled: Draft/Optimised routes soft deleted ("Session cancelled"); Completed kept; cancel blocked with an In progress route (07 EV-06.1).
- **TR-08** `[NEW: from XF-05.2]` Date/venue change of a Published session: Optimised → Draft; blocked with an In progress route (07).
  - **TR-08.1** `[NEW: from A-170]` Date change (Draft or Published): Departure time of Draft/Optimised routes cleared.
  - **TR-08.2** `[NEW: from A-171]` Venue change: Destination follows the new venue.
  - **TR-08.3** `[NEW: from XF-05.5, A-98]` Start time change: Optimised → Draft; blocked with an In progress route.
- **TR-09** `[NEW: from A-111, A-306]` Start route only when today = session date in the venue timezone, session Published or In progress. Overdue sessions cannot Start routes.
  - **TR-09.1** `[NEW: from A-114]` Start from Draft warns "route not optimised; order may be insertion order; no estimated pick-up times"; requires confirmation.
- **TR-10** `[NEW: from A-177, XF-07.4]` Session Complete blocked with an In progress route; Draft/Optimised routes soft deleted ("Session completed"); an In progress route past midnight (venue timezone) can still Pick-up/Skip.
- **TR-11** `[NEW: from A-172]` Client address change: Pending stops on Draft/Optimised routes are re-geocoded (subject to A-318; else Location cleared); Optimised → Draft. In progress/Completed unchanged.
- **TR-12** `[NEW: from XF-05.3, A-151]` Venue address change (edit or sync): for sessions not Completed/Cancelled, Optimised → Draft; Draft stays; In progress **not blocked, warning only**, continues with old results; Completed unchanged. Destination shows the new address.
- **TR-13** `[NEW: from 15 SV-06..SV-08, A-354, A-355, A-356]` Vehicle and capacity:
  - Vehicle must be Active with rego and insurance valid on the session date to be selected, and is re-checked at Optimise and Start.
  - Capacity: stops of clients not travelling seated in a wheelchair ≤ passenger seats − Other staff travelling; stops of clients travelling seated in a wheelchair (13) ≤ wheelchair spaces. Adding a stop over capacity warns; Optimise and Start are blocked.
  - Changing the vehicle of an Optimised route returns it to Draft and re-checks consents (TR-14).
  - Private-vehicle routes: driver must be the owner; odometer/km recorded on the route for the driver's work record (15) and exports (16).
- **TR-14** `[NEW: from XF-09.1, XF-09.2, A-316, A-318]` Consent checks:
  - **TR-14.1** Transport consent ("Transport by provider vehicle", or "Transport in staff private vehicle" for private-vehicle routes) is checked for the session date at: add stop, Optimise, Start route and vehicle change. Organisation setting **Transport consent enforcement** = Block or Warn (default **Warn** until consents are migrated, A-316, Q118). Block: adding is refused and Optimise/Start are blocked naming the clients. Warn: the action proceeds, the stop shows a consent warning, and Optimise/Start show a confirmation listing the clients.
  - **TR-14.2** Transport consent withdrawn/refused (13): Pending stops on Draft/Optimised routes are removed (Optimised → Draft) when the setting is Block; with Warn the stop stays with a warning. In progress routes: warning only.
  - **TR-14.3** Information-sharing consent not current (A-318): neither the client's address nor the stop's coordinates are sent to the external geocoding/routing service. Optimise then treats the stop as **excluded**: an excluded stop stays fixed at its manual Order index; the included stops are optimised into the remaining indexes around it; the excluded stop gets no Estimated pick-up; Estimated pick-ups of later stops, Total distance and Estimated duration are computed as if the excluded stop's legs did not exist (previous included stop → next included stop, no dwell time for the excluded stop); the route is flagged "partial (N stops excluded)". If all stops are excluded, Optimise is blocked.
- **TR-15** `[NEW: from XF-08]` Driver compliance (12): assignment and Start blocked when the driver is not compliant on the session date; warning on the route when a future credential expiry makes the driver non-compliant (12 WS-06).
- **TR-16** `[NEW: from 13 CC-06, 14 IN-01]` Entry points from routes and stops:
  - **TR-16.1** Users with Care information View in scope open the client's care summary from a stop (view-audited) (owner task T13-5).
  - **TR-16.2** Any user with Incident Create opens a new incident pre-filled with session, route and client (owner task T14-1).

---

## 6. Business rules
- **BR-01** (XF-02.4) Inactive/deleted driver on a Draft/Optimised route: "driver inactive" flag, Start blocked until changed. In progress route with a deactivated driver: the coordinator continues Pick-up/Skip (A-115).
- **BR-02** (A-113) Every change affecting order/times returns an Optimised route to Draft (full list §4.1).
- **BR-03** (A-114) 0-stop routes cannot be optimised or Started.
- **BR-04** (A-31) Several routes per session; one stop per client per session.
- **BR-05** (A-11) Picked up and check-in are independent.
- **BR-06** (A-45) Sessions with non-deleted routes cannot be deleted.
- **BR-07** Client deactivated after becoming a stop: stop kept; inactive clients can be added (A-65); clients cannot be deleted with active bookings (A-154).
- **BR-08** Concurrent operations on the same stop: only the first succeeds.
- **BR-09** Audit every Optimise/Start/Pick-up/Skip/Complete/Delete and consent override confirmation (GEN-01).
- **BR-10** (A-178) Start concurrent with session cancel, date/venue change or booking cancel: equivalent to sequential; never an In progress route on a Cancelled/other-day session; never a Pending stop of a Cancelled booking.
- **BR-11** (A-174) Departure or Estimated pick-up after the session Start time: warning only.

---

## 7. Cross-feature impacts
**Upstream:** 07 (status, date, venue, timezone, cascades), 08 (Confirmed bookings, XF-04.2), 03 (driver users, XF-02), 05 (venue address and timezone), 04 (client address, A-172), 12 (compliance, XF-08), 13 (consents, wheelchair travel, care summary), 15 (vehicles, capacity rules, driver counting A-317), 14 (incident entry).
**Downstream:** 07 (route checks on cancel/edit/complete/delete), 08 (BR-09), 04 (address change cascade), 15 (route times and km feed driver work records), 16 (route ID, km, passenger counts in EX-01/EX-02, routes/stops in EX-07).

---

## 8. Edge cases & error conditions
1. Adding a client with a Wait-listed/Cancelled booking → blocked (TR-02).
2. Client already a stop on another route of the session → blocked, naming the route.
3. Two coordinators add the same client to two routes concurrently → 1 succeeds.
4. Booking promoted after Optimise → appears in the picker only.
5. Routing failure → previous state kept; on the session day the coordinator can Start from Draft (A-114).
6. Driver deactivated after Optimise → Start blocked.
7. Deleted driver → stored name shown; Start blocked.
8. Start on another day, incl. overdue → blocked (A-111).
9. Session cancelled with a Completed route → route kept.
10. Skip without note or with 256 characters → error.
11. Another driver's route → "not found".
12. Location out of range or 7 decimals → error.
13. Mistaken Skip of the last stop → route Completed, no undo (Q50).
14. Client deleted after the booking was Cancelled → stored name only (A-179).
15. Driver already has an In progress route → second Start blocked.
16. Driver's licence expires the day before the session → Start blocked (TR-15).
17. All stops lack information-sharing consent → Optimise blocked; Start from Draft with manual order allowed.

---

## 9. Acceptance criteria
AC-TR-01 [TR-01] Given a coordinator and a Published session When creating a route with an Active compliant driver Then Draft with audit.

AC-TR-02 [TR-01, XF-02.2, GEN-03] Given an inactive or deleted user When choosing a driver Then not listed; direct request blocked.

AC-TR-03 [TR-01, A-110] Given session In progress, Completed or Cancelled When creating a route Then blocked.

AC-TR-04 [TR-02] Given client A Confirmed and B Wait-listed When adding stops Then A allowed; B blocked.

AC-TR-05 [TR-01.1, A-31] Given A is a stop on route 1 When adding A to route 2 of the same session Then blocked, naming route 1.

AC-TR-06 [TR-01.1, concurrency] Given A not yet a stop When two coordinators add A to routes 1 and 2 concurrently Then only 1 succeeds.

AC-TR-07 [TR-03, A-171] Given a Draft route with 3 stops with Locations, consents current, vehicle valid, Departure set When Optimise Then Optimised with distance and duration to the venue, Estimated pick-up per stop, Order 1..3.

AC-TR-08 [TR-03.1, A-30] Given a stop without Location When Optimise Then blocked naming the client; after manual entry Optimise succeeds.

AC-TR-09 [TR-03.2] Given the routing service does not respond When optimising a Draft route Then still Draft, error, no distance/duration.

AC-TR-10 [BR-02, A-113] Given an Optimised route When adding, removing, reordering stops, changing Location or Departure time Then Draft with results cleared.

AC-TR-11 [TR-09, A-111] Given an Optimised route, session Published today, driver Active and compliant, vehicle valid When the driver Starts Then In progress with Actual start.

AC-TR-12 [A-114] Given a Draft route with manual Order B, A on the session day When the coordinator Starts Then warning (TR-09.1); after confirmation In progress in Order B, A without estimates; cancelling keeps Draft.

AC-TR-13 [TR-09, A-111] Given the session is tomorrow When Start Then blocked.

AC-TR-14 [BR-01, XF-02.4] Given an Optimised route whose driver was deactivated When Start Then blocked; after changing to an Active compliant driver Start succeeds.

AC-TR-15 [TR-05, A-11, A-116] Given In progress, Pending stop When the driver picks up and confirms Then Picked up with action time; booking stays Confirmed. Cancelling the confirmation keeps Pending.

AC-TR-16 [TR-06.1, A-29] Given a Pending stop on an In progress route When skipping without note Then error; 255 characters → Skipped; 256 error.

AC-TR-17 [TR-06, D-3] Given 3 stops: 2 Picked up, 1 Pending When skipping the last Then route Completed with Completed at.

AC-TR-18 [A-116] Given a Picked up stop When changing to Pending or Skipped Then blocked.

AC-TR-19 [A-115, A-173] Given In progress When adding/removing/reordering stops, editing Location, changing driver or vehicle Then blocked.

AC-TR-20 [TR-07, XF-01.2] Given Draft, Optimised and Completed routes When the session is cancelled Then Draft/Optimised soft deleted ("Session cancelled"), Completed kept.

AC-TR-21 [TR-02.2, XF-04.2] Given A's booking is a Pending stop on an Optimised route When A's booking is cancelled Then stop removed, Order compacted, route Draft.

AC-TR-22 [TR-08, TR-08.1, A-170] Given an Optimised route with Departure time When the session Date changes Then Draft, Departure time cleared; Optimise blocked until a new Departure time.

AC-TR-23 [TR-01.3, A-118] Given In progress or Completed When deleting Then blocked; a Draft route is soft deleted and returns "not found".

AC-TR-24 [TR-04, A-25, A-41] Given driver X When opening driver Y's route Then "not found"; own route shows stops in Order on the map.

AC-TR-25 [A-52] Given driver X on own route When adding a stop or optimising Then "permission denied".

AC-TR-26 [NF-02, A-119] Given Route View without Sensitive View When viewing Then name, Order, status; no Location, address, Map link, map or pins.

AC-TR-27 [BR-08] Given a Pending stop When the driver picks up and the coordinator skips concurrently Then only 1 succeeds.

AC-TR-28 [GEN-07, A-119] Given manual Location lat 91, long -181 or 7 decimals Then error; 6 decimals saves.

AC-TR-29 [TR-09, A-111] Given an Optimised route, session Published dated yesterday When Start Then blocked.

AC-TR-30 [TR-09, A-306] Given a venue in Australia/Perth, session on day D When Start at 00:30 on D Perth time Then succeeds; at 23:30 on D-1 Perth time blocked.

AC-TR-31 [TR-10, XF-07.4] Given an In progress route When completing the session Then blocked naming the route; after the route completes the session can Complete.

AC-TR-32 [TR-10, XF-07.4] Given Draft, Optimised and Completed routes, none In progress When the session Completes Then Draft/Optimised soft deleted ("Session completed"), Completed kept.

AC-TR-33 [TR-10, A-177] Given an In progress route started on day D When the driver picks up at 00:10 on D+1 (venue timezone) Then succeeds.

AC-TR-34 [TR-03, A-112] Given session In progress and an Optimised route When a stop is added (route Draft) and Optimise runs again Then Optimised.

AC-TR-35 [TR-02.2, A-175] Given stop A Skipped on an In progress route When A's booking is cancelled Then succeeds; stop stays Skipped.

AC-TR-36 [TR-02.2, A-175] Given a Completed route with stop A Picked up When A's booking is cancelled Then succeeds; stop and route unchanged.

AC-TR-37 [TR-02.2] Given stop A Pending or Picked up on an In progress route When A's booking is cancelled Then blocked naming the route.

AC-TR-38 [TR-04.1, CL-03.2] Given driver X's route In progress When opening client A's stop Then phone and emergency contact in 1 action.

AC-TR-39 [CL-03.2, NF-02] Given Route View without Sensitive View When opening a stop Then no phone or emergency contact.

AC-TR-40 [A-66] Given driver X's route (or session) Completed When X views it Then name, Order, status, Actual pick-up only.

AC-TR-41 [TR-02, A-65] Given inactive client A with a Confirmed booking When adding A as a stop Then succeeds.

AC-TR-42 [TR-11, A-172] Given A is a Pending stop on an Optimised route, information-sharing consent current When A's address changes Then Location re-geocoded, route Draft; on an In progress route the stop is unchanged.

AC-TR-43 [TR-08.2, A-171] Given an Optimised route When the venue of the Published session changes Then Draft, Destination = new venue.

AC-TR-44 [BR-10] Given an Optimised route, session Published today When Start runs concurrently with session cancel (or Date change, or a cancel of a booking with a stop) Then the result equals some sequential order; never an In progress route on a Cancelled/other-day session; never a Pending stop of a Cancelled booking.

AC-TR-45 [A-119] Given a Draft route When Map link 2048 characters Then saved; 2049 error.

AC-TR-46 [A-112] Given session day D When Departure time on D+1 or D-1 Then error.

AC-TR-47 [TR-03.3, A-30, A-318] Given A with an address and current information-sharing consent, B without address When adding both Then A geocoded; B empty. Geocode failure for A → empty, manual entry allowed.

AC-TR-48 [TR-01.2] Given In progress When editing Map link Then saved; Departure time blocked.

AC-TR-49 [TR-02.1] Given stop A Picked up on an In progress route When A is checked in or marked Absent Then stop unchanged.

AC-TR-50 [BR-01, A-115] Given In progress, driver deactivated When the coordinator picks up a Pending stop Then succeeds.

AC-TR-51 [BR-03] Given an Optimised route with 1 stop When removing it Then Draft with 0 stops; Optimise and Start blocked.

AC-TR-52 [A-110] Given a Draft session When creating a route Then succeeds; the stop picker is empty.

AC-TR-53 [TR-01.5, A-176] Given driver X with route 1 In progress When starting route 2 of X Then blocked.

AC-TR-54 [BR-11, A-174] Given session Start 09:00 When Departure 09:30 Then saved with warning.

AC-TR-55 [TR-12, XF-05.3, A-151] Given a Published session at venue V with an Optimised route When V's address changes Then Draft, results cleared; Completed/Cancelled sessions unaffected.

AC-TR-56 [TR-12, A-151] Given an In progress session at V with an In progress route When V's address changes Then not blocked; route stays In progress with a warning; Pick-up/Skip continue.

AC-TR-57 [TR-08.3, A-98] Given sessions with an Optimised route and with an In progress route When Start time changes Then the Optimised route → Draft; the change on the session with the In progress route is blocked.

AC-TR-58 [TR-08.1, A-170] Given a Draft session with a Draft route Departure on D When the Date changes to D+1 Then Departure time cleared.

AC-TR-59 [TR-04, A-66, A-119] Given a Completed route When a coordinator (Sensitive View All) views it Then map, pins and Map link visible; the route's driver sees the list only.

AC-TR-60 [TR-15, XF-08] Given a user whose Driver licence expires before the session date When assigned as driver Then blocked naming the credential.

AC-TR-61 [TR-14.1, A-316] Given enforcement Block and a client without current transport consent When adding the stop Then refused; with enforcement Warn Then added with a consent warning.

AC-TR-62 [TR-13, A-355] Given a vehicle with 7 seats and 1 wheelchair space and 2 wheelchair-seated stops When Optimise or Start Then blocked naming wheelchair capacity; adding the second wheelchair stop only warned.

AC-TR-63 [TR-13, A-354] Given a vehicle whose insurance expires before the session date When selecting it Then not selectable; a vehicle that expires after selection blocks Start.

AC-TR-64 [TR-13] Given an Optimised route When the vehicle changes Then Draft and consents re-checked.

AC-TR-65 [TR-14.1] Given enforcement Warn and a stop whose transport consent expired after it was added When Start Then a confirmation lists the client; after confirmation In progress and the confirmation is audited.

AC-TR-66 [TR-14.3, A-318] Given 3 stops where B (Order 2) lacks current information-sharing consent but has a manual Location When Optimise Then B stays at Order 2, A and C are optimised into positions 1 and 3, B has no Estimated pick-up, C's Estimated pick-up and the totals are computed on the leg A → C (skipping B), the route is flagged "partial (1 stop excluded)", and the routing request contains neither B's address nor coordinates.

AC-TR-67 [TR-14.3] Given all stops lack information-sharing consent When Optimise Then blocked; Start from Draft remains possible.

AC-TR-68 [TR-14.2] Given enforcement Block and a Pending stop on an Optimised route When transport consent is withdrawn Then the stop is removed and the route is Draft; with Warn the stop stays with a warning.

AC-TR-69 [TR-13, SV-08] Given a private vehicle owned by U When V (not owner) is the driver Then the vehicle is not selectable; with U as driver it is, and the transport-in-private-vehicle consent is checked.

AC-TR-70 [TR-13, A-356] Given a Completed private-vehicle route When the driver enters odometer start 1000 and end 999 Then error; 1000/1042 saves (42 km).

AC-TR-71 [TR-16.1, A-307] Given driver X on an In progress route When opening a stop's care summary Then shown and a view-audit entry recorded; on another driver's route "not found".

AC-TR-72 [TR-16.2] Given a driver on a stop When choosing "Report an incident" Then an incident Draft opens with session, route and client pre-filled.

---

## 10. Assumptions
Root: A-02, A-11, A-16, A-23, A-25, A-29, A-30, A-31, A-39, A-41, A-42, A-45, A-52, A-65, A-66, A-98, A-110 (amended R8.1), A-111..A-119, A-151, A-152, A-170..A-179, A-306, A-307, A-316, A-317, A-318, A-321, A-354, A-355, A-356. A-36 refined by A-306; A-155 Superseded by A-307.

## 11. Open questions
Q11, Q15 (blocking), Q21, Q26, Q27, Q33, Q50, Q51, Q52, Q70, Q71, Q72 (A-318), Q104, Q113, Q115, Q118, Q132.
