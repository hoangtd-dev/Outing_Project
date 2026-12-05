# 07 Events & Sessions

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-03 | First version, written as a pair with 08. Sources: original spec §7, root R2 (XF-01, XF-03, XF-05, XF-07, D-1, A-01..A-09, A-26, A-43..A-45, A-49, A-50). Proposed A-80..A-87. |
| R1 | 2026-12-03 | Review round 1 (07-08): BR-Time for Start/End time (A-98); EV-09 persistent RA-13 warning; Q41; cancel reason ≤236; Publish past date (A-99); A-82 naming; ACs AC-EV-37..45; EV-05.1; EV-08.1. No disagreements. |
| R2 | 2026-12-03 | Review round 2: Q41 interim (XF-07.4); EV-09 per A-71; XF-05.4/A-150; BR-Time naming; email suggestion A-166; ACs AC-EV-49..53. No disagreements. |
| R-final | 2026-12-03 | Synced with root R5 (XF-07.4). |
| R3 | 2026-12-03 | Final (APPROVED round 3). |
| R4 | 2026-12-05 | Root R8 (NDIS/AU) addendum: EV-10, EV-11, staffing/care/incident checks. |
| R5 | 2026-12-05 | Root R8.1: **whole file translated to English**, addendum merged. Timezone references (A-36) replaced by the venue timezone (A-306). Ratio override per A-352 (revised): Coordinator or Administrator with `Session / Sessions / Start` + `Start with ratio override`, mandatory reason, Administrators notified in-app. Complete warns about unsubmitted work records (A-359) and open incidents (XF-10.1). Start re-checks credentials and lists care warnings. Session ratio and children flag are owned by 15 (fields listed here for completeness). New ACs AC-EV-58..AC-EV-61. No disagreements. |
| R6 | 2026-12-05 | Root R8.2: AC-EV-62 (end-to-end Complete warning for open incidents, T07-17). |

---

## 1. Purpose & Scope
**Purpose:** manage Events (outing types) and Sessions (one dated occurrence with venue and capacity); owner of the session lifecycle and the cascades on cancel/edit/complete.

**In scope**
- Event CRUD (EV-01) incl. default support item (EV-10).
- Session CRUD per event (EV-02), Publish (EV-03), Start/Complete (EV-05), Cancel with cascade (EV-06, XF-01).
- Unique registration token per session (EV-04, A-09).
- Current assessment warnings (RA-13) on venue assignment, date change and Publish (A-26).
- Overdue warnings (A-08); editing Published sessions (XF-05).
- Venue timezone for all session time rules (EV-11, A-306).
- Lifecycle checks contributed by 12/13/14/15: staffing ratio (XF-11), credentials (XF-08), care warnings (XF-09.3), open incidents (XF-10.1), work records (A-359).

**Out of scope**
- Public registration page and booking via link (A-09, pending Q7); token regeneration (A-80).
- Sending email: 07 only **suggests** opening the compose form (A-03); 11 owns compose/approve/send.
- Bookings/attendance (08), routes (09), feedback (10), rostering and ratio fields (15), incidents (14).
- Recurring sessions, copying sessions; search/filter (Q30).

---

## 2. Actors & Permissions
| Resource / Feature / Action | Seed role | Scope | Notes |
|---|---|---|---|
| Event / Events / Create, View, Edit, Delete | Coordinator all. Admin, Case manager: View | All | |
| Session / Sessions / Create, View, Edit, Delete | Coordinator all. Admin, Case manager: View. Driver: View (Own). Support worker: View (Own-rostered) | Driver Own = session with a non-deleted route the driver drives in Draft/Optimised/In progress (A-66). Support worker Own-rostered (A-332) | A-25, pending Q15 |
| Session / Sessions / Publish, Start, Complete, Cancel | Coordinator | All | |
| Session / Sessions / Start with ratio override | Coordinator, Administrator (A-352) | All | Requires Start as well |

- No client-sensitive fields in 07; session screens show booking counts only. Care summaries are opened per client (13).
- Registration token shown only on the session detail to users with Session View, never in lists.
- GEN-08, GEN-06 (not found), A-52 (permission denied).

---

## 3. Data fields

### 3.1 Event
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Name | Yes | Text ≤100 | – | Non-empty after trim | Not unique (A-87) | No |
| Default support item number | No | Text ≤20 | – | Format per A-304 | – | No |
| Default support item unit | Required with support item | Hour / Each / Day | – | – | – | No |
| Default group ratio | No | "1:N", N 1..15 | – | Owned by 15 (A-350) | – | No |
| Audit (GEN-01) | Auto | – | – | – | – | No |

### 3.2 Session
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Event | Yes | Reference | Parent event | Not deleted; never changed (A-85) | – | No |
| Venue | No while Draft; **required to Publish** (EV-03) | Reference | – | Only Active venues for new assignment (GEN-03, A-24). Assigned venue later deactivated stays. Venue used by a session not Completed/Cancelled cannot be deleted (XF-03) | – | No |
| Description | No | Long text | – | – | – | No |
| Date | Yes | Date | – | Valid date in the venue timezone (A-306; organisation timezone without venue). Past dates allowed for Draft (A-86) | – | No |
| Start time | No | Time | – | Local time of the venue timezone | – | No |
| End time | No | Time | – | With both: end > start (GEN-07). End only with Start (A-86) | – | No |
| Max participants | Yes | Integer | – | 1..999 (A-81). When Published: not below current Confirmed (XF-05.1) | – | No |
| Support item number / unit | No | Text ≤20 / Hour, Each, Day | From the event (EV-10) | Format A-304; editable while Draft/Published | – | No |
| Group ratio, Children/young people attending, roster | See 15 §3.1 | – | – | Owned by 15 | – | No |
| Registration link (token) | Auto | Token | Generated on create | Unique, hard to guess; not editable, not regenerated (A-80) | Global, incl. deleted sessions | No |
| Registration closes | No | Datetime | – | Not after the **Registration closes limit** = date + start time, else 23:59 of the session date (A-82); differs from the short-notice reference A-38 (BR-Ref). v1 stores and validates only (A-43) | – | No |
| Status | Auto | Draft / Published / In progress / Completed / Cancelled | Draft | Only via §4 | – | No |
| Actual start / Actual end | Auto | Datetime | – | Time of Start / Complete (A-83); end ≥ start | – | No |
| Ratio override (who, when, reason) | Auto on override | Reason ≤255 | – | Required when overriding (A-352) | – | No |
| Cancellation (who, when, reason) | Auto on Cancel; reason optional | Typed reason ≤236 so "Session cancelled: <reason>" ≤255 (A-84) | – | – | – | No |
| Audit (GEN-01) | Auto | – | – | – | – | No |

---

## 4. Status lifecycle (Session)
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| (new) → Draft | Create | Coordinator | Event exists, not deleted | Token generated (A-80); support item from the event (EV-10) |
| Draft → Published | Publish (EV-03) | Coordinator | Date, Venue (Active; inactive blocked, XF-05.4, A-150), Max valid, group ratio set (15). Past date allowed with overdue warning (A-99) | RA-13 warning if no current assessment (A-26, A-50, Q6); staffing warning XF-11.1; bookings accepted (08) |
| Draft → Cancelled | Cancel | Coordinator | – | No bookings exist. XF-01.2 for any routes (A-02). Email suggestion (XF-01.3) |
| Published → In progress | Start (EV-05) | Coordinator | Today ≥ Date in the venue timezone (A-49, A-306); overdue allowed (A-08). Compliant rostered counting staff ≥ required staff for Confirmed clients, or override (XF-11.2, A-352) | Warning on free places with waitlist (EV-05.1); care warning list (XF-09.3); non-compliant rostered staff listed (XF-08.2); Actual start (A-83); attendance allowed (A-10); no new bookings; promotion stops (A-12) |
| Published → Cancelled | Cancel (EV-06) | Coordinator | No In progress route (XF-01.2) | XF-01: open bookings → Cancelled (A-01), Draft/Optimised routes soft deleted, Completed routes kept, email suggestion (A-03) |
| In progress → Completed | Complete (EV-05) | Coordinator | No Confirmed bookings left (XF-07.1, A-07, Q13). No In progress route (XF-07.4, Q41) | Actual end (A-83); Wait-listed → Cancelled (XF-07.2); attendance locked (XF-07.3); Draft/Optimised routes soft deleted; warnings, not blocking: open incidents (XF-10.1), unsubmitted work records (A-359), Attended without feedback (FB-01.3) |

**Forbidden transitions**
- Draft → In progress / Completed; Published → Completed.
- In progress → Cancelled (XF-01.5); In progress → Published/Draft; Published → Draft (A-85).
- Any transition out of Completed or Cancelled.
- Start when today < Date in the venue timezone (A-49).
- Start with ratio unmet without override permission (XF-11.2).

**Overdue (A-08):** Published session with Date < today (venue timezone) not Started. No automatic change; lists and detail show "overdue". Coordinator may Start (back-fill, A-49) or Cancel.

**Not completed past date (EV-08.1):** In progress session with Date < today shows "not completed". No automatic change.

---

## 5. Functional requirements
- **EV-01** Coordinators create/view/list/edit/delete events. Editable: Name and default support item/ratio. Delete per EV-01.1.
  - **EV-01.1** `[NEW: from XF-03]` Event delete is blocked while it has a non-deleted session (any status); the message states the number of sessions.
- **EV-02** Coordinators create/view/list/edit/delete sessions of an event. Lists filtered by event (A-42), paginated/sortable (GEN-04).
  - **EV-02.1** `[NEW: from A-85]` Editable by status: Draft all fields (except Event, token). Published: Venue, Description, Date, Start/End time, Max, Registration closes, support item (per XF-05 and BR-Time). In progress: Description only. Completed/Cancelled: nothing.
  - **EV-02.2** `[NEW: from XF-03, A-45]` Delete only when Draft **and** without non-deleted booking, route, session email or roster entry. Otherwise blocked with guidance to Cancel.
  - **EV-02.3** `[NEW: from RA-13, A-26]` Assigning/changing the venue or the Date of a Draft/Published session warns (not blocks) when there is no current assessment for the session date.
- **EV-03** Publish only with Date, Venue, Max and group ratio. An inactive assigned venue blocks Publish (XF-05.4, A-150, Q37). RA-13 warning (A-26). Past Date allowed with overdue warning (A-99). Staffing warning when rostered counting staff < staff required at Max participants (XF-11.1).
- **EV-04** Each session has a unique, hard-to-guess registration token generated on create (A-80). Registration closes stored and validated (A-82). No public page in v1 (A-09, Q7); does not block staff bookings (A-43, D-1).
- **EV-05** Start records Actual start, Complete records Actual end (A-83). Start precondition A-49 and XF-11.2; Complete precondition XF-07.1 and XF-07.4.
  - **EV-05.1** `[NEW: from A-12]` Start with free places and a non-empty waitlist warns "N places free, M wait-listed not promoted; promotion is not possible after Start". The coordinator may cancel to promote first, or Start.
  - **EV-05.2** `[NEW: from XF-08.2, XF-09.3, XF-11.2, A-352]` Start shows: rostered staff not compliant on the session date (not counted); Confirmed clients with care warnings (overdue care review, expired restrictive practice authorisation, missing emergency contact). When compliant counting staff < required staff, Start is blocked; a user with `Start with ratio override` may Start after entering a reason; Administrators are notified in-app; the override is audited.
  - **EV-05.3** `[NEW: from XF-10.1, A-359]` Complete shows non-blocking warnings: non-Closed, non-Voided incidents of the session; rostered staff whose work record is not Submitted.
- **EV-06** Cancel cancels open bookings and suggests composing an email (XF-01). Optional reason (A-84).
  - **EV-06.1** `[NEW: from XF-01.2]` Cancel blocked while a route is In progress; the message names it.
  - **EV-06.2** `[NEW: from XF-01.3, A-03]` After a successful cancel, suggest opening the session email compose form; no record is created; may be skipped. Users without `Notification / Session emails / Create` do not see it (A-166). Same for date/venue changes (BR-XF05.2) and time changes (BR-Time).
  - **EV-06.3** Cancel is all-or-nothing across session, bookings and routes.
- **EV-07** `[NEW: from XF-05]` Editing a Published session: §6 BR-XF05.
- **EV-08** `[NEW: from A-08]` "Overdue" warning for Published sessions past their date.
  - **EV-08.1** "Not completed" warning for In progress sessions past their date (in the event's session list and session detail, A-42).
- **EV-09** `[NEW: from RA-13, A-26, A-44, A-71]` Persistent RA-13 warning on detail and list of Draft/Published sessions whose venue has no current assessment for the session date, reflecting the current state (incl. assessments deleted/deactivated after Publish). Per A-71: Session View shows the indicator and Valid until (or "no expiry"); "No current assessment" when absent; details and link only with `RiskAssessment / Assessments / View`. Not shown for In progress/Completed/Cancelled.
- **EV-10** `[NEW: from A-305]` Event default support item number/unit; sessions inherit on creation and may override while Draft/Published. Bookings copy per 08 BK-04.1.
- **EV-11** `[NEW: from A-306]` All session date/time rules (Date validity, overdue, Start, Registration closes limit, short-notice reference A-38, attendance dates, incident deadlines and credential/consent validity of the session) use the **venue timezone** (05 VN-05); a Draft session without venue uses the organisation timezone. Changing the venue of a Published session to a venue in another timezone is handled as both a venue change (XF-05.2) and a Start time change (XF-05.5).

---

## 6. Business rules
- **BR-D1** (D-1, A-05) A full session is **not** closed; new bookings are Wait-listed (08 BK-03).
- **BR-XF05.1** (XF-05.1, A-06) Max cannot drop below current Confirmed (error states the count). Increasing Max with a waitlist = freed place (XF-06), promotion manual (A-14).
- **BR-XF05.2** (XF-05.2) Date or Venue change on a Published session: blocked with an In progress route; warning + email suggestion (A-03); RA-13 re-check; Optimised routes → Draft (09); booking statuses unchanged; later short-notice uses the new reference (A-38); past date allowed (overdue, A-86); Registration closes must stay valid (A-82); credentials and consents of rostered staff/stops are re-evaluated for the new date (XF-08, XF-09) with warnings.
- **BR-Time** (XF-05.5, A-98) Start time change on a Published session: as BR-XF05.2 (blocked with an In progress route; warning + email suggestion; Optimised routes → Draft; short-notice reference moves for later cancels, stored flags unchanged; Registration closes stays valid), no RA-13 re-check. End time only: **not blocked**, routes unchanged, warning + email suggestion.
- **BR-XF07** (XF-07) Complete: blocked with Confirmed bookings; Wait-listed auto-Cancelled ("Session completed", short-notice No, who = completer, initiator Provider); attendance locked.
  - **BR-XF07.4** (XF-07.4, Q41 Decided-interim, A-177) Complete blocked while a route is In progress (message names it). On success: Draft/Optimised routes soft deleted (audit "Session completed"); Completed routes kept.
- **BR-Ref** (A-38, A-82) Two distinct reference points: (1) **short-notice reference** = date + start time, 00:00 of the session date without start time; (2) **Registration closes limit** = date + start time, 23:59 without start time.
- **BR-XF01** (XF-01, A-01) Cancel: open bookings → Cancelled, who = canceller, when = cancel time, reason "Session cancelled[: reason]", initiator Provider, short-notice No, no promotion. Already Cancelled bookings unchanged.
- **BR-Start** (A-49, A-306) Start allowed when today ≥ Date in the venue timezone; no booking required.
- **BR-Venue-inactive** Inactive venue on a Draft session blocks Publish (XF-05.4, A-150). Sessions Published before deactivation keep the venue and Start normally. Venue address change: XF-05.3/A-151 (owner 05). A venue cannot be deleted while used by a session not Completed/Cancelled (XF-03).
- **BR-Audit** Every Publish/Start/Complete/Cancel/Delete and ratio override records who/when (GEN-01).

---

## 7. Cross-feature impacts
**Upstream**
- 05 Venue: Active/not deleted venues (A-24); delete blocked (XF-03); Publish with inactive venue blocked (XF-05.4); address change (XF-05.3); venue timezone (VN-05).
- 06 Risk assessment: current assessment (A-26, A-50); deletion re-evaluates RA-13 (A-44).
- 03: permission seed; 12: compliance (XF-08); 13: care warnings (XF-09.3); 14: open incidents (XF-10.1); 15: ratio, roster, work records (XF-11, A-359).

**Downstream**
- 08: XF-01, XF-05.1, XF-06 (promotion only while Published), XF-07, A-10/A-49, A-88, support item (EV-10), venue timezone (A-306).
- 09: XF-01.2, XF-05.2, BR-Time, XF-05.3, A-45 delete, XF-07.4; driver Own (A-66).
- 10: XF-07.3, A-32; FB-01.3 indicator shown on the session.
- 11: email suggestion (A-03, A-166); A-04; A-45.
- 16: session dates/times with venue offset, support item, ratio.

---

## 8. Edge cases & error conditions
1. Concurrent Cancel and Start → only one succeeds; the other reports the changed state.
2. Cancel while a booking is being created → no Confirmed/Wait-listed booking survives on a Cancelled session.
3. Reducing Max concurrently with a new Confirmed booking → evaluated on the real count; never Confirmed > Max (XF-06.4).
4. Overdue Published session: still bookable with warning (A-88), can Start or Cancel.
5. Date changed to the past: allowed, session becomes overdue.
6. Event delete with sessions: blocked (EV-01.1).
7. Deleted session or no view permission: "not found".
8. Start of a Published session whose venue became inactive after Publish: allowed.
9. Registration closes after the limit → validation error (A-82).
10. Max 0, negative, decimal, > 999 → error (A-81).
11. Complete with Confirmed left → error naming the count.
12. Cancel of a Draft session with a Draft route → route soft deleted (XF-01.2).
13. Complete concurrent with check-in/Mark absent → evaluated on the real state; never a Completed session with Confirmed bookings.
14. In progress past its date → "not completed" warning.
15. Complete concurrent with Start route → only one succeeds.
16. Session at a Perth venue viewed by a Sydney coordinator → dates and overdue evaluated in Perth time.
17. Ratio becomes unmet after a rostered staff member's first aid expires on the session date → Start blocked unless overridden.

---

## 9. Acceptance criteria
AC-EV-01 [EV-01] Given a coordinator When creating an event with a Name of 100 characters Then saved with created by/at.

AC-EV-02 [EV-01, GEN-07] Given a coordinator When the Name is empty or 101 characters Then field error, not saved.

AC-EV-03 [EV-01.1, XF-03] Given an event with 2 non-deleted sessions (one Completed, one Draft) When deleting Then blocked, message states 2 sessions.

AC-EV-04 [EV-01.1] Given an event without sessions (or only deleted ones) When deleting Then soft deleted; access returns "not found".

AC-EV-05 [EV-01, GEN-08, A-52] Given a Case manager (View only) When creating or editing an event Then "permission denied".

AC-EV-06 [EV-02, GEN-06] Given a soft-deleted session When accessed directly Then "not found".

AC-EV-07 [EV-02, A-80] Given a new session When saved Then Draft with a unique registration token; no regenerate action exists.

AC-EV-08 [EV-02, GEN-07] Given Start time 10:00 When End time 10:00 or 09:30 Then error "end must be after start".

AC-EV-09 [EV-02, A-81] Given Max 0, -1, 1.5, 1000 Then errors; 1 and 999 save.

AC-EV-10 [EV-04, A-82] Given Date 10/01, Start 09:00 When Registration closes 10/01 09:30 Then error; 10/01 09:00 or earlier saves.

AC-EV-11 [EV-03] Given a Draft session without Venue When Publish Then blocked "venue missing".

AC-EV-12 [EV-03, GEN-03] Given a Draft session whose venue was deactivated When Publish Then blocked; the venue picker excludes inactive venues.

AC-EV-13 [EV-03, RA-13, A-26] Given a Draft session complete except a current assessment When Publish Then warning; after confirmation Published.

AC-EV-14 [EV-02.3, A-26, A-50] Given an assessment Valid until 31/12 When assigning the venue to a session dated 05/01 next year Then warning; with empty Valid until no warning.

AC-EV-15 [EV-05, A-49] Given a Published session dated tomorrow When Start Then blocked "session date not reached".

AC-EV-16 [EV-05, A-49, A-83] Given a Published session dated today (venue timezone), ratio met When Start Then In progress, Actual start = action time.

AC-EV-17 [EV-05, A-08, A-49] Given a Published session dated 3 days ago When listing sessions Then "overdue" with status Published; Start succeeds.

AC-EV-18 [EV-05, XF-07.1] Given In progress with 1 Confirmed When Complete Then blocked, naming 1 Confirmed booking.

AC-EV-19 [EV-05, XF-07.2] Given In progress, all Confirmed processed, 2 Wait-listed When Complete Then Completed with Actual end; 2 bookings Cancelled "Session completed", short-notice No.

AC-EV-20 [Lifecycle] Given a Draft session When Start or Complete Then blocked.

AC-EV-21 [Lifecycle, XF-01.5] Given In progress When Cancel Then blocked.

AC-EV-22 [Lifecycle] Given Completed or Cancelled When Publish/Start/Complete/Cancel or editing fields Then blocked.

AC-EV-23 [EV-06, XF-01.1, A-01] Given Published with 3 Confirmed, 2 Wait-listed, 1 Cancelled When Cancel with reason "Venue closed" Then Cancelled; 5 open bookings Cancelled with reason "Session cancelled: Venue closed", initiator Provider, short-notice No; the earlier Cancelled unchanged; no promotion.

AC-EV-24 [EV-06.1, XF-01.2] Given Published with an In progress route When Cancel Then blocked; nothing changes.

AC-EV-25 [EV-06, XF-01.2, A-02] Given routes Draft, Optimised, Completed When Cancel succeeds Then Draft and Optimised soft deleted (audit "Session cancelled"), Completed kept.

AC-EV-26 [EV-06.2, A-03] Given a successful Cancel When the suggestion is skipped Then no session email exists.

AC-EV-27 [EV-06, GEN-08] Given a Case manager (Session View only) When Cancel Then "permission denied".

AC-EV-28 [EV-02.2, A-45] Given a Draft session with no booking/route/email/roster entry When deleting Then soft deleted.

AC-EV-29 [EV-02.2, A-45] Given a Published session (or a Draft with 1 session email) When deleting Then blocked, guidance to Cancel.

AC-EV-30 [XF-05.1, A-06] Given Max 10 with 8 Confirmed When reducing to 7 Then blocked naming 8 Confirmed; 8 saves.

AC-EV-31 [XF-05.1, XF-06] Given Max 10, 10 Confirmed, 3 Wait-listed When raising to 12 Then saved; 2 free places shown; no status changes (A-14).

AC-EV-32 [XF-05.2] Given Published with an Optimised route When the venue changes to one without current assessment Then venue warning + RA-13 warning + email suggestion; after saving the route is Draft.

AC-EV-33 [XF-05.2] Given Published with an In progress route When changing Date or Venue Then blocked.

AC-EV-34 [XF-06.4, edge 3] Given Max 10, 9 Confirmed When Max is reduced to 9 concurrently with a new booking (empty waitlist) Then either Max = 9 and the booking is Wait-listed position 1, or Confirmed = 10 and the reduction is blocked; never Confirmed > Max.

AC-EV-35 [Edge 2, XF-01] Given Published When Cancel and a booking happen concurrently Then no Confirmed/Wait-listed booking remains on the Cancelled session.

AC-EV-36 [EV-02.1, A-85] Given In progress When editing Max or Date Then blocked; Description saves.

AC-EV-37 [EV-09, A-44] Given a Published session whose current assessment is deleted/deactivated after Publish When opening it Then the no-current-assessment warning shows.

AC-EV-38 [EV-09, A-71] Given a Case manager with Session View but no assessment View, venue without current assessment When viewing Draft/Published Then the RA-13 warning shows; for Completed no warning.

AC-EV-39 [EV-06, A-84] Given Cancel with a reason of 236 characters Then succeeds with a 255-character booking reason; 237 characters → field error, not cancelled.

AC-EV-40 [EV-03, A-99] Given a Draft session dated yesterday, complete When Publish Then overdue warning; after confirmation Published with "overdue".

AC-EV-41 [Lifecycle, XF-01] Given a Draft without bookings When Cancel Then Cancelled with who/when/reason; email suggestion shown.

AC-EV-42 [XF-05.2] Given Published with an Optimised route When changing Date Then warning + email suggestion + RA-13 check; after saving the route is Draft.

AC-EV-43 [XF-05.2, A-82] Given Date 10/01 Start 09:00, Registration closes 09/01 18:00 When changing Date to 08/01 Then error, not saved.

AC-EV-44 [EV-05, A-49, A-306] Given a venue in Australia/Sydney, session dated 10/01 When Start at 00:30 on 10/01 Sydney time (09/01 UTC) Then succeeds; at 23:30 on 09/01 Sydney time blocked.

AC-EV-45 [§2, A-25] Given a driver who only drives a route of S1 When viewing S2 Then "not found"; S1 visible.

AC-EV-46 [BR-Time, A-98] Given Published Start 09:00 with an Optimised route When Start changes to 10:00 Then warning + email suggestion; route Draft. With an In progress route blocked.

AC-EV-47 [EV-05.1] Given Max 10, 9 Confirmed, 2 Wait-listed When Start Then warning "1 place free, 2 wait-listed not promoted"; after confirmation In progress.

AC-EV-48 [EV-08.1] Given In progress dated yesterday When listing the event's sessions Then "not completed" warning.

AC-EV-49 [XF-05.4, A-150] Given Published whose venue was then deactivated When Start on the day Then succeeds, venue kept.

AC-EV-50 [BR-XF07.4, Q41] Given In progress with Draft, Optimised and Completed routes, all Confirmed processed When Complete Then Completed; Draft and Optimised soft deleted ("Session completed"); Completed kept.

AC-EV-51 [EV-06.2, A-166] Given Cancel permission without Session emails Create When Cancel succeeds Then no email suggestion.

AC-EV-52 [EV-09, A-71] Given a current assessment with empty Valid until, user without assessment View When viewing a Published session Then indicator "current assessment, no expiry", no score/link.

AC-EV-53 [BR-XF07.4, Q41] Given In progress with an In progress route, all Confirmed processed When Complete Then blocked naming the route; nothing changes.

AC-EV-54 [EV-10] Given an event default support item "04_104_0125_6_1" When creating a session Then prefilled; override allowed while Published; blocked while In progress.

AC-EV-55 [EV-11, A-306] Given a venue in Australia/Perth and a session dated 10/01 When Start at 23:30 on 09/01 Sydney time (20:30 Perth) Then blocked; at 00:30 on 10/01 Perth time allowed.

AC-EV-56 [EV-05.2, XF-11.2] Given 8 Confirmed Group clients, ratio 1:4, 1 compliant rostered staff When a coordinator without override permission Starts Then blocked "2 staff required, 1 counting".

AC-EV-57 [EV-05.3, XF-10.1] Given an Under review incident on the session When Complete Then warning listing it; Complete succeeds.

AC-EV-58 [EV-05.2, A-352] Given ratio unmet and a coordinator with Start with ratio override When Start without a reason Then error; with a reason Then In progress, override who/when/reason stored, Administrators receive an in-app notification.

AC-EV-59 [EV-05.2, XF-09.3] Given Confirmed client X with an expired restrictive practice authorisation and client Y without emergency contact When Start Then the warning list names X and Y; Start proceeds (warnings only).

AC-EV-60 [EV-05.3, A-359] Given rostered staff S has a Draft work record When Complete Then warning naming S; Complete succeeds.

AC-EV-61 [EV-11, XF-05.2, XF-05.5] Given a Published session at a Sydney venue (09:00) with an Optimised route When the venue changes to a Perth venue Then the venue-change and time-change warnings are both shown and the route returns to Draft.

AC-EV-62 [EV-05.3, XF-10.1] Given session S In progress with one Under review and one Closed incident, all Confirmed processed When the coordinator Completes S Then the warning lists only the Under review incident and S becomes Completed.

---

## 10. Assumptions
Root: A-01..A-10, A-12, A-14, A-23..A-26, A-38, A-41..A-45, A-49, A-50, A-52, A-66, A-71, A-80..A-87, A-88, A-98, A-99, A-150, A-151, A-166, A-177, A-304, A-305, A-306, A-332, A-350, A-352, A-359. A-36 refined by A-306.

## 11. Open questions
Q6, Q7 (blocking EV-04 link), Q11, Q12, Q13, Q15 (blocking), Q18, Q103, Q28, Q29, Q37, Q41 (Decided-interim), Q130 (ratio override).
