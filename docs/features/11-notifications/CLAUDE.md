# 11 Notifications

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-03 | First version. Sources: original spec §11 (NT-01..NT-07), root R3 (XF-01.3, XF-01.4, XF-02.2, XF-02.5, XF-03, A-03, A-04, A-22, A-33..A-35, A-45..A-47), file 07 R0. Proposed A-130..A-138, Q55..Q57. |
| R1 | 2026-12-03 | Review round 1: A-168 last content editor; soft delete in every status (A-137, Q56); A-162 split out; suggestion wording aligned with 07 (A-166); Retry rules (A-139, A-164); approval bound to the viewed version (A-165); A-160; A-161; ACs AC-NT-24..43; Q59, Q60. No disagreements. |
| R2 | 2026-12-03 | Final (APPROVED round 2): Unknown not resent automatically (AC-NT-44); per-attempt history, Sent at = latest Delivered (A-136); Approver seed Email groups View (A-161); time-change suggestion trigger; AC-NT-45; BR-06/Q56 consequence. No disagreements. |
| R3 | 2026-12-05 | Root R8.2: **whole file translated to English**. A-162 reminder extended to care information, progress notes and incident details (13 BR-CC-3). Proposals already accepted by root (A-33, A-161 seed, Q23, Q55) recorded as references only. Session email time-change trigger now references XF-05.5. No business changes otherwise. |

---

## 1. Purpose & Scope
**Purpose:** manage email templates, email groups (sets of staff users) and session emails flowing Draft → Approved → Sent/Failed.

**In scope:** NT-01..NT-07; compose suggestion after session cancel/date-venue-time change (A-03); inactive recipients (XF-02.5); retry (A-34, A-139).

**Out of scope**
- Emails to clients/emergency contacts (Q8) and ad-hoc recipients outside groups (Q12).
- Merge fields/placeholders (A-35); automatic emails (reminders, booking confirmations, promotion).
- Bounce/open tracking after the provider accepts (A-138, Q57).
- Approval "reject/return" (not in spec); unapproved emails stay Draft.
- Sender/reply-to (system configuration); HTML (A-163, Q59); scheduling, attachments; search/filter (Q30).

---

## 2. Actors & Permissions
| Resource / Feature / Action | Seed role | Scope |
|---|---|---|
| Notification / Email templates / Create, View, Edit, Delete | Admin: all. Coordinator: View | All |
| Notification / Email groups / Create, View, Edit, Delete, Manage members | Admin: all. Coordinator: View (A-161) | All |
| Notification / Session emails / Create, View, Edit, Delete | Coordinator. Admin: View | All |
| Notification / Session emails / Approve | Coordinator (no separate Approver role, A-369); approver ≠ creator and ≠ Last content editor (NT-05.1) | All |
| Notification / Session emails / Send, Retry | Coordinator | All |

- **What the approver sees (A-161):** with the seeded `Email groups / View`, the approver sees Subject, Body, selected group names, current members (name + email) and, after sending, the recipient snapshot. No permission exception: without `Email groups / View` members are not visible.
- **Sensitive fields:** none of the client. Subject/Body are free text; the system does not inspect them (A-162). The compose form reminds the author not to include client personal data, emergency contacts, **care information, progress notes or incident details** (A-162, 13 BR-CC-3, Q60).
- GEN-06/A-41 and A-52 apply.

---

## 3. Data fields

### 3.1 Email template
Email templates have **no** Active flag (GEN-03 "template" means risk template).

| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Name | Yes | Text ≤100 | – | Non-empty after trim | Non-deleted templates, case-insensitive (A-130) | No |
| Layout | Yes (A-130, A-160) | Long text, plain text (A-163) | – | Non-empty after trim | – | No |
| Audit | Auto | – | – | – | – | No |

### 3.2 Email group
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Name | Yes | Text ≤50 | – | Non-empty after trim | Non-deleted groups, case-insensitive (A-131) | No |
| Description | No | Text ≤254 | – | – | – | No |
| Members | No (groups may be empty, A-131) | Staff users | – | Only Active, non-deleted users added (XF-02.2) | Each user at most once per group (NT-03) | No |
| Audit | Auto | – | – | – | – | No |

### 3.3 Session email
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Session | Yes | Reference | Context session | Not deleted, any status (A-132); not changeable | – | No |
| Template | No | Reference | – | Non-deleted templates only (A-47); choosing copies Layout into Body (A-133) | – | No |
| Subject | Yes (A-160) | Text ≤100 | – | Non-empty after trim | – | No |
| Body | Yes (A-160) | Long text, plain text (A-163) | Template Layout if chosen | Non-empty after trim | – | No |
| Recipients | Yes | ≥1 email group | – | Non-deleted groups; no duplicate group | – | No |
| Status | Auto | Draft / Approved / Sent / Failed | Draft | §4 | – | No |
| Approved by / at | Auto on Approve | – | – | – | – | No |
| Last content editor | Auto | Staff user | Creator | Last person who changed Subject/Body/Recipients/Template (A-168); not the audit "last changed by" | – | No |
| Sent at | Auto when Sent | Datetime | – | – | – | No |
| Recipient snapshot | Auto on Send | Per recipient: user, current result (Delivered / Failed / Unknown / Skipped) and **history of each attempt** (email used, time, result, failure reason) (A-34, A-135, A-139, A-164) | – | – | – | No |
| Audit | Auto | – | – | – | – | No |

---

## 4. Status lifecycle (Session email)
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| (new) → Draft | Save | Coordinator | Session not deleted; Subject, Body, ≥1 group (A-03, A-160) | Last content editor = creator |
| Draft → Draft | Edit | Coordinator | Not sending (A-165) | Last content editor updated |
| Draft → Approved | Approve (NT-05) | Coordinator with Approve (A-369) | Approver ≠ creator and ≠ Last content editor (A-33, A-134, A-168); content unchanged since the approver opened it (A-165) | Approved by/at |
| Approved → Draft | Edit content/recipients/template (A-33) | Coordinator | Not sending | Approved by/at cleared; Last content editor updated; re-approval needed |
| Approved → Sent | Send (NT-06) | Coordinator | ≥1 valid recipient (A-22); Cancelled session → warning, may proceed (A-04) | Snapshot (A-34); Sent at |
| Approved → Failed | Send with ≥1 Failed or Unknown recipient (A-34, A-164) | System | – | Per-recipient results stored |
| Failed → Sent | Retry leaving no Failed/Unknown (A-139) | Coordinator | Cancelled session → warning (A-04) | Sent at = latest Delivered time (A-136) |
| Failed → Failed | Retry with failures remaining | Coordinator | as above | Results updated |
| Any → (soft deleted) | Delete (NT-07) | Coordinator | Not sending (A-165) | Audit who/when (A-137) |

**Forbidden:** Draft → Sent/Failed (approval required); editing Sent or Failed emails (A-136); Sent is terminal apart from soft delete; approval by the creator or Last content editor, no override in v1; edit/delete while Send/Retry is running (A-165).

---

## 5. Functional requirements
- **NT-01** Admins create/view/list/edit/delete email templates. Delete allowed; existing emails keep their content (A-47, XF-03).
- **NT-02** Admins create/view/list/edit/delete email groups.
  - **NT-02.1** `[NEW: from A-46]` Group delete blocked while it is a recipient of a **non-deleted** Draft/Approved/Failed session email; the message states the number and lists the emails with their sessions. Sent emails keep showing the group name.
- **NT-03** Add/remove users in a group; each user once per group.
  - **NT-03.1** `[NEW: from XF-02.2, A-167]` Only Active, non-deleted users can be added. Members later deactivated/deleted stay visible with an "inactive"/"deleted" flag (deliberate exception to GEN-02, A-167), are skipped on send (A-22), and can be removed by an admin.
- **NT-04** Coordinators compose a session email: session, optional template, Subject/Body, ≥1 group. Email lists filtered by session (A-42).
  - **NT-04.1** `[NEW: from XF-01.3, A-03, A-166]` After a session cancel (07 EV-06.2), a date/venue change of a Published session (XF-05.2) or a time change (XF-05.5, A-98), the system **suggests** composing an email. Accepting opens the form with the session pre-filled; a record is saved only when ≥1 group is chosen and saved. Skipping or closing creates nothing. Users without `Session emails / Create` see no suggestion (A-166).
  - **NT-04.2** `[NEW: from A-133]` Choosing a template copies Layout into Body (Subject empty). Later template changes do not affect created emails. No merge fields (A-35).
  - **NT-04.3** `[NEW R3: from A-162, 13 BR-CC-3]` The compose form shows a reminder not to include client personal data, emergency contacts, care information, progress notes or incident details; the content is not inspected.
- **NT-05** Emails must be Approved before sending; approver and time recorded. Editing an Approved email returns it to Draft.
  - **NT-05.1** `[NEW: from A-134, A-168]` Approver ≠ creator and ≠ Last content editor; the block message states the reason ("you created this email" / "you made the last content change"). Since approvers are coordinators (A-369), a second coordinator must approve; if every user with Approve is the creator or last editor the email cannot be approved; no override in v1 (Q55).
  - **NT-05.2** `[NEW: from A-165]` Approval applies only to the content version the approver saw; if changed after opening, Approve is blocked and a re-review is required.
- **NT-06** An Approved email is sent to all valid members of the chosen groups; Sent at recorded, or Failed.
  - **NT-06.1** `[NEW: from A-34, A-135]` Recipient snapshot at Send: union of group members, duplicates removed, inactive/deleted excluded; sent to the staff user's email.
  - **NT-06.2** `[NEW: from A-22]` Empty snapshot → Send blocked, email stays Approved.
  - **NT-06.3** `[NEW: from A-34, A-139, A-164]` Per-recipient results: Delivered (accepted by the provider, A-138), Failed (explicitly rejected), Unknown (timeout/unclear), Skipped (skipped on Retry). Any Failed/Unknown → email Failed.
  - **NT-06.4** `[NEW: from A-139]` Retry:
    - Only Failed recipients are resent; Delivered are never resent.
    - Unknown recipients are **not** resent automatically; the coordinator selects them individually with a "possible duplicate" warning (A-164). If only Unknown remain and none are selected, the email stays Failed (accepted for v1, Q23).
    - Each attempt is added to the recipient's history; Sent at = latest Delivered time (A-136).
    - Failed recipients now inactive/deleted → Skipped, not sent.
    - Sent to the user's **current** email; the snapshot records the email used per attempt.
    - After Retry with no Failed/Unknown left (even if the rest are Skipped) → Sent.
    - Cancelled session → warning as NT-06.5.
  - **NT-06.5** `[NEW: from A-04]` Cancelled session: Send/Retry allowed with a session-status warning.
  - **NT-06.6** `[NEW: from A-165]` Send/Retry on the same email are mutually exclusive and exclusive with Edit/Delete; while sending, edit/delete is blocked; no recipient receives duplicates due to concurrency.
- **NT-07** Staff view/list/delete session emails and their recipient groups (incl. snapshot and per-recipient results). Delete = soft delete in **every status** (spec NT-07, A-137); history kept for audit (GEN-02). Risk: Q56.

---

## 6. Business rules
- **BR-01** (A-45) A session with a non-deleted session email cannot be deleted (07).
- **BR-02** (A-33) Approval covers content and group list; later group membership changes need no re-approval (snapshot at Send, A-34).
- **BR-03** (A-138) Delivered = accepted by the provider; later bounces not tracked.
- **BR-04** (XF-02.5) An approver deactivated after approving: the email stays Approved.
- **BR-05** Audit every Approve/Send/Retry/Delete (GEN-01).
- **BR-06** (A-45, A-132) A Draft session with a non-deleted session email cannot be deleted, only cancelled, unless the email is deleted first (A-137). Because Sent emails can be deleted, deleting one unblocks deleting the Draft session (A-45); risk in Q56.
- **BR-07** (A-137) A permanently Failed email (bad address) may be deleted; recreating it can cause duplicates for those who already received it (Q23).

---

## 7. Cross-feature impacts
**Upstream:** 07 (session status for A-04 warnings, compose suggestion XF-01.3/XF-05.2/XF-05.5, delete-session block A-45); 03 (staff users Active/inactive, current email, Approve permission); 13 (BR-CC-3 reminder wording).
**Downstream:** 07 (EV-06.2 uses NT-04.1, A-166); 08 (no automatic booking notifications, Q8).

---

## 8. Edge cases & error conditions
1. Deleting a group selected by a Draft email → blocked (NT-02.1).
2. Template deleted after being chosen → the email keeps its Body.
3. A user in 2 selected groups → receives 1 email.
4. All members inactive → Send blocked (NT-06.2).
5. Session cancelled after Approve → Send with warning.
6. A coordinator with Approve approving own or last-edited email → blocked.
7. Adding an existing member → duplicate blocked.
8. Group Name 51, Subject 101, Description 255 characters, Subject only spaces → errors.
9. Two coordinators Send/Retry concurrently → one sending only.
10. Coordinator A opens to approve, coordinator B edits, A approves → blocked (NT-05.2).
11. Timeout result → Unknown, not retried automatically.
12. Recipient changes email between Send and Retry → Retry uses the new email.

---

## 9. Acceptance criteria
AC-NT-01 [NT-01, A-160] Given an admin When creating a template with Name 100 characters and a Layout Then saved; Name 101 or empty/whitespace Layout → error.

AC-NT-02 [NT-01, A-130] Given template "Cancel notice" When creating "cancel notice" Then duplicate error; allowed if the old one was deleted.

AC-NT-03 [NT-01, A-47] Given a Draft created from template T When the admin deletes T Then the email keeps its Body; T no longer selectable.

AC-NT-04 [NT-02, A-131] Given an admin When creating a group with Name 50 and Description 254 characters Then saved; 51/255 → error.

AC-NT-05 [NT-02.1, A-46] Given group G is a recipient of 2 non-deleted Draft emails (and 1 deleted Draft) When deleting G Then blocked, listing the 2 emails with sessions.

AC-NT-06 [NT-02.1] Given G is a recipient only of Sent emails When deleting G Then soft deleted; Sent emails still show G's name.

AC-NT-07 [NT-03] Given U is in G When adding U again Then duplicate blocked.

AC-NT-08 [NT-03.1, XF-02.2] Given an inactive user When adding to a group Then not selectable; direct request blocked.

AC-NT-09 [NT-04, A-03, A-160] Given composing When saving without a group, with empty/whitespace Subject, or Subject 101 characters Then field errors, not saved.

AC-NT-10 [NT-04.1, A-03] Given the suggestion after a session cancel When skipped, or accepted then closed without saving Then no email exists; accepting opens the form with the session pre-filled.

AC-NT-11 [NT-04.2, A-133] Given a template with Layout L When chosen Then Body = L, Subject empty; later template edits do not change the Body.

AC-NT-12 [NT-05.1, A-134] Given a Draft created by coordinator C who also has Approve When C approves Then blocked "you created this email"; another approver approves → Approved with approver/time.

AC-NT-13 [NT-05, A-33] Given an Approved email When the coordinator edits the Subject Then Draft, Approved by/at cleared.

AC-NT-14 [NT-05] Given a Draft When Send Then blocked, approval required.

AC-NT-15 [NT-06, NT-06.1, A-135] Given G1 {U1, U2}, G2 {U2, U3}, U3 inactive When Send succeeds Then exactly 1 email each to U1 and U2; snapshot 2 Delivered; Sent with Sent at.

AC-NT-16 [NT-06.2, A-22] Given all members inactive or empty groups When Send Then blocked, email stays Approved.

AC-NT-17 [NT-06.3, NT-06.4, A-34] Given 3 recipients, 1 Failed When Send Then Failed with reason; Retry sends only to that recipient; success → Sent.

AC-NT-18 [NT-06.5, A-04] Given Approved, session Cancelled When Send Then session-status warning; after confirmation sent.

AC-NT-19 [NT-06.6] Given Failed When two coordinators Retry concurrently Then one sending only, no duplicates.

AC-NT-20 [NT-07, A-136, A-137] Given Sent or Failed When editing Then blocked; deleting soft deletes, access returns "not found", audit who/when.

AC-NT-21 [NT-07, GEN-06] Given a soft-deleted email When accessed directly Then "not found".

AC-NT-22 [GEN-08, A-52] Given a custom role with only Session emails View and Approve When Send or edit Then "permission denied".

AC-NT-23 [BR-01, A-45] Given a Draft session with 1 Draft session email When deleting the session Then blocked (07).

AC-NT-24 [NT-05.1, A-168] Given A created, approved, then B edited the Body (back to Draft) When B, then A, then C approve Then B blocked ("last content change"), A blocked ("created"), C succeeds.

AC-NT-25 [NT-04.1, XF-05.2, A-166] Given a Published session When a coordinator with Session emails Create changes the Date Then suggestion shown; without Create no suggestion.

AC-NT-26 [NT-06.4, A-139] Given Failed, failed recipient U1 now deactivated and U2 Active When Retry and U2 Delivered Then U1 Skipped, email Sent.

AC-NT-27 [NT-06.4, A-139] Given failed recipient U2 changed email a@x → b@x When Retry Then sent to b@x; the snapshot records the email per attempt.

AC-NT-28 [NT-06.3, A-164] Given U3's result timed out When viewing and Retry Then U3 Unknown, email Failed; Retry excludes U3 unless selected with the duplicate warning.

AC-NT-29 [NT-05.2, A-165] Given an approver opened version 1 When the coordinator edits the Subject and the approver approves Then blocked, re-review required.

AC-NT-30 [NT-06.6, A-165] Given Approved When A sends and B concurrently edits or deletes Then only one succeeds; nothing is sent with content different from the approved version.

AC-NT-31 [NT-06.6, A-165] Given Send/Retry in progress When editing or deleting Then blocked.

AC-NT-32 [NT-03] Given U in G When the admin removes U Then later sends do not reach U via G.

AC-NT-33 [NT-07] Given a Sent email with 3 recipients When a coordinator or approver views it Then Subject, Body, group names and snapshot (user, email, result, time, failure reason) shown.

AC-NT-34 [NT-07] Given a Draft When deleted Then soft deleted; gone from the session's email list.

AC-NT-35 [GEN-08, A-52] Given a Coordinator (templates/groups View only) When editing or deleting a template or group Then "permission denied".

AC-NT-36 [GEN-08, A-52] Given a Coordinator without Approve When approving Then "permission denied".

AC-NT-37 [GEN-06] Given a soft-deleted template or group When accessed directly Then "not found".

AC-NT-38 [A-161] Given a coordinator other than the creator (seed Email groups View) When opening a Draft to approve Then group names, members and emails visible; a custom user with Approve but without Email groups View cannot see members (group access "not found").

AC-NT-39 [A-131] Given group "Drivers" When creating "DRIVERS" Then duplicate error.

AC-NT-40 [NT-04] Given composing When selecting the same group twice Then duplicate blocked.

AC-NT-41 [NT-06.6] Given Approved When two coordinators Send concurrently Then one sending, each recipient receives exactly 1 email.

AC-NT-42 [NT-06.4] Given Failed and the failing recipient still fails When Retry Then still Failed, attempts and reason updated.

AC-NT-43 [NT-03.1, A-167] Given member U of G was deleted When the admin views G Then U shows flagged "deleted" and can be removed.

AC-NT-44 [NT-06.4, A-164] Given Failed with only one Unknown recipient left When Retry without selecting it Then nothing is sent, still Failed.

AC-NT-45 [NT-06.5, A-04] Given Failed, session Cancelled When Retry Then warning; after confirmation Retry runs.

AC-NT-46 [NT-04.3, A-162] Given a coordinator opens the compose form Then the reminder names client personal data, emergency contacts, care information, progress notes and incident details; saving a Body containing any text is not blocked.

---

## 10. Assumptions
Root: A-03, A-04, A-22, A-33, A-34, A-35, A-41, A-42, A-45, A-46, A-47, A-52, A-98, A-130..A-139, A-160..A-168.

## 11. Open questions
Q8, Q12, Q22, Q23, Q55, Q56, Q57, Q59, Q60.
