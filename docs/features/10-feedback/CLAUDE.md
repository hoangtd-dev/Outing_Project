# 10 Feedback

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-03 | First version. Sources: original spec §10 (FB-01..FB-03), root R3 (D-2, A-15, A-17, A-25, A-32, XF-04.3, XF-07.3, seed), files 07 and 08 R0. Proposed A-120..A-125, Q53, Q54. |
| R1 | 2026-12-03 | Review round 1 vs root R4.1: deleted clients per XF-03/A-154; A-123 and A-127 split; BR-06, BR-07 (A-128); ACs AC-FB-16..27; FB-01.4. Q58 proposed (merged into Q14). No disagreements. |
| R2 | 2026-12-03 | Final (APPROVED round 2): A-126 reused for "permission checked at save time"; indicator excludes deleted clients; A-128 split. |
| R-final | 2026-12-03 | Synced with root R5: Q58 merged into Q14. |
| R3 | 2026-12-05 | Root R8 addendum: FB-04 progress notes. |
| R4 | 2026-12-05 | Root R8.1: **whole file translated to English**, addendum merged. Progress-note visibility made consistent with A-312: `Feedback / Feedback / View` **and** `Client / Sensitive data / View` in scope (the earlier "Care information View or" wording removed). Progress notes follow the Edit after Completed rule; Support worker cannot create in v1 (pending Q105); soft delete keeps text for audit. Observation note sensitivity reframed for Australian privacy (Q53). New ACs AC-FB-31..AC-FB-34. No disagreements. |
| R5 | 2026-12-05 | Root R8.2: AC-FB-35 (progress-note view audit end-to-end). |

---

## 1. Purpose & Scope
**Purpose:** record staff ratings of engagement, observations and progress notes (case notes) for each client who attended a session, and let case managers see their clients' feedback history.

**In scope:** FB-01..FB-04; rules after Completed (D-2, A-32); booking constraints (XF-04.3); deleted clients (XF-03, A-154); progress notes as service records (A-312).

**Out of scope**
- Feedback from clients/families, surveys, venue/session ratings.
- Aggregate engagement reporting; attachments; search/filter (Q30).
- Goal tracking against NDIS plans (Q105).

---

## 2. Actors & Permissions
| Resource / Feature / Action | Seed role | Scope |
|---|---|---|
| Feedback / Feedback / Create, View, Edit, Delete | Coordinator: All. Admin: All | All |
| Feedback / Feedback / View | Case manager: Own (non-deleted clients they currently manage, 04 §2) (FB-03, A-25, A-125) | Own |
| Feedback / Feedback / Edit after Completed | Admin (seed). Coordinator only when granted (A-32) | All |

- Driver, Support worker: no feedback permission → "not found" (A-41). Support worker progress-note authoring pending Q105.
- **Sensitive fields:** Observation note is free text that may contain health/behaviour information; interim it needs only `Feedback / View` (A-124, pending Q53). **Progress note** needs `Feedback / View` **and** `Client / Sensitive data / View` in scope; every view is audited (A-307, A-312). Health information is "sensitive information" under the Privacy Act 1988 (Q53, Q17).
- GEN-06/A-41: feedback of clients outside Own → "not found". A-52: viewable without action permission → "permission denied".

---

## 3. Data fields
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Booking | Yes | Reference | – | Attended, not deleted, client not deleted (FB-02, A-154). Not changeable (A-121) | At most 1 non-deleted feedback per booking (A-32) | No |
| Engagement level | Yes (A-120) | Integer on the scale; interim 1..5 (Q3) | – | Within scale | – | No |
| Observation note | No | Text ≤500 | – | GEN-07 | – | See A-124 |
| Progress note | No (pending Q105) | Text ≤4000 | – | GEN-07; versioned on each edit (A-312) | – | **Yes** (A-312) |
| Audit (GEN-01) | Auto | – | – | Edit after Completed stores old → new (A-129) | – | No |

Client, session and session date are derived from the booking.

---

## 4. Status lifecycle
Feedback has no status. Operations depend on the session status **at save time** (A-126) and the booking:

| Operation | Actor | Preconditions | Session In progress | Session Completed | Other session status | Side effects |
|---|---|---|---|---|---|---|
| Create | Coordinator, Admin | Booking Attended, no non-deleted feedback, client not deleted (A-154) | Allowed | Allowed without extra permission (A-122) | Blocked (no Attended booking) | Audit (GEN-01) |
| Edit (incl. progress note) | Coordinator, Admin | Client not deleted | `Feedback / Edit` | `Edit` + `Edit after Completed` (A-32) | – | Audit; progress note: new version kept (A-312); after Completed old → new (A-129) |
| Delete (soft) | Coordinator, Admin | Client not deleted | `Feedback / Delete` | `Delete` + `Edit after Completed` | – | Audit; the progress note text and versions are kept for audit/retention (A-308, A-312) |

**Forbidden:** feedback for Confirmed/Wait-listed/Cancelled/Absent or deleted bookings; a second feedback for the same booking; create/edit/delete for deleted clients (A-154); deleting individual progress-note versions.

---

## 5. Functional requirements
- **FB-01** Staff record feedback for each Attended booking while the session is In progress or Completed (D-2); view/list/edit/delete. Lists filtered by session (A-42), paginated, sortable (GEN-04).
  - **FB-01.1** `[NEW: from A-32]` At most 1 non-deleted feedback per booking; otherwise edit. After soft delete a new one can be created.
  - **FB-01.2** `[NEW: from D-2, A-32]` Edit/delete when the session is Completed requires `Edit after Completed` (plus Edit/Delete). Audit old → new (A-129).
  - **FB-01.3** `[NEW: from A-127]` The session screen (07) shows "N Attended bookings without feedback" (counting also Attended bookings without a progress note, shown as a second number "M without progress note") while In progress or Completed. Only users with `Feedback / View` see it (case managers count Own). Deleted clients not counted (A-154). Informational, **does not block Complete** (A-127, Q54).
  - **FB-01.4** `[NEW: from A-125]` A case manager listing a session's feedback sees only Own clients; nothing about others.
- **FB-02** Only Attended bookings can have feedback.
  - **FB-02.1** `[NEW: from XF-04.3, A-17]` A booking with feedback cannot go Attended → Absent (08 BR-10); delete the feedback first.
  - **FB-02.2** `[NEW: from A-15]` A booking with feedback cannot be deleted (08 BK-11); always guaranteed by status (no separate AC beyond AC-BK-36).
- **FB-03** Case managers see the feedback history of their clients across sessions. Default sort: newest session date first, same date later start time first, no start time last (A-123); re-sortable (GEN-04); paginated. Progress notes appear only with Sensitive data View (A-312).
  - **FB-03.1** `[NEW: from A-125]` Own = **current** case manager (04 §2): after reassignment the new case manager sees the full history, the old one loses access.
  - **FB-03.2** `[NEW: from XF-03, A-154]` Inactive client: history visible, feedback can be created (A-65). Deleted client: not shown in FB-03; still shown read-only with the stored name in the session's feedback list; no create/edit/delete.
- **FB-04** `[NEW: from A-312]` **Progress note** (case note): factual record of the support provided, participation and progress towards goals, and any concerns.
  - **FB-04.1** Every save of a changed progress note creates a version (who, when, previous text kept); versions are visible to users who may view the progress note. Soft delete of the feedback keeps the progress note and its versions for audit and retention (A-308), hidden from lists.
  - **FB-04.2** Viewing requires `Feedback / View` and `Client / Sensitive data / View` in scope; each view is audited (A-307).
  - **FB-04.3** A progress note never replaces an incident record: the feedback form offers "Report an incident" which opens 14 with session, booking and client pre-filled.

---

## 6. Business rules
- **BR-01** (A-32) Feedback only for Attended bookings while the session is In progress/Completed.
- **BR-02** (A-122) Creating after Completed needs no extra permission; edit/delete does.
- **BR-03** (A-120) Engagement level required, interim scale 1..5 (Q3).
- **BR-04** Delete = soft delete (GEN-02), audited.
- **BR-05** Two staff creating feedback for the same booking concurrently → only 1 created.
- **BR-06** `[NEW: from A-128]` Mark absent (08) and create feedback on the same booking are mutually exclusive; never a non-deleted feedback on a non-Attended booking.
- **BR-07** `[NEW: from A-126]` Edit after Completed is checked against the session status **at save time**.
- **BR-08** `[NEW: from A-308]` Feedback and progress notes are retained at least 7 years (Q17, Q106).

---

## 7. Cross-feature impacts
**Upstream:** 08 (Attended bookings, Mark absent exclusion), 07 (session status), 04 (case manager, deletion A-154), 03 (permissions), 13 (shared view-audit component).
**Downstream:** 07 (FB-01.3 indicator; Q54 might change XF-07.1), 08 (XF-04.3, A-15, BR-06), 14 (FB-04.3 entry point), 16 (EX-07 migration includes feedback and progress notes).

---

## 8. Edge cases & error conditions
1. Attended → Absent (no feedback) → Attended again → feedback normal.
2. Deleted feedback does not block Attended → Absent.
3. Two staff create feedback concurrently → 1 succeeds.
4. Engagement 0, 6, 2.5, empty → validation error.
5. Observation note 501 characters → error; progress note 4001 → error.
6. Case manager reassigned → loses access immediately.
7. Cancelled session → no Attended bookings → no feedback.
8. Mark absent concurrently with create feedback → 1 succeeds (BR-06).
9. Form opened In progress, saved after Complete → Edit after Completed checked at save (BR-07).
10. Client deleted after Completed → read-only in the session list, not in FB-03.
11. Progress note edited after Completed by a coordinator without Edit after Completed → "permission denied".

---

## 9. Acceptance criteria
AC-FB-01 [FB-01, FB-02] Given session In progress, Attended booking When a coordinator records Engagement 4 and a note of 500 characters Then saved with audit.

AC-FB-02 [FB-02] Given a Confirmed, Absent, Wait-listed or Cancelled booking When recording feedback Then blocked.

AC-FB-03 [D-2, A-122] Given session Completed, Attended booking without feedback When a coordinator without Edit after Completed records feedback Then saved.

AC-FB-04 [FB-01.2, A-32, A-129] Given session Completed with Engagement 3 When a coordinator without Edit after Completed edits or deletes Then "permission denied"; the admin changes it to 4 and the audit shows 3 → 4.

AC-FB-05 [FB-01] Given session In progress with feedback When the coordinator edits the engagement level Then saved.

AC-FB-06 [FB-01.1, A-32] Given a booking with feedback When creating a second Then blocked; after deleting the first, creation succeeds.

AC-FB-07 [BR-05, concurrency] Given an Attended booking without feedback When two staff create feedback concurrently Then only 1 exists.

AC-FB-08 [GEN-07, A-120] Given Engagement empty, 0, 6 or 2.5, or note 501 characters Then field errors; 1 and 5 valid.

AC-FB-09 [FB-02.1, XF-04.3] Given Attended with feedback, session In progress When Mark absent Then blocked; after deleting the feedback it succeeds.

AC-FB-10 [FB-03, A-123] Given case manager A's client X with feedback on 3 sessions When viewing X's history Then 3 entries, newest session first.

AC-FB-11 [FB-03, A-41] Given client Y of case manager B When A opens Y's feedback Then "not found".

AC-FB-12 [FB-03.1, A-125] Given X reassigned from A to B When A and B open X's history Then A "not found"; B sees everything.

AC-FB-13 [A-52] Given a case manager viewing own client's feedback When creating, editing or deleting Then "permission denied".

AC-FB-14 [GEN-06] Given soft-deleted feedback When accessed directly Then "not found".

AC-FB-15 [FB-03.2, GEN-03] Given client X deactivated When the case manager views the history Then complete.

AC-FB-16 [FB-03.2, A-154] Given X with feedback, session Completed, X deleted When the case manager opens FB-03 Then X and X's feedback are absent.

AC-FB-17 [FB-03.2, A-154] Given AC-FB-16 When the coordinator opens the session's feedback list Then X's feedback shows with the stored name, without edit/delete.

AC-FB-18 [FB-03.2, A-154] Given deleted client X with an Attended booking without feedback and another feedback When the admin creates, edits or deletes Then all blocked.

AC-FB-19 [FB-01.3, A-127] Given 5 Attended bookings, 2 with feedback When the coordinator views the session Then "3 without feedback"; users without Feedback View see nothing; if 1 of the 3 belongs to a deleted client Then "2".

AC-FB-20 [FB-01.3, XF-07.1] Given all Confirmed processed and 3 Attended without feedback When Complete Then Completed.

AC-FB-21 [BR-06] Given Attended without feedback When Mark absent and create feedback run concurrently Then exactly one succeeds.

AC-FB-22 [BR-07, A-126] Given a form opened while In progress by a coordinator without Edit after Completed When the session is Completed and the coordinator saves Then "permission denied".

AC-FB-23 [FB-03.2, A-65] Given an inactive client, Attended booking, session In progress When creating feedback Then saved.

AC-FB-24 [A-41] Given only Driver or Support worker When accessing feedback Then "not found".

AC-FB-25 [FB-01, GEN-04] Given 25 feedback entries When listing Then paginated and sortable.

AC-FB-26 [FB-01.2, A-32] Given session Completed When the admin deletes feedback Then soft deleted, audit stores who/when and the deleted values.

AC-FB-27 [FB-01.4, A-125] Given feedback for X (A's) and Y (not A's) When A lists the session's feedback Then only X's.

AC-FB-28 [FB-04] Given an Attended booking When saving a progress note of 4001 characters Then error; 4000 saves.

AC-FB-29 [FB-04.1] Given a progress note edited twice Then 3 versions are visible to authorised users.

AC-FB-30 [FB-04.2, A-307] Given Feedback View without Sensitive data View Then the progress note is hidden; with both it shows and the view is audited.

AC-FB-31 [FB-04.1, FB-01.2] Given session Completed When a coordinator without Edit after Completed edits a progress note Then "permission denied"; the admin edits it and a new version is stored.

AC-FB-32 [FB-04.1, BR-04] Given feedback with a progress note When soft deleted Then the feedback is "not found" in lists and direct access, and the progress note text and versions remain in the audit store.

AC-FB-33 [FB-04.3] Given a coordinator on the feedback form When choosing "Report an incident" Then an incident Draft opens with session, booking and client pre-filled.

AC-FB-35 [FB-04.2, A-307, 13 CC-09] Given a coordinator opens a progress note of booking B When the outing-service view-audit store is read Then it holds an entry (coordinator, time, B's feedback, context "progress note").

AC-FB-34 [FB-01.3] Given 3 Attended bookings with feedback, 1 of them without progress note When viewing the session Then "0 without feedback, 1 without progress note".

---

## 10. Assumptions
Root: A-15, A-17, A-25, A-32, A-41, A-42, A-52, A-65, A-120..A-129, A-154, A-307, A-308, A-312.

## 11. Open questions
Q3, Q14 (incl. merged Q58), Q15 (blocking), Q53 (observation/progress notes as health information under the Privacy Act 1988; sent with Q17/Q33), Q54, Q105 (progress notes: authors incl. Support worker, mandatory, structure).
