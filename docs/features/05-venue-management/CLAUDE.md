# 05 Venue Management

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-03 | First version from original spec §5 (VN-01..VN-04). D-4/A-24 (Active), XF-03, A-26. VN-02 depends on Q9. |
| R0.1 | 2026-12-03 | Synced with root R1: A-61..A-64; venue delete also blocked by In progress sessions; A-50..A-52; AC-VN-20..21. |
| R1 | 2026-12-03 | Review round 1: Phase 1 / Phase Q9; sync scope (A-142); A-140, A-141, A-143; BR-1 extended; A-71 behaviour; Q35..Q37; AC-VN-22..37. No disagreements. |
| R2 (final) | 2026-12-03 | APPROVED round 2 with final recommendations (A-144 dropped; A-102, A-109, Q40; shared "No current assessment" wording; Phase Q9 markers). |
| R3 | 2026-12-03 | Synced with root R4: A-152 lengths; A-150; A-151; A-153; AC-VN-39..42. |
| R4 | 2026-12-05 | Root R8 addendum: VN-05 venue timezone. |
| R5 | 2026-12-05 | Root R8.1: **whole file translated to English**, addendum merged. VN-05 allowed zones include Australia/Broken_Hill and Australia/Lord_Howe (review #31); AC-VN-44 rephrased to the session's local offset. AC-VN-45 added (timezone change warning). No disagreements. |
| R6 | 2026-12-05 | Root R8.2: AC-VN-45 split into AC-VN-45 (warning and event, T05-9) and AC-VN-46 (route reset, T09-13). |

## 1. Purpose & Scope
**Purpose:** staff maintain the venue catalogue, synchronise with the global catalogue without overwriting local edits, see the current risk assessment of a venue, and set the venue's timezone used for all session time rules.

**Phases**
- **Phase 1:** VN-01, VN-04, VN-05, Active flag (D-4), XF-03 for venues. Global venue link, Catalogue version, Overridden, Last synced exist from phase 1 at their defaults (empty / No).
- **Phase Q9 (pending Q9, blocking):** VN-02, VN-03 (interim requirements and ACs).

**Out of scope:** choosing the catalogue source, scheduled sync (Q9); editing the global catalogue; editing assessments (06); geocoding venues, venue capacity, opening hours; per-field merge and "revert to catalogue" (A-64, Q36).

## 2. Actors & Permissions
| Resource / Feature / Action | Description | Seed |
|---|---|---|
| Venue / Venues / Create, View, Edit | VN-01, VN-05 | Admin; Coordinator C V E; Case manager, Driver: V |
| Venue / Venues / Delete | VN-01 | Admin |
| Venue / Venues / Deactivate | D-4; also reactivate | Admin, Coordinator |
| Venue / Venues / Sync | VN-02 | Admin |
| RiskAssessment / Assessments / View | VN-04 | per 06 |

Scope All. No sensitive fields. Viewable without action permission → "permission denied" (A-52).

## 3. Data fields
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Name | Yes | Text ≤60 | – | GEN-07 | Not unique (A-61) | No |
| Address | Yes (A-62, deviates from spec) | GEN-09 | – | A-39 required fields; lengths A-152 | – | No |
| Timezone | Yes | One of: Australia/Sydney, Australia/Melbourne, Australia/Brisbane, Australia/Adelaide, Australia/Darwin, Australia/Perth, Australia/Hobart, Australia/Broken_Hill, Australia/Lord_Howe | Organisation timezone | A-306 | – | No |
| Global venue link | No | Catalogue venue reference | Empty | Only via import (VN-02) | One non-deleted venue per catalogue venue (A-63) | No |
| Catalogue version | No | Version last copied | Empty | System set | – | No |
| Overridden | Yes | Yes/No | No | System set (VN-03, A-143) | – | No |
| Last synced | No | Datetime | Empty | System set | – | No |
| Active | Yes | Yes/No | Yes | D-4, A-24 (Q20) | – | No |

## 4. Status lifecycle

### 4.1 Active / Deleted
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| Active → Inactive | Deactivate | `Venue / Venues / Deactivate` (Admin, Coordinator) | – | Not selectable for any session assignment/change, no new assessments (BR-1; 06 A-102); existing sessions/assessments kept (A-24, GEN-03); Overridden unchanged; audit |
| Inactive → Active | Reactivate (A-51) | same | Not deleted | Selectable again; audit |
| Active/Inactive → Deleted | Delete | `Venue / Venues / Delete` (Admin) | No **non-deleted** Draft, Published or In progress session uses it (XF-03) | Hidden; Completed/Cancelled sessions keep the name; assessments kept in history with stored name, no longer current, drafts cannot be answered/Published, access via the venue returns "not found" (A-102, A-109, A-153); audit |

Forbidden: Deleted → Active/Inactive; any edit/deactivate/reactivate/sync/delete on a deleted venue → "not found".

### 4.2 Overridden (linked venues only)
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| No → Yes | Edit that really changes Name or Address (A-143) | `Venue / Venues / Edit` | Venue linked | Later syncs skip the venue (VN-03, A-64) |
| Yes → No | Forbidden in v1 (A-64, Q36) | – | – | – |

Not set when: saving without changes; only leading/trailing whitespace; deactivate/reactivate; timezone change. Case changes count as real changes (A-143). Unlinked venues: always No.

## 5. Functional requirements
- **VN-01** Staff create/list/view/edit/delete venues. Inactive venues stay listed, marked Inactive (GEN-03).
- **VN-02** *(Phase Q9)* Import from the global catalogue and sync linked venues; record catalogue version and Last synced.
  - VN-02.1 Import creates a venue with catalogue Name/Address, Overridden No, Timezone = organisation timezone. Invalid catalogue data (Name >60, address missing A-39 fields) → not imported, error (A-140).
  - VN-02.2 Sync of a non-Overridden venue updates Name/Address, version and Last synced. Inactive venues can be synced; Active unchanged.
  - VN-02.3 Catalogue unreachable: venue unchanged, error.
  - VN-02.4 Venue no longer in the catalogue: unchanged, **link kept**, error (A-141, Q35). Invalid data on sync: unchanged, error (A-140).
  - VN-02.5 Sync for one venue or in bulk for all linked non-deleted venues; one failure does not stop others; result reports successes, skipped as Overridden, errors with name and reason (A-142). Manual in v1.
- **VN-03** *(Phase Q9)* A local edit that changes Name/Address of a linked venue sets Overridden = Yes (A-143). Overridden venues are skipped entirely on sync (A-64).
  - VN-03.1 Local edits are never overwritten by sync, even when concurrent.
- **VN-04** The venue shows its current assessment (Glossary; without session context compared with today in the venue timezone — A-26, Q29; A-306; empty Valid until = no expiry — A-50, Q6).
  - VN-04.1 With `RiskAssessment / Assessments / View`: Risk score, Published at, Valid until and a link to the assessment (06). Ties on Published at → later created (A-101).
  - VN-04.2 Without a current assessment: "No current assessment" (shared with 06 AC-RA-26).
  - VN-04.3 Venue View shows only yes/no and Valid until (or "no expiry"); details and link need RiskAssessment View (A-71).
- **VN-05** `[NEW: from A-306]` Each venue has a **Timezone** from the allowed Australian list (§3). Session dates/times, overdue, Start, short-notice reference, check-in/out, incident deadlines and credential/consent validity of sessions at the venue are evaluated in this timezone (07 EV-11). Changing the timezone of a venue used by Draft/Published sessions shows a warning listing them; for Published sessions the change is treated like a Start time change (XF-05.5) for their routes.

## 6. Business rules
- BR-1 Inactive venues cannot be chosen for any session assignment/change (create, assign to an empty Draft, change venue of Draft/Published per XF-05.2) nor to start a new assessment (A-24; 06 A-102). Publishing a Draft with an inactive venue is blocked (XF-05.4, A-150, Q37); sessions Published before deactivation stay.
- BR-1.1 Venue address change (edit or sync): Optimised routes of sessions not Completed/Cancelled using the venue → Draft; In progress routes only warned (XF-05.3, A-151).
- BR-2 Delete blocked while a non-deleted Draft, Published or In progress session uses the venue (XF-03).
- BR-3 Global link, Catalogue version, Last synced, Overridden are system-set.
- BR-4 Audit (GEN-01) for create, edit (incl. timezone), deactivate, reactivate, delete, import, sync (per venue).
- BR-5 Viewable without action permission → "permission denied" (A-52).

## 7. Cross-feature impacts
- **Upstream:** 03 (permissions); global catalogue (Q9).
- **Downstream:** 06 (assessments; A-102, A-109, A-153); 07 (BR-1, RA-13, XF-05.2, XF-05.4, EV-11 timezone); 09 (route destination, XF-05.3, A-151, timezone for Start route); 08, 12, 13, 14, 15, 16 (venue timezone via 07).

## 8. Edge cases & error conditions
- Importing a catalogue venue already linked to a non-deleted venue → refused (A-63).
- Linked venue deleted → the catalogue venue can be imported again.
- Inactive venue sync → allowed.
- Several current assessments → latest Published at; ties → later created (A-101).
- Valid until yesterday → not current; today → current.
- Catalogue Name of 61 characters on import/sync → error, venue unchanged (A-140).
- Delete with only Completed/Cancelled or deleted sessions → allowed.
- Delete concurrent with assigning the venue → only one succeeds.
- Sync concurrent with edit → local edit wins (VN-03.1).
- Timezone changed from Sydney to Brisbane for a venue with a Published session → warning listing the session; Optimised routes back to Draft.

## 9. Acceptance criteria
```
AC-VN-01 [VN-01] Given a coordinator When creating "City Bowl" with a full address Then saved, Active Yes, Overridden No, no link, Timezone = organisation timezone
AC-VN-02 [VN-01, GEN-07, A-62] Given Name 61 characters, or missing postcode, or empty address Then per-field errors; Name 60 with full address saves
AC-VN-03 [VN-01, GEN-08, A-52] Given a Driver When creating/editing a venue Then "permission denied"; listing works
AC-VN-04 [VN-01, GEN-06] Given a soft-deleted venue When accessed, edited, deactivated (sync: Phase Q9) Then "not found"
AC-VN-05 [VN-01, XF-03] Given a venue used by a Published session When the admin deletes Then blocked, naming the session
AC-VN-06 [VN-01, XF-03] Given only a Completed session When deleting Then soft deleted; the session still shows the venue name
AC-VN-07 [BR-1, D-4, A-24, GEN-03] Given an inactive venue When creating a session or assigning it to an empty Draft Then not selectable; direct request refused; existing sessions keep it
AC-VN-08 (Phase Q9) [VN-02.1] Given a valid unlinked catalogue venue V When importing Then a venue with V's Name/Address, link V, version and Last synced
AC-VN-09 (Phase Q9) [VN-02, A-63] Given V linked to a non-deleted venue When importing V again Then refused
AC-VN-10 (Phase Q9) [VN-02.2] Given linked, not Overridden, catalogue Name changed When syncing Then Name, version and Last synced updated
AC-VN-11 (Phase Q9) [VN-02.3] Given the catalogue is unreachable When syncing Then unchanged, error
AC-VN-12 (Phase Q9) [VN-02, GEN-08, A-52] Given a coordinator without Sync When importing/syncing Then "permission denied"
AC-VN-13 (Phase Q9) [VN-03, A-143] Given linked, not Overridden When the coordinator changes the Address Then Overridden Yes
AC-VN-14 (Phase Q9) [VN-03, A-64] Given Overridden, catalogue Address changed When syncing Then Name/Address unchanged; version and Last synced unchanged
AC-VN-15 [VN-03] Given an unlinked venue When editing Name Then Overridden stays No
AC-VN-16 [VN-04.1, A-26, A-101] Given RiskAssessment View and 2 Published, Active, valid assessments (or equal Published at) When viewing the venue Then the latest Published at (tie: later created) with score, Published at, Valid until and a link
AC-VN-17 [VN-04.2, A-26] Given only an assessment valid until yesterday, or inactive/deleted/unpublished When viewing Then "No current assessment"
AC-VN-18 [VN-04.3, A-71] Given Venue View without assessment View; A valid until 2027-06-30, B with empty Valid until, C none When viewing each Then A "current assessment", 2027-06-30; B "current assessment", "no expiry"; C "No current assessment"; no score, Published at, details or link
AC-VN-19 [GEN-04] Given several pages When sorting by Name Then correct
AC-VN-20 [VN-01, XF-03] Given a venue used by an In progress session When deleting Then blocked
AC-VN-21 [VN-04, A-50] Given a Published, Active assessment with empty Valid until Then it is current
AC-VN-22 (Phase Q9) [VN-02.5, A-142] Given A (not Overridden), B (Overridden), C (not in catalogue) When bulk sync Then A updated, B skipped, C error; result 1 success, 1 skipped, 1 error with C's name and reason
AC-VN-23 (Phase Q9) [VN-02.5] Given venue A opened When syncing only A Then only A is synced
AC-VN-24 (Phase Q9) [VN-02.4, A-141] Given V removed from the catalogue When syncing Then unchanged, link kept, error "no longer in catalogue"
AC-VN-25 (Phase Q9) [VN-02.4, A-140] Given catalogue Name changed to 61 characters When syncing Then unchanged, error
AC-VN-26 (Phase Q9) [VN-03, A-143] Given linked not Overridden When saving without change, only whitespace, deactivate then reactivate, or changing only the timezone Then Overridden stays No
AC-VN-27 (Phase Q9) [VN-03.1] Given linked not Overridden When a coordinator edits Name while the admin syncs Then the coordinator's Name is kept, Overridden Yes
AC-VN-28 [BR-1, XF-05.2] Given a Published session with venue X and inactive venue Y When changing to Y Then refused
AC-VN-29 [BR-2, A-45] Given a venue used only by a soft-deleted Draft session When deleting Then succeeds
AC-VN-30 [§2, A-52] Given a coordinator without Delete When deleting Then "permission denied"
AC-VN-31 [§2, A-52] Given a case manager When deactivating Then "permission denied"
AC-VN-32 (Phase Q9) [VN-02, A-63] Given V's linked venue was deleted When importing V Then a new linked venue is created
AC-VN-33 (Phase Q9) [VN-02.2] Given linked inactive not Overridden, catalogue Name changed When syncing Then Name updated, Active stays No
AC-VN-34 [A-51] Given an inactive venue When the coordinator reactivates Then Active Yes, selectable
AC-VN-35 [VN-01, GEN-03] Given an inactive venue When listing Then listed, marked Inactive
AC-VN-36 [VN-04, A-26, A-306] Given an assessment Valid until today in the venue timezone When viewing Then current
AC-VN-37 [BR-4, GEN-01] Given a coordinator deactivated and the admin synced a venue When viewing the audit Then who/when for each action
AC-VN-38 [BR-1, 06 A-102] Given an inactive venue When a risk assessor starts a new assessment Then not selectable / refused
AC-VN-39 [BR-1, A-150] Given a Draft session with X, X deactivated, S2 Published with X before When publishing the Draft Then blocked; S2 stays Published with X
AC-VN-40 [BR-1.1, A-151] Given X used by a Published session with Optimised route R1 and another session with In progress route R2 When editing X's address Then R1 → Draft; R2 stays In progress with a warning
AC-VN-41 [VN-01, A-152] Given postcode 11 or city 101 characters Then error; 10 and 100 save
AC-VN-42 [VN-01, A-153] Given X with a Published assessment and a draft When deleting X Then the Published one stays in history with name X, not current; the draft cannot be answered/Published
AC-VN-43 [VN-05] Given a new venue When Timezone is empty or "Europe/London" Then error; "Australia/Perth", "Australia/Broken_Hill" and "Australia/Lord_Howe" save
AC-VN-44 [VN-05, A-306] Given a venue in Australia/Brisbane and a session dated 06/10 at 09:00 When the session's start instant is computed Then its offset is +10:00 (Brisbane has no daylight saving); for an Australia/Sydney venue the same local time is +11:00
AC-VN-45 [VN-05] Given venue X used by Published session S When X's timezone changes Then a warning names S and a venue-timezone-changed event listing S is published
AC-VN-46 [VN-05, XF-05.5] Given session S at venue X has an Optimised route When the venue-timezone-changed event for X is processed Then the route returns to Draft with results cleared
```

## 10. Assumptions
A-24, A-26, A-39, A-41, A-42, A-45, A-50, A-51, A-52, A-61..A-64, A-71, A-101, A-102, A-109, A-140..A-143, A-150..A-153, A-306. D-4. XF-03, XF-05.2..XF-05.5.

## 11. Open questions
Q6, Q9 (blocking VN-02/03, Phase Q9), Q18 and Q103 (timezones), Q20, Q29, Q30, Q35, Q36, Q37, Q40.
