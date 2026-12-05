# 08 Bookings & Attendance

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-03 | First version, written as a pair with 07. Sources: original spec §8 (now in the `SYSTEM_REQUIREMENTS.md` appendix), root `CLAUDE.md` R2 (XF-01, XF-03..XF-07, D-1, A-01, A-05..A-07, A-10..A-18, A-23, A-37, A-38, A-43, A-49), the initial master plan. Handled the 3 root reviewer notes: (a) recording check-in/out times when back-filling an overdue session (BK-08.3, A-89) and ACs against wrong-date check-in (AC-BK-27, AC-BK-28); (b) new bookings on an overdue Published session **allowed with a warning** (BK-01.2, A-88); (c) concurrent overbooking ACs (AC-BK-08, AC-BK-19). Proposed A-88..A-97. |
| R1 | 2026-12-03 | Review round 1 (07-08). B1: editing check-in/out and Absence reason needs `Booking / Attendance`, not Booking/Edit; AC-BK-46. B2: BR-09 and AC-BK-38 apply to cancel only. B3: back-fill mode = "today > session date", regardless of Start date; A-89, AC-BK-27, AC-BK-47. B4: A-94 fixed 24-hour constant (superseded in R4). B5: edge cases 14/15, Q42. K1: A-95 current case manager; AC-BK-50/51. K2: AC-BK-52..56. K4: A-97 withdrawn, became Q43. K5: Q44. K6: root seed note. No disagreements. |
| R2 | 2026-12-03 | Review round 2. M3: coordinator interim decision for Q44 (stop handling on cancel). M4: BR-02 uses "active booking" (XF-03, A-154), A-65, AC-BK-58. §10 adds A-57, A-65, A-154, A-155. |
| R3 | 2026-12-03 | Final (APPROVED round 3). AC order fixed. |
| R-final | 2026-12-03 | Synced with root R5: BR-09, BR-09.1, Q44 per XF-04.2. |
| R4 | 2026-12-05 | Root R8 (NDIS/AU) addendum: short-notice A-300/A-301, support item copy, warnings, A-311. |
| R5 | 2026-12-05 | Root R8.1 (review round 1 of R8): **whole file translated to English** and the R4 addendum merged into the normal sections. Superseded text removed: 24-hour short-notice (old BK-06, A-94), AC-BK-16, AC-BK-17, AC-BK-49 withdrawn (IDs not reused), AC-BK-48 rewritten against A-300. §3 adds Cancellation initiator, Applied notice period, Support item number/unit, Absence category; §2 aligned with A-311 (Absence reason, Note, Absence category sensitivity). New BK-09.1 absence category and no-show handling (A-313), BK-12 restrictive practice use recording (A-314), venue timezone (A-306) replaces organisation timezone. New ACs AC-BK-66..AC-BK-74. No disagreements. |
| R6 | 2026-12-05 | Root R8.2: BK-12 allows recording a restrictive practice use from a Picked up stop before check-in (A-314, Q125); BK-01.5 adds the under-18 client warning (A-368); AC-BK-75 (end-to-end care warnings), AC-BK-76, AC-BK-77. |

---

## 1. Purpose & Scope
**Purpose:** record one client on one session (booking), manage the waitlist, cancellations, attendance (check-in/out, absent) and per-session counts, and capture the attendance data an NDIS claiming system needs (support item, short-notice, absence category). Owner of the booking lifecycle, XF-04 and XF-06.

**In scope:** BK-01..BK-12; manual waitlist promotion (A-14); booking cascades from 07 (XF-01, XF-07); impact on stops/feedback (XF-04); non-blocking care/plan/staffing warnings (XF-09.3, XF-11.3).

**Out of scope**
- Booking through the registration link / public page (A-09, pending Q7).
- Notifications to clients or emergency contacts (on promote, cancel) (Q8, A-14).
- Payment, invoicing and NDIS claim generation: price and support item are stored and exported only (Q10, SYSTEM_REQUIREMENTS §1, 16 EX-01).
- Auto promotion (A-14, pending Q2).
- Picked up automatically becoming Attended (A-11, pending Q26).
- Moving a booking to another session/client (A-18).
- Search/filter (Q30).

---

## 2. Actors & Permissions
| Resource / Feature / Action | Seed role | Scope |
|---|---|---|
| Booking / Bookings / Create, View, Edit | Coordinator: All. Case manager: Own (A-95). Admin: View. Support worker: View (Own-rostered, A-332) | A-25, pending Q15 |
| Booking / Bookings / Delete | Coordinator | All |
| Booking / Bookings / Cancel | Coordinator: All. Case manager: Own | A-95 |
| Booking / Bookings / Promote | Coordinator | All |
| Booking / Attendance / Check-in, Check-out, Mark absent (incl. editing check-in/out, Absence category and Absence reason) | Coordinator: All. Support worker: Own-rostered (A-332) | A-25 |
| Booking / Attendance / Record restrictive practice use | Coordinator: All. Support worker: Own-rostered | BK-12 |

- **Own (A-95):** by the **current** case manager of the client. After reassignment (CL-02) the new case manager sees and acts on the client's bookings and the old one loses access. A session's booking list shows only the case manager's own clients; the BK-10 counts remain session totals.
- **Own-rostered (A-332):** bookings of sessions the support worker is rostered to (15), from 2 days before the session date until 2 days after it is Completed.
- `Booking / Attendance` has no View action; attendance data is seen through `Booking / Bookings / View`.

**Sensitive fields (NF-02, CL-04, A-311, pending Q43):** the client name is not sensitive. Client personal data and emergency contact are shown only with `Client / Sensitive data / View` in scope (Coordinator All, Case manager Own, Driver Own, Support worker Own-rostered). The attendance screen gives quick access to the emergency contact (CL-03.2) and the care summary (13 CC-06). **Absence reason, Absence category, Note and restrictive practice use records** are sensitive: shown only to users who have `Client / Sensitive data / View` in scope **or** `Booking / Attendance`; others see "hidden" (A-311). Views of these fields are audited (A-307).

---

## 3. Data fields
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Session | Yes | Reference | – | Session Published at creation (BK-01). Not changeable (A-18) | BK-02: (client, session) unique among active bookings | No |
| Client | Yes | Reference | – | Client Active, not deleted (BK-01, GEN-03). Not changeable (A-18) | as above | Name: no; client detail per 04 |
| Service price | No | Reference | – | Only Active, non-deleted prices (GEN-03). Not changeable (A-92) | – | No |
| Price | Auto when Service price set | Decimal, 2 places, ≤9,999.99 | Copied from the service price (BK-04) | Unchanged when the price changes (CL-06). Currency A-37 | – | No |
| Support item number | Auto | Text ≤20 | Copied: service price's support item if set, else the session's (BK-04.1, A-305) | Not changeable (A-92) | – | No |
| Support item unit | Auto | Hour / Each / Day | Copied with the support item | Not changeable | – | No |
| Status | Auto | Confirmed / Wait-listed / Cancelled / Attended / Absent | Confirmed (or Wait-listed per BK-03) | Changes only via §4 | – | No |
| Waitlist position | Auto when Wait-listed | Integer 1..n | End of queue | Contiguous 1..n per session (A-12); empty when not Wait-listed | Unique in the session's waitlist | No |
| Note | No | Text ≤500 | – | GEN-07 | – | **Yes** (A-311) |
| Check-in datetime | When Attended | Datetime | See BK-08.3 | Date = session date in the venue timezone; not in future (A-89, A-306) | – | No |
| Check-out datetime | No | Datetime | See BK-08.3 | Needs check-in; ≥ check-in; not in future (A-10, A-89) | – | No |
| Absence category | When Absent | Client no-show / Client cancelled on the day / Provider-related / Other | – | Required on Mark absent (A-313) | – | **Yes** (A-311) |
| Absence reason | When Absent | Text ≤100 | – | Required on Mark absent (A-10). Editing needs `Booking / Attendance` | – | **Yes** (A-311) |
| Cancellation: who, when | Auto when Cancelled | – | – | – | – | No |
| Cancellation reason | Manual cancel (A-90) | Text ≤255 | – | Cascades use system reasons (A-01, A-84, XF-07.2) | – | No |
| Cancellation initiator | Manual cancel | Client/representative / Provider / Other | – | Required on manual cancel; cascades store Provider (A-301) | – | No |
| Short-notice flag | Auto when Cancelled, or when Absent (A-313) | Yes/No | No | BK-06, BK-09.1. Never recomputed | – | No |
| Applied notice period (days) | Auto when the flag is evaluated | Integer | The organisation setting at evaluation time (A-300) | Stored, exported | – | No |
| Audit (GEN-01) | Auto | – | – | – | – | No |

---

## 4. Status lifecycle (Booking)
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| (new) → Confirmed | Create (BK-01) | Coordinator, Case manager (Own) | Session Published; client Active; no duplicate active booking (BK-02); waitlist empty **and** Confirmed < Max (BK-03, A-13) | Copy price and support item (BK-04, BK-04.1); warnings BK-01.5 |
| (new) → Wait-listed | Create | as above | Session Published; waitlist not empty or Confirmed ≥ Max | Position = n+1; warnings BK-01.5 |
| Wait-listed → Confirmed | Promote (BK-07) | Coordinator | Session Published (A-12); position 1 (A-91); Confirmed < Max | Remaining positions move up 1; XF-11.3 warning |
| Confirmed → Cancelled | Cancel (BK-05) | Coordinator, Case manager (Own) | Session Published (A-90); initiator and reason entered; no Pending/Picked up stop on an In progress route (BR-09, Q44) | who/when/reason/initiator; short-notice per BK-06; freed place (XF-06); stop per BR-09 |
| Wait-listed → Cancelled | Cancel | as above | Session Published | Short-notice = No; renumber waitlist (A-12) |
| Confirmed/Wait-listed → Cancelled | Cascade cancel session (XF-01) | Person cancelling the session | Session Draft/Published cancelled | reason "Session cancelled[: reason]", initiator Provider, short-notice No, no promotion (A-01, A-84, A-301) |
| Wait-listed → Cancelled | Cascade complete session (XF-07.2) | Person completing | Session → Completed | reason "Session completed", initiator Provider, short-notice No |
| Confirmed → Attended | Check-in (BK-08) | Coordinator, Support worker (Own-rostered) | Session In progress (A-10) | Check-in datetime (BK-08.3) |
| Confirmed → Absent | Mark absent (BK-09) | Coordinator, Support worker (Own-rostered) | Session In progress; Absence category and reason entered | Short-notice per BK-09.1 |
| Absent → Attended | Check-in | Coordinator, Support worker (Own-rostered) | Session In progress (A-10) | Check-in datetime; Absence category/reason cleared; short-notice set back to No (A-93, A-313) |
| Attended → Absent | Mark absent | Coordinator, Support worker (Own-rostered) | Session In progress; no feedback (XF-04.3, A-17); category and reason | Check-in/out cleared (A-93); short-notice per BK-09.1 |
| Confirmed/Wait-listed → (soft deleted) | Delete (XF-04.1) | Coordinator | No stop, no feedback (A-15); session not Completed/Cancelled | Confirmed: freed place. Wait-listed: renumber |

**Forbidden transitions**
- Cancelled → anything (terminal; rebooking creates a new record, A-18).
- Attended/Absent → Cancelled; Attended/Absent → Confirmed (no undo check-in, A-93).
- Any attendance change when the session is Completed (XF-07.3) or not yet In progress (A-10).
- Wait-listed → Attended/Absent (promote first; promotion only while Published).
- Manual cancel while the session is In progress/Completed/Cancelled (A-90).
- Delete of Attended/Absent/Cancelled bookings, or of bookings with a stop/feedback (A-15).

---

## 5. Functional requirements
- **BK-01** Staff book an Active client onto a Published session; view/list/edit/delete bookings. Booking lists are filtered by session (A-42), paginated and sortable.
  - **BK-01.1** `[NEW: from A-43, D-1]` Registration closes does not block staff bookings in v1.
  - **BK-01.2** `[NEW: from A-88]` An overdue Published session (A-08) **still accepts new bookings**, with the warning "session date has passed", for Coordinator and Case manager (Own), to back-fill clients who attended without a booking. Capacity/waitlist rules apply as usual. Known limits (pending Q42): no back-fill after Start (edge 14); a back-filled booking goes Wait-listed when the session is full or the waitlist is not empty (edge 15).
  - **BK-01.3** `[NEW: from A-92, A-18]` Edit booking (`Booking / Bookings / Edit`) changes only the Note (while the session is not Completed/Cancelled). Absence category/reason (when Absent) and check-in/out (when Attended, BK-08.3) are editable only while the session is In progress and **need `Booking / Attendance`**. Session, Client, Service price, Price and support item are never editable.
  - **BK-01.4** `[NEW: from A-95]` A case manager books/cancels/edits the Note only for clients whose **current** case manager they are.
  - **BK-01.5** `[NEW: from XF-09.3, XF-11.3, A-302, A-310]` On create and promote the system shows non-blocking warnings: plan end before the session date; no emergency contact; care information review overdue; restrictive practice authorisation expired; required staff would exceed rostered counting staff; client under 18 on the session date (client DOB) while the session's "children/young people attending" flag is No (A-368; no DOB → no warning). The booking is saved.
- **BK-02** No two active bookings for the same client on the same session (also under concurrency). Cancelled or deleted bookings do not count.
- **BK-03** When Confirmed equals Max participants, or the waitlist is not empty (A-13), a new booking is Wait-listed with the next position.
  - **BK-03.1** `[NEW: from XF-06.4]` The Confirmed count never exceeds Max participants, even when several staff book/promote concurrently.
- **BK-04** If a service price is chosen its amount is copied into Price at creation; later changes/deactivation/deletion of the price do not affect it (CL-06).
  - **BK-04.1** `[NEW: from A-304, A-305]` The booking copies the support item number and unit at creation: from the service price when it has one, else from the session. Never changed afterwards.
- **BK-05** Cancel records who, when, reason (required for manual cancel, A-90).
  - **BK-05.1** `[NEW: from A-301]` Manual cancel requires the Cancellation initiator (Client/representative, Provider, Other). Cascades store Provider.
- **BK-06** `[REPLACED R8: from A-300, pending Q1, Q100]` Short-notice cancellation:
  - The notice period is the organisation setting **Short-notice period (days)**, default **7** (secondary source: NDIS Pricing Arrangements and Price Limits 2025-26; wording "clear days" vs 7 × 24 hours pending Q100). Interim: the period is measured as days × 24 elapsed hours before the reference point.
  - The reference point is A-38 (session date + start time; 00:00 of the session date without a start time), evaluated in the **venue timezone** (A-306).
  - Flag = Yes only when a **Confirmed** booking is cancelled manually with initiator **Client/representative** and (reference point − cancel time) < notice period, including cancellations after the reference point. Exactly equal → No.
  - Initiator Provider/Other, Wait-listed bookings, and cascades (XF-01, XF-07.2) → always No.
  - The applied notice period is stored with the flag. Changing the setting affects only later evaluations; stored flags are never recomputed.
  - Consequence in this app: store, display, export (16 EX-01). No charging, no claim.
- **BK-07** Freed place (cancel Confirmed, delete Confirmed, increase Max) with a non-empty waitlist: coordinator manually promotes position 1, positions move up (A-12, A-14, A-91). The session shows "N free places, M wait-listed". No client notification (Q8).
- **BK-08** Check-in: Confirmed (or Absent) booking → Attended, check-in datetime recorded. Check-out records check-out datetime. Only while the session is In progress (A-10).
  - **BK-08.1** Check-out needs a check-in; check-out ≥ check-in.
  - **BK-08.2** Picked up (09) does not check in (A-11, pending Q26).
  - **BK-08.3** `[NEW: from A-49, A-89]` Time recording:
    - Today = session date: default current time, staff may adjust within the session date, never in the future.
    - Back-fill: the only condition is **today > session date**, regardless of when the session was Started. No current-time default; time is mandatory; date fixed to the session date. Applies to check-in and check-out.
    - Always: check-in/out dates equal the session date in the venue timezone (A-306); not in the future; check-out ≥ check-in. Check-in is not tied to Actual start (A-83).
    - Audit records the real action time separately (GEN-01).
- **BK-09** Mark absent: Confirmed/Attended → Absent with Absence category and reason (≤100), only while In progress.
  - **BK-09.1** `[NEW: from A-313, pending Q100]` Absence category "Client no-show" or "Client cancelled on the day" sets short-notice = Yes with the applied notice period (a no-show is treated as a short-notice cancellation for claiming); "Provider-related" or "Other" sets No. Changing the category while Absent re-evaluates the flag; Absent → Attended resets it to No.
- **BK-10** Each session shows counts of Confirmed, Wait-listed, Cancelled, Attended, Absent and Max participants. Soft-deleted bookings are not counted.
- **BK-11** `[NEW: from XF-04.1, A-15]` Delete booking (soft) only when Confirmed/Wait-listed, without stop/feedback, and the session is not Completed/Cancelled.
- **BK-12** `[NEW: from A-314, pending Q125]` Restrictive practice use: while the session is In progress (and until Completed), users with `Booking / Attendance / Record restrictive practice use` record each use of a restrictive practice on an Attended booking, or on a Confirmed booking whose client has a Picked up stop on a route of the session (use during transport before check-in; R8.2): practice type (Seclusion, Chemical, Mechanical, Physical, Environmental), authorised (Yes/No, prefilled from 13 authorisation current on the session date), start and end datetime (on the session date; for transport uses within the route's In progress period; end ≥ start), staff involved, description ≤1000. An entry with authorised = No prompts "Report an incident" (14, category Unauthorised use of a restrictive practice). Entries are exported (16 EX-05) for the provider's monthly reporting; the app does not submit reports.

---

## 6. Business rules
- **BR-01** (BK-02, A-18) Rebooking after cancel creates a new record; the old one stays Cancelled.
- **BR-02** (A-23) A deactivated client keeps existing bookings, which can still be cancelled/promoted/checked in; no new bookings. Deleting a client is blocked while an **active booking** exists on a session not Completed/Cancelled (XF-03, A-154, 04) or while the client is involved in an open incident (XF-10.2). After deletion: bookings keep the stored name; feedback is read-only (A-154, 10). Operations on existing bookings of inactive clients per A-65.
- **BR-03** (XF-06.1, A-12) Promotion only while Published.
- **BR-04** (XF-06.3, A-13) Non-empty waitlist → new bookings always Wait-listed, even with free places.
- **BR-05** (A-12) Waitlist positions stay contiguous 1..n.
- **BR-06** (XF-05.1) Reducing Max below Confirmed is blocked (07). Increasing Max = freed place.
- **BR-07** (XF-07) Session Completed: attendance locked; Wait-listed → Cancelled.
- **BR-08** (XF-01) Session Cancelled: open bookings → Cancelled per A-01; no promotion.
- **BR-09** (root XF-04.2, A-16, A-175; Q44 Decided-interim) **Cancel** of a booking with a stop:
  - Pending stop on a Draft/Optimised route: stop removed; Optimised route → Draft.
  - Pending or Picked up stop on an In progress route: cancel **blocked**, message names the route.
  - Skipped stop (any route status) or a stop on a Completed route: cancel allowed, **stop kept**, route unchanged (BR-09.1).
  - Deleting a booking with a stop is already blocked by BK-11, so XF-04.2 applies to cancel only.
  - **BR-09.1** The kept stop points to a Cancelled booking: a historical exception to TR-02.
- **BR-10** (XF-04.3, A-17) Attended → Absent blocked while the booking has feedback.
- **BR-11** (A-10) Absent ↔ Attended editable until the session is Completed.

---

## 7. Cross-feature impacts
**Upstream**
- 07: session status, Max participants, venue timezone (A-306), support item (EV-10), XF-01, XF-05, XF-07, A-49.
- 04: client Active, case manager (Own), service price and support item (CL-05.1), NDIS plan dates (CL-07), emergency contact.
- 13: care warnings, restrictive practice authorisation (CC-06), consents.
- 15: rostered staff for ratio warnings and Own-rostered scope.
- 03: permission seed.

**Downstream**
- 09 Routes: TR-02 only Confirmed bookings become stops. XF-04.2 per BR-09. Attended/Absent do not affect stops. A-11.
- 10 Feedback: FB-02 only Attended; XF-04.3; A-15; A-32.
- 11 Notifications: no automatic notifications (Q8).
- 14 Incidents: BK-12 unauthorised use prompts an incident.
- 16 Exports: EX-01 uses status, check-in/out, support item, initiator, short-notice flag, applied period, absence category.

---

## 8. Edge cases & error conditions
1. Two staff book different clients into the last place → exactly 1 Confirmed, 1 Wait-listed (BK-03.1).
2. Two staff book the **same client** concurrently → only 1 booking (BK-02).
3. Two coordinators promote with 1 free place → only 1 succeeds.
4. Cancel Confirmed and new booking concurrently with an empty waitlist → the new booking may be Confirmed; never above Max.
5. Booking on Draft/In progress/Completed/Cancelled sessions → blocked.
6. Inactive or deleted client → not selectable; direct request blocked (not found if deleted).
7. Inactive service price → not selectable.
8. Price 9,999.99 → copied exactly.
9. Overdue session Started a later day: check-in dated today → blocked (wrong date).
10. Session on day D, client leaves 00:10 on D+1 → check-out on D+1 blocked (A-89); leave check-out empty and note the real time; never enter a fake time.
11. Deleted booking or no permission → not found.
12. Session cancelled while a coordinator has the promote form open → promote blocked.
13. Max increased with an empty waitlist → nothing to promote.
14. Walk-in after Start: cannot be booked (pending Q42).
15. Back-fill into a full overdue session → Wait-listed, cannot check in (pending Q42).
16. Notice-period setting changed between two cancellations → each booking keeps the period applied at its own cancellation.
17. Session in Australia/Perth, cancellation made from Sydney → reference point evaluated in Perth time.

---

## 9. Acceptance criteria
AC-BK-01 [BK-01, BK-04] Given session Published Max 10, no bookings, client Active, service price Active 45.50 When the coordinator books the client with that price Then the booking is Confirmed with Price 45.50.

AC-BK-02 [BK-01] Given a session Draft (or In progress, Completed, Cancelled) When staff book a client Then blocked "session not accepting bookings".

AC-BK-03 [BK-01, GEN-03] Given a deactivated client When booking onto a Published session Then the client is not selectable; a direct request is blocked.

AC-BK-04 [BK-01, BR-02, A-23] Given a client with a Confirmed booking is then deactivated When the coordinator views and checks in while the session is In progress Then the booking remains and check-in succeeds.

AC-BK-05 [BK-01.2, A-88] Given a Published session dated 2 days ago, Confirmed < Max, empty waitlist When the coordinator books Then warning "session date has passed"; booking Confirmed.

AC-BK-06 [BK-01.1, A-43] Given Registration closes has passed When the coordinator books Then the booking is created.

AC-BK-07 [BK-02] Given a Wait-listed booking for the client When booking the client again on the same session Then blocked; if the old booking is Cancelled a new booking is allowed (A-18).

AC-BK-08 [BK-02, concurrency] Given no booking for the client When two staff book the client concurrently Then exactly 1 booking is created, the other reports a duplicate.

AC-BK-09 [BK-03] Given Max 10, 10 Confirmed, empty waitlist When booking a new client Then Wait-listed position 1.

AC-BK-10 [BK-03, A-13] Given Max 10, 9 Confirmed, 2 Wait-listed When booking a new client Then Wait-listed position 3.

AC-BK-11 [BK-03.1, XF-06.4] Given Max 10, 9 Confirmed, empty waitlist When two staff concurrently book two different clients Then 1 Confirmed, 1 Wait-listed position 1; Confirmed = 10.

AC-BK-12 [BK-03.1, A-81] Given Max 1, empty waitlist When three staff book three clients concurrently Then 1 Confirmed, 2 Wait-listed positions 1 and 2.

AC-BK-13 [BK-04, CL-06] Given a booking with Price 45.50 When the admin changes the price to 60.00 or deactivates it Then the booking keeps 45.50.

AC-BK-14 [BK-01.3, A-92] Given a Confirmed booking When the coordinator tries to change Session, Client, Service price or support item Then blocked; a Note of 500 characters saves, 501 errors.

AC-BK-15 [BK-05, A-90] Given a Confirmed booking, session Published When cancelling without a reason Then error; with a reason of 255 characters and an initiator Then Cancelled with who/when/reason/initiator.

AC-BK-16 – withdrawn in R5 (24-hour rule superseded by A-300; see AC-BK-61).

AC-BK-17 – withdrawn in R5 (superseded by AC-BK-67).

AC-BK-18 [BK-07, A-12, A-91] Given Max 10, 10 Confirmed, 3 Wait-listed When one Confirmed is cancelled and the coordinator promotes position 1 Then it is Confirmed; the other two are positions 1 and 2; Confirmed = 10.

AC-BK-19 [BK-07, XF-06.4] Given 9 Confirmed / Max 10, 2 Wait-listed When two coordinators promote concurrently Then only 1 succeeds; Confirmed = 10.

AC-BK-20 [BK-07, A-91] Given free places and 3 Wait-listed When promoting position 2 Then blocked; only position 1 can be promoted.

AC-BK-21 [BK-07, A-12] Given session In progress with Wait-listed bookings and free places When promoting Then blocked.

AC-BK-22 [BK-07, A-12] Given Wait-listed positions 1, 2, 3 When position 2 is cancelled Then positions are 1, 2.

AC-BK-23 [BK-07, XF-05.1] Given 10 Confirmed / Max 10, 3 Wait-listed When Max is raised to 12 Then the session shows 2 free places, waitlist 3; no status changes automatically.

AC-BK-24 [BK-08, A-10] Given a Published session dated today, Confirmed booking When checking in Then blocked (session not In progress).

AC-BK-25 [BK-08, BK-08.3] Given session In progress dated today When checking in a Confirmed booking Then Attended with the current time as default.

AC-BK-26 [BK-08.1] Given Attended with check-in 10:00 When check-out 09:59 Then error; 10:00 or later (not future) saves. A Confirmed booking without check-in cannot be checked out.

AC-BK-27 [BK-08.3, A-49, A-89] Given session dated 01/03, Started on 04/03, Confirmed booking When checking in on 04/03 Then no current-time default, date fixed 01/03, time required; entering 10:15 stores 01/03 10:15; audit records the action on 04/03.

AC-BK-28 [BK-08.3, A-89] Given session dated 01/03 In progress When entering check-in/out dated 04/03 or 28/02, or a future instant Then error "check-in/out must be on the session date".

AC-BK-29 [BK-08.3, A-306] Given a venue in Australia/Sydney, session dated 01/03 When checking in 01/03 08:30 Sydney time (28/02 in UTC) Then valid.

AC-BK-30 [BK-09, A-10] Given session In progress, Confirmed booking When Mark absent without reason or category Then error; reason 100 characters with a category → Absent; 101 characters error.

AC-BK-31 [BR-11, A-93] Given an Absent booking with category Client no-show, session In progress When checking in Then Attended, check-in set, Absence category/reason cleared, short-notice = No.

AC-BK-32 [BR-10, XF-04.3, A-17] Given an Attended booking with feedback When Mark absent Then blocked; delete the feedback first.

AC-BK-33 [XF-07.3] Given session Completed When changing check-in/out or Attended ↔ Absent Then blocked.

AC-BK-34 [BK-10] Given Max 10 with 5 Confirmed, 2 Wait-listed, 1 Cancelled, 1 Attended, 1 Absent and 1 deleted When viewing the session Then 5/2/1/1/1 and Max 10.

AC-BK-35 [BK-11, A-15] Given a Confirmed booking without stop/feedback, session Published, waitlist of 1 When deleting Then soft deleted (not found on access), 1 free place to promote.

AC-BK-36 [BK-11, A-15] Given an Attended booking, or a Confirmed booking that is a stop When deleting Then blocked.

AC-BK-37 [BR-09, XF-04.2, A-16] Given a Confirmed booking that is a stop on an Optimised route When cancelling Then the stop is removed and the route returns to Draft.

AC-BK-38 [BR-09, XF-04.2] Given a Confirmed booking with a Pending stop on an In progress route When cancelling Then blocked; handle it on the route first.

AC-BK-39 [XF-01, A-01] Given Confirmed and Wait-listed bookings on a Published session When the session is cancelled Then both Cancelled, reason "Session cancelled", initiator Provider, short-notice No, no promotion.

AC-BK-40 [XF-07.2] Given session In progress with 2 Wait-listed and all Confirmed processed When Complete Then both Cancelled with reason "Session completed", initiator Provider, short-notice No.

AC-BK-41 [BK-01.4, A-95, GEN-08] Given case manager A When booking or cancelling for a client of case manager B Then refused (client not listed; direct request: not found).

AC-BK-42 [GEN-08, A-52] Given a case manager viewing own client's booking When trying to check in or promote Then "permission denied".

AC-BK-43 [GEN-06] Given a soft-deleted booking When accessed directly Then "not found".

AC-BK-44 [Lifecycle, A-18] Given a Cancelled booking When changing to Confirmed or checking in Then blocked.

AC-BK-45 [A-90] Given session In progress, Confirmed booking When cancelling manually Then blocked (use Mark absent).

AC-BK-46 [BK-01.3, §2, A-52] Given a case manager with Booking Edit (Own), an Attended booking of own client, session In progress When editing check-in time or Absence reason Then "permission denied"; editing the Note saves.

AC-BK-47 [BK-08.3, A-89] Given session dated 01/03 Started 01/03 still In progress on 02/03, Attended with check-in 01/03 10:00 When checking out on 02/03 Then no current-time default, date fixed 01/03, time required; 15:00 stores 01/03 15:00.

AC-BK-48 [BK-06, A-300] Given a Wait-listed booking, session starts in 2 hours When cancelled with initiator Client/representative Then short-notice = No.

AC-BK-49 – withdrawn in R5 (superseded by AC-BK-68).

AC-BK-50 [A-95, CL-02] Given client X moved from case manager A to B When A and B open X's booking Then A gets "not found"; B can view and cancel.

AC-BK-51 [A-95, BK-10] Given 8 bookings on a session, 2 of case manager A's clients When A lists the session's bookings Then A sees 2; the BK-10 counts still show totals of 8.

AC-BK-52 [BK-07] Given Confirmed = Max, waitlist 2 When promoting position 1 Then blocked (no free place).

AC-BK-53 [BK-04, GEN-03] Given an inactive service price When creating a booking Then not selectable; direct request blocked.

AC-BK-54 [A-93] Given Attended with check-in 10:00, check-out 14:00, no feedback, session In progress When Mark absent with category and reason Then Absent; check-in/out cleared.

AC-BK-55 [BK-11, A-12] Given Wait-listed positions 1, 2, 3 without stop/feedback When deleting position 1 Then soft deleted; remaining positions 1, 2.

AC-BK-56 [BK-01.3] Given session Completed When editing a booking Note Then blocked.

AC-BK-57 [BR-09.1, Q44] Given a Confirmed booking with a Picked up stop on a Completed route, session Published When cancelling Then Cancelled; the stop stays Picked up; the route stays Completed.

AC-BK-58 [BR-02, XF-03, A-154] Given a client with 1 Attended booking on an In progress session When the admin deletes the client Then blocked; after the session is Completed deletion succeeds and the booking shows the stored name.

AC-BK-59 [BR-09, Q44] Given a Confirmed booking with a Skipped stop on an In progress route When cancelling Then succeeds; stop stays Skipped; route stays In progress.

AC-BK-60 [BR-09, Q44] Given a Confirmed booking with a Picked up stop on an In progress route When cancelling Then blocked, message names the route.

AC-BK-61 [BK-06, A-300, A-306] Given notice period 7 days, session 10/01 09:00 at a Sydney venue, Confirmed booking When cancelled with initiator Client/representative at 03/01 09:01 Then short-notice = Yes, applied period 7; at 03/01 09:00 Then No; with initiator Provider at 09/01 Then No.

AC-BK-62 [BK-06] Given a booking was flagged Yes with applied period 7 When the setting changes to 2 days Then the stored flag and applied period 7 remain; a later client cancellation of another booking 3 days before is No with applied period 2.

AC-BK-63 [BK-05.1, A-301] Given a manual cancel without initiator Then error "initiator required".

AC-BK-64 [BK-04.1, A-305] Given a service price with support item A and a session with support item B When booking with that price Then the booking stores A; without a price Then B; with neither Then empty.

AC-BK-65 [BK-01.5, A-302] Given the client's plan end is before the session date When booking Then warning; the booking is saved.

AC-BK-66 [BK-05.1, XF-01] Given a session is cancelled When its open bookings are cascaded Then each stores initiator Provider.

AC-BK-67 [BK-06, A-38] Given notice period 7 days, session 10/01 without a start time When a client-initiated cancel happens at 03/01 00:01 Then Yes (reference 10/01 00:00); at 02/01 23:59 Then No.

AC-BK-68 [BK-06] Given an overdue Published session (dated yesterday), Confirmed booking When cancelled with initiator Client/representative Then Yes; with initiator Other Then No.

AC-BK-69 [BK-09.1, A-313] Given session In progress, Confirmed booking When Mark absent with category Client no-show Then short-notice = Yes with the applied period; with category Provider-related Then No.

AC-BK-70 [BK-09.1] Given an Absent booking with category Other When the coordinator changes the category to Client cancelled on the day Then short-notice becomes Yes.

AC-BK-71 [§2, A-311] Given a user with Booking View but neither Sensitive data View nor Booking Attendance When viewing an Absent booking Then Absence category, reason and Note are hidden; a coordinator sees them and the view is audited (A-307).

AC-BK-72 [§2, A-332] Given support worker S rostered on session X (In progress) When S checks in a Confirmed booking of X Then Attended; S checking in a booking of session Y where S is not rostered Then "not found".

AC-BK-73 [BK-12, A-314] Given an Attended booking, session In progress, client with a current authorisation for Physical restraint When the coordinator records a Physical use 10:00–10:05 Then saved with authorised = Yes; end 09:59 Then error.

AC-BK-74 [BK-12] Given a client without a current authorisation When recording a Seclusion use Then saved with authorised = No and the "Report an incident" prompt appears; a user without the Record permission gets "permission denied".

AC-BK-75 [BK-01.5, XF-09.3, A-310] Given a client without emergency contact and with an overdue care review When the coordinator books the client Then both warnings are shown on the booking screen and the booking is saved Confirmed.

AC-BK-76 [BK-12, A-314] Given client X's booking is Confirmed (not yet checked in) and X's stop is Picked up on an In progress route When the coordinator records a Physical use at 08:40 Then saved on X's booking; for a client whose stop is still Pending and not checked in Then blocked.

AC-BK-77 [BK-01.5, A-368] Given a session with "children/young people attending" = No and client X aged 16 on the session date When booking X Then warning "client under 18; set the children flag"; booking saved. For a client without DOB Then no warning.

---

## 10. Assumptions
Root: A-01, A-05, A-06, A-07, A-08, A-10..A-18, A-23, A-25, A-37, A-38, A-41, A-42, A-43, A-49, A-52, A-57, A-65, A-81, A-83, A-84, A-88..A-93, A-95, A-96, A-154, A-300, A-301, A-302, A-305, A-306, A-307, A-310, A-311, A-313, A-314, A-332, A-368. A-94 and A-155 are Superseded (R8).

## 11. Open questions
Q1 and Q100 (short-notice, incl. no-show wording), Q2 **blocking 08**, Q7, Q8, Q10, Q13, Q15 **blocking**, Q18, Q103, Q19, Q25, Q26, Q28, Q42, Q43 (A-311), Q44 (Decided-interim), Q125 (restrictive practice reporting).
