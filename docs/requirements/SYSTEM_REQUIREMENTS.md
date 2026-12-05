# OutingCo: System Requirements (consolidated document)

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version. Consolidated from the original spec v1.0, root `CLAUDE.md` (R5.1), feature files 03–11 and `03-user-access/AUTH_PLAN.md`. Replaces `OVERVIEW_REVIEW.md` (conventions still in force moved to §11). Local login returns tokens directly; no email confirmation code step. No business rule changes. |
| R1 | 2026-12-05 | Fixes from tasks-review R1. **#8** Source is root `CLAUDE.md` R6.1: root registered A-200..A-218 (except A-207) and Q80..Q91 from AUTH_PLAN, XF-02.1/XF-02.7 updated per Q80; §2 "from the next request" changed to match §6.3 (immediate at identity-service, at most T + X at other services). **#9** §4.1 fixed the Booking lifecycle (only Wait-listed → Confirmed on promote; added Confirmed → Absent, soft delete of Confirmed/Wait-listed per BK-11) and Route (added Draft → In progress per A-114, soft delete Draft/Optimised). **#10** §7 dropped self-assigned IDs NF-06..NF-09: the first two rows use the source IDs AUTH_PLAN NFR-06/NFR-07, the last two are marked "summary, not a new requirement". **#18** §2 seed summary: Coordinator gains Client View (All) and Sensitive View (All); Admin explicitly has no Attendance permission. §8 adds dependency 07 → 05, 06; removed "can be done after the core" for TR-03 (not in root), keeping only the VN-02 phase split per Q9. |
| R2 | 2026-12-05 | Per root R6.2: the parts of original spec v1.0 not recorded elsewhere merged into "Appendix: original spec excerpt" (field lengths, original requirement wording, original lifecycle, original Q1..Q10). Priority: this document (incl. appendix) > interim decisions/XF > feature files. Removed the path to the separate original spec file. No business rule changes. |
| R3 | 2026-12-05 | Translated to English. No business rule changes. |
| R4 | 2026-12-05 | Root R8: NDIS / Australian disability-provider revision. Scope: payroll and NDIS claiming/invoicing out of scope (done by ShiftCare and similar); the app captures complete data and exports it. New features 12–16 and summary §12. Business changes: short-notice (A-300), view audit (A-307), venue timezone (A-306), retention (A-308). |
| R5 | 2026-12-05 | Root R8.1: §1, §2, §4, §4.1, §5.1, §5.2, §7, §8, §9 updated in place for R8 (out-of-scope view-audit line removed, venue timezone, new roles, new lifecycles, 12–16 dependencies and delivery order, Q104/Q106/Q120/Q125 in key questions). §12 updated (absence category, restrictive practice uses, transport consent setting). |
| R6 | 2026-12-05 | Root R8.2: 03 tasks, 11 translated; under-18 client warning (A-368); restrictive practice uses recordable from a Picked up stop (A-314); redacted single-client export (A-335); excluded-stop optimisation rule (A-318). No other changes. |

> This document is **requirements only**: no DB schema, API, framework or UI component. On conflict: this document (incl. Appendix: original spec excerpt) > root `CLAUDE.md` (interim decisions §6, XF) > feature files. §1–§11 are a summary: if the summary differs from root/feature files, the detail in root/feature files is correct; the appendix keeps the wording and lengths of original spec v1.0. Full tables and the A-xx/Q-xx registers live in root `CLAUDE.md`.

---

## 1. System goals and scope
**Goal:** an internal web app for OutingCo staff to: manage staff users/roles/permissions; register clients and case managers; manage venues and risk assessments; schedule events/sessions; take bookings (waitlist, cancel); record attendance and feedback; plan pick-up routes; write, approve and send session emails to email groups.

**In scope (v1):**
- 03 User & access: staff users, Local/Microsoft login accounts, roles, permissions, login sessions.
- 04 Client: client profiles, sensitive data, service prices.
- 05 Venue: local venues, link and sync with the global catalogue (VN-02 may be split into a later phase, pending Q9).
- 06 Risk assessment: versioned templates, assessments, risk score (interim formula A-100), current assessment.
- 07 Event/session: session lifecycle, cancel/complete cascade.
- 08 Booking/attendance: capacity, waitlist (manual promote), cancel, short-notice, check-in/out, absent.
- 09 Route: routes/stops, optimise via an external routing service, pick-up/skip.
- 10 Feedback: engagement level, observation, per-client history.
- 11 Notification: email templates, email groups, session email Draft → Approved → Sent/Failed.
- 12 Worker screening & credentials; 13 Client care information & consents; 14 Incident management; 15 Staffing, ratios, vehicles & work records; 16 Data exports (R4, §12).
- Context (R4): Australian disability provider delivering NDIS supports; staff under the SCHADS Award (MA000100). Session times use the venue's Australian timezone (A-306).

**Out of scope (v1):**
- Client login, self sign-up, public registration page (only a registration token is generated, A-09, A-80).
- Payment/invoicing (Q10); notifications to clients/emergency contacts (Q8).
- (R4) Payroll, award interpretation (SCHADS MA000100), NDIS claim generation, PRODA/myplace/portal integration, submission to the NDIS Commission: handled by external systems; the app only records data and exports it (§12).
- Password policy, password reset/change, lockout after wrong passwords, MFA, rate limiting, SSO auto-provisioning (Q24, Q81, A-40).
- Physical deletion / de-identification (pending Q17, Q106; retention ≥7 years A-308).
- General search/filter on lists (Q30); an audit-viewing screen (Q88) — views of sensitive data **are** audited and exportable (A-307).
- Drop-off routes (A-31); merge fields in email templates (A-35); HTML email (A-163).

---

## 2. Actors, roles and permissions
- **Staff users** are the only users who log in. **Clients are not users**, only data.
- Roles and permissions are **configurable**. A permission has the form `Resource / Feature / Action`; the list is system-defined (UM-07). Effective permissions = union of all assigned roles (UM-10); changes take effect immediately at identity-service and at most after T + X at other services, X defaults to 10 minutes (XF-02.7, A-205, A-215; details in §6.3).
- Own/All record scope is an interim assumption (A-25, **pending Q15, blocking**).

| Default role | Main responsibility | Seed summary |
|---|---|---|
| Administrator | Users, login accounts, roles/permissions, service prices, email templates, email groups | Full User/Role/Client/Price/Venue/Feedback/Email template/Email group; View RiskTemplate, RiskAssessment, Event, Session, Booking, Route, Session email; **no** Booking / Attendance permission (that resource has no View action); only role with `Feedback / Edit after Completed` |
| Case manager | Own clients, booking clients | Client C/V/E/X (Own; on create can only assign self), Sensitive View (Own), Booking C/V/E/Cancel (Own), Feedback View (Own) |
| Outing coordinator | Events/sessions, bookings, attendance, routes, session emails | Full Event/Session/Booking/Attendance/Route; Client View (All), Sensitive View (All); Venue C/V/E/X; Feedback C/V/E/D; Session email except Approve |
| Risk assessor | Templates, assessments | Full RiskTemplate, RiskAssessment (incl. Deactivate, A-70) |
| Driver | Assigned routes, pick-up | Route V/Start/Pick-up/Skip stop (Own); Client and Sensitive View (Own, A-66); Session View (Own) |
| Approver | Approves session emails | Session emails V/Approve; Email groups View (A-161); Session View |
| Support worker (R4) | Staff rostered to sessions | Own-rostered (A-332): Session View, Booking View, Attendance, Client Profiles/Sensitive data/Care information/Consents View; Incident Create; record own work records |
| Incident reviewer (R4) | Classifies incidents, records Commission notifications | Incident View (non-Draft), Edit, Classify, Record notification, Close; Incident register export; Session View |

R4 additions to existing roles: Coordinator gains credential View, Care/Consents View All, Roster, Vehicles C/V/E/X, work record approval, ratio override; Driver gains Care View (Own), Vehicles View, own work records; Admin gains all R8 permissions incl. exports and Void. Full tables: root `CLAUDE.md` §3.2 and §3.3; rollout on existing installations per A-367.

Full seed table: root `CLAUDE.md` §3.2. Key notes:
- Deactivate (X) also covers reactivate (A-51).
- Creating a client needs `Client / Profiles / Create` **and** `Client / Sensitive data / View` (A-57).
- Sensitive client fields: Email, Address, DOB, Phone, emergency contact, NDIS/plan fields (A-57, 04 CL-07); stop Location/pick-up address/map (A-119); absence data and notes (A-311). Without Sensitive View a user sees only name, client number, case manager, Active, funding type. Care information and consents need their own permission (A-332). Views are audited (A-307).
- **Admin** (for lockout protection): Active, not deleted user with ≥1 non-deleted login account and the minimum permission set (A-48). The system never lets the Admin count reach 0 (XF-02.6).

---

## 3. Glossary (summary)
Canonical definitions are in root `CLAUDE.md` §2. Core terms:

| Term | Meaning |
|---|---|
| Login account | How a staff user logs in: Local (password) or Microsoft (SSO). A user may have several accounts |
| Event / Session | Type of outing / one concrete occurrence with a date, venue, Max participants |
| Booking | One client on one session |
| Active booking | Status other than Cancelled and not soft deleted |
| Open booking | Confirmed or Wait-listed, not soft deleted |
| Freed place | A Confirmed place released (cancel, soft delete, Max participants increased) |
| Current assessment | Assessment that is Published, not deleted, Active, `Valid until ≥ session date` (empty = never expires); if several, the latest Published at |
| Route / Stop | One driver's pick-up plan for a session / one client on a route |
| Active/Inactive | Inactive stays visible in history but cannot be chosen for new work |
| Soft delete | Hidden from every screen, access returns "not found", kept for audit |
| Overdue session | Published session whose date has passed without being Started |

Status names always stay in English: Draft, Published, In progress, Completed, Cancelled, Confirmed, Wait-listed, Attended, Absent, Optimised, Pending, Picked up, Skipped, Approved, Sent, Failed.

---

## 4. Modules / features
| # | Feature | Purpose | Req IDs | File |
|---|---|---|---|---|
| 03 | User & Access | Staff users, login accounts, roles, permissions, login; owner of XF-02 | UM-01..UM-11 | `docs/features/03-user-access/CLAUDE.md`, `AUTH_PLAN.md` |
| 04 | Client Management | Client profiles, case manager, sensitive data, service prices | CL-01..CL-06 | `docs/features/04-client-management/CLAUDE.md` |
| 05 | Venue Management | Venues, global catalogue sync, current assessment view | VN-01..VN-04 | `docs/features/05-venue-management/CLAUDE.md` |
| 06 | Venue Risk Assessment | Versioned templates, assessments, risk score, RA-13 warning | RA-01..RA-14 | `docs/features/06-venue-risk-assessment/CLAUDE.md` |
| 07 | Events & Sessions | Events, session lifecycle; owner of XF-01, XF-05, XF-07 | EV-01..EV-09 | `docs/features/07-events-sessions/CLAUDE.md` |
| 08 | Bookings & Attendance | Bookings, waitlist, cancel, check-in/out; owner of XF-04, XF-06 | BK-01..BK-11 | `docs/features/08-bookings-attendance/CLAUDE.md` |
| 09 | Transport & Routes | Routes, stops, optimise, pick-up | TR-01..TR-12 | `docs/features/09-transport-routes/CLAUDE.md` |
| 10 | Feedback | Engagement, observation, client history | FB-01..FB-03 | `docs/features/10-feedback/CLAUDE.md` |
| 11 | Notifications | Email templates, email groups, session emails | NT-01..NT-07 | `docs/features/11-notifications/CLAUDE.md` |
| 12–16 | (R4) Worker screening, Client care, Incidents, Staffing & vehicles, Data exports | See §12 | WS, CC, IN, SV, EX | `docs/features/12-…` to `16-…` |

### 4.1 Status lifecycle summary
| Object | Lifecycle | Key notes |
|---|---|---|
| Staff user | Active ↔ Inactive; Active/Inactive → Deleted (soft) | No undelete (A-68). Deactivate/delete revokes all sessions (XF-02.1). Self deactivate/delete and any action bringing the Admin count to 0 are blocked |
| Client, venue, service price, template, assessment | Active ↔ Inactive; → soft delete | Delete may be blocked while referenced (XF-03) |
| Risk assessment | Draft → Published (locked) | Publish needs score ≤ 999.99 and all Required questions answered; to change, create a new assessment (A-27) |
| Template | Version increments when questions change on a used version (RA-03, A-77) | Old versions are read-only |
| Session | Draft → Published → In progress → Completed; Draft/Published → Cancelled | No unpublish (A-85). Start when today ≥ session date (A-49). Complete blocked while unprocessed Confirmed bookings or an In progress route exist (XF-07). Delete only when Draft and empty (A-45) |
| Booking | Wait-listed → Confirmed (promote, one way); Confirmed → Attended (check-in); Confirmed → Absent (Mark absent); Attended ↔ Absent; Confirmed/Wait-listed → Cancelled; Confirmed/Wait-listed → soft delete (BK-11, only without stop/feedback, A-15, A-96) | No Confirmed → Wait-listed. Check-in/Absent only while session In progress (A-10). Cancelled is terminal (A-90). Details: 08 §4 |
| Route | Draft → Optimised; Optimised → Draft (stop/Location/Departure change, A-113); Optimised → In progress; Draft → In progress (fallback without estimates, A-114); In progress → Completed; Draft/Optimised → soft delete (A-118, XF-01.2, XF-07.4) | Completed automatically when the last stop is processed (A-117). Details: 09 §4.1 |
| Stop | Pending → Picked up / Skipped | Terminal, no undo (A-116); Skipped requires a note (A-29) |
| Credential (R4) | Unverified → Verified; Verified → Unverified (key field edit); Unverified/Verified → Revoked; → soft delete | Expiry derived; holder cannot verify own (12 §4) |
| Consent (R4) | Not recorded → Given/Refused; Given → Withdrawn/Refused; Refused/Withdrawn → Given | Never back to Not recorded; history kept (13 §4) |
| Incident (R4) | Draft → Submitted → Under review → Closed; Closed → Under review (Reopen); Draft/Submitted/Under review → Voided | Never deleted; amendments only after Submit (14 §4) |
| Roster entry (R4) | Rostered → Started / Removed | No removal after actual start (15 §4.1) |
| Work record (R4) | Draft → Submitted → Approved; Submitted → Draft (Return); Approved → Submitted (Reopen) | Approver ≠ worker (15 §4.2) |
| Session email | Draft → Approved → Sent / Failed; Failed → (Retry) Sent/Failed | Editing Approved returns to Draft; approver ≠ creator and ≠ last content editor (A-33, A-168) |

---

## 5. General and cross-feature rules
### 5.1 GEN/NF (canonical table: root §4)
- **GEN-01 Audit:** created/changed by/at on every record; every status change, cancel, delete, deactivate, approve, send is traceable.
- **GEN-02 Soft delete:** no physical deletion; history keeps stored names/values.
- **GEN-03 Active flag:** inactive cannot be chosen for new work; existing references stay; can be reactivated.
- **GEN-04 Lists:** paginated and sortable; child lists filtered by parent (A-42).
- **GEN-06 Errors:** missing/deleted/no view permission → same "not found" (A-41); viewable but no permission for the action → "permission denied" (A-52). Deliberate exception: current assessment indicator (A-71).
- **GEN-07 Validation:** required, length per spec, format, end > start; errors per field.
- **GEN-08 Permissions:** checked server-side for every action.
- **GEN-09 Address:** when entered, address line, city, postcode, country (ISO alpha-2) are required; lengths per A-152.
- **Uniqueness:** only among non-deleted records, except user email and Microsoft External ID which are globally unique; emails trimmed and case-insensitive (A-19).
- **Timezone/Currency:** organisation default timezone plus a venue timezone among Australian zones; all session time rules use the venue timezone (A-306, refining A-36). One currency, AUD (A-37); prices have 2 decimals, max 9,999.99.
- **GEN-03 (R4):** Active flag also on credential types and vehicles.

### 5.2 Cross-feature rules (full table: root §5)
| ID | Summary |
|---|---|
| XF-01 | Cancel session: open bookings → Cancelled ("Session cancelled", short-notice No, no promotion); blocked if a route is In progress; Draft/Optimised routes soft deleted; suggest writing a session email |
| XF-02 | Inactive/deleted user: sessions revoked, no new work; case manager delete blocked until all clients reassigned; inactive driver cannot Start a route; email group member skipped; atomic Admin lockout protection |
| XF-03 | Delete/deactivate while referenced: blocked or history kept, per record type |
| XF-04 | Booking ↔ stop/feedback: delete booking only without stop/feedback; cancel booking handles the stop by route status; Attended → Absent blocked when feedback exists |
| XF-05 | Editing a Published session (capacity, date, venue, times) and venue changes: warn, RA-13, Optimised routes back to Draft, blocked when a route is In progress |
| XF-06 | Manual waitlist promotion on a freed place; Confirmed count never exceeds Max participants, even concurrently |
| XF-07 | Complete session: Wait-listed auto-Cancelled, attendance locked, Draft/Optimised routes soft deleted |
| XF-08 (R4) | Credential gate: non-compliant staff cannot be rostered or assigned as driver; route Start blocked; non-compliant staff not counted |
| XF-09 (R4) | Consents and care information: transport consent (Block/Warn setting), consent-gated external geocoding/routing, booking/Start warnings, ratio and wheelchair facts |
| XF-10 (R4) | Incidents: Complete warns about open incidents; client delete blocked while involved in an open incident |
| XF-11 (R4) | Staffing ratio: Publish warning, Start block with audited override, booking warnings, Complete warns about unsubmitted work records |
| XF-12 (R4) | Exports are read-only snapshots of stored values, audited as views |

Interim decisions for direct conflicts D-1..D-4 (full session goes to waitlist, feedback after Completed, Skipped stop, venue Active): root §6.

---

## 6. Authentication and login sessions
Detailed source: `docs/features/03-user-access/CLAUDE.md` (UM-03, UM-05, XF-02) and `AUTH_PLAN.md`.

### 6.1 Login
- **Local:** login email (trimmed, case-insensitive) + password (not trimmed, exact match). Succeeds when the Local account is not deleted, the password matches, and the user is Active and not deleted. **A successful login returns the credentials (tokens) directly**, with no extra verification step.
- **Microsoft SSO:** matched by the External ID of a non-deleted Microsoft login account (not by email); no auto-provisioning (A-40, A-203, A-210).
- **One generic error message** for every failure (unknown email, wrong password, deleted account, Inactive/Deleted user, unmatched External ID, missing field); response time difference between branches stays within the A-209 threshold (UM-03.2).
- A user with no role can still log in and only sees their own profile (A-54, UM-11).
- Bootstrap: the seed creates ≥1 Local Admin with credentials supplied at deployment; the app has no "create first Admin" function (A-211).

### 6.2 Tokens and sessions
- **Short-lived access token**: default **10 minutes** (X, configurable; A-215, pending Q91). Each service verifies tokens locally (Q80 Decided).
- **Refresh with rotation**: access tokens are refreshed automatically without re-login; refresh is refused if the session is revoked/expired (A-216).
- **Absolute session of 8 hours** from login, no activity extension, no idle timeout (A-206, pending Q83). Multiple concurrent sessions allowed (A-202).
- **Logout** ends only the current session; logging out an invalid session returns success and is not audited (A-200).
- "Unauthenticated" is distinct from "permission denied", "not found" and "temporarily unavailable" (when identity-service is down and the token needs refreshing, A-212).

### 6.3 Session revocation
- Deactivate/delete user: revokes **all** sessions. Delete login account: revokes only sessions opened with that account (BR-2). Reactivation does not restore old sessions (A-204).
- Effect: immediate at identity-service for requests starting after T; at other services via asynchronous notification, at most after T + X (A-205, A-215, A-218). Permission changes follow the same bound.

### 6.4 Admin lockout protection (XF-02.6, A-48)
Every action that would bring the Admin count to 0 is blocked: deactivate/delete user, delete login account, remove role, delete role, remove a permission in the minimum set. Checks are atomic under concurrency. No self deactivate/delete and no removing one's own admin rights.

### 6.5 Audit
Successful/failed logins (no password stored; login email stored only when well-formed, A-213), logout of a valid session, session revocation, deactivate/reactivate/delete of login accounts (A-201).

---

## 7. Non-functional requirements
| ID | Requirement |
|---|---|
| NF-01 | Passwords stored non-recoverably, never shown/logged; Microsoft SSO supported; every action permission-checked server-side |
| NF-02 | Client personal data and emergency contacts visible only to authorised staff; also hidden in the audit trail and not sortable by sensitive fields (A-57) |
| NF-03 | Audit every change (GEN-01) and, from R4, every view of sensitive/care/progress-note/incident data (A-307); no physical deletion, retention ≥7 years (A-308, pending Q17, Q106); Australian hosting (A-309, Q104) |
| NF-04 | Paginated/sortable lists; clear per-field validation messages |
| NF-05 | One web app, own DB, deployable as containers |
| AUTH_PLAN NFR-06 | Credentials and tokens only travel over encrypted channels; encryption between internal services pending Q89 |
| AUTH_PLAN NFR-07 | Bootstrap credentials and Microsoft integration secrets configured at deployment, not in source code (A-211). Routing and email secrets follow the same principle (summary, not a new requirement) |
| Summary (not a new requirement) | Concurrency: capacity (XF-06.4), Admin lockout (XF-02.6), Send/Edit email (A-165), Start route/cancel (A-178), Mark absent/feedback (A-128) give results equivalent to sequential execution |
| Summary (not a new requirement) | External integration (global catalogue, routing/geocode, email provider) failures never corrupt data: keep the previous state and report the error (A-112, A-140, A-142); sending client addresses to third parties pending Q72 |

---

## 8. Feature dependencies and delivery order
```
03 user-access (incl. Authentication slice, AUTH_PLAN)
  ├─ 04 client (case manager, service price)
  ├─ 05 venue ── 06 risk-assessment (current assessment, RA-13)
  │      │            │
  └─ 07 events-sessions (depends on 05: venue; 06: RA-13)
        └─ 08 bookings (session, client, price)
              ├─ 09 routes (Confirmed booking, driver = user)
              ├─ 10 feedback (Attended booking, case manager)
              └─ 11 notifications (session, group = users, XF-01)
R4:
03 ── 12 worker-screening
04 ── 13 client-care (shared view-audit component)
12, 13, 07 ── 15 staffing/vehicles ── 09 (vehicle, capacity, driver gate)
07, 09, 13 ── 14 incidents (outing-service)
all ── 16 data-exports (shared export library)
```
R4 delivery order: **12 and 13 before 15; 15 before the 07 Start/Complete changes; 16 last** (details root §9).
Suggested order: **03 (Authentication first, CRUD after) → 04 → 05 → 06 → 07 → 08 → 09, 10, 11 (in parallel)**. 07 and 08 are built and tested as a pair because they share XF-01, XF-05, XF-06, XF-07. VN-02/VN-03 (catalogue import/sync) wait for Q9 and may be split into a later phase (root §9). TR-03 (routing/geocoding) depends on an external service (root §9).

---

## 9. Key open questions
Full register: root `CLAUDE.md` §8 (incl. Q80..Q91 registered from `AUTH_PLAN.md` in root R6.1). Not answered here; all related behaviour is "interim assumption, pending Qx".

| Q | Content | Impact |
|---|---|---|
| Q15 | Own/All scope for case managers, drivers | **Blocking** (A-25) |
| Q17 | Right to erasure vs soft delete, retention | **Blocks go-live with real data**; does not block development |
| Q2 | Waitlist promotion auto or manual | Blocks 08 (interim manual, A-14) |
| Q7 | Self-registration by clients/families via link | Blocks the EV-04 link part (A-09, A-80) |
| Q9 | Global catalogue source and sync frequency | Blocks VN-02 (may be split into a later phase) |
| Q4 | Risk score formula | Partial (interim formula A-100) |
| Q33, Q43, Q53 | Sensitive client fields, absence reason/note, observation note | Sent together with Q17 (privacy) |
| Q24, Q83, Q91 | Password policy/MFA; session lifetime; revocation delay X | Affect login security |
| Q104 | Data residency (Australian hosting, APP 8) | **Blocks go-live** (with Q17) |
| Q106 | Retention periods per state health records law / NDIS | **Blocks go-live** (with Q17) |
| Q120 | Verify reportable incident categories and 24h / 5-business-day deadlines | **Blocks go-live** |
| Q100, Q125 | Short-notice rule wording incl. no-show; restrictive practice reporting | Affect 08/16 data |

---

## 10. Related documents
| Document | Role |
|---|---|
| Appendix of this document | Original spec v1.0 excerpt (fields, lengths, requirement wording, lifecycle); content not to be modified |
| `CLAUDE.md` (root) | Glossary, permission seed, GEN/NF, XF, D-1..D-4, A-xx and Q-xx registers, feature file template |
| `docs/features/03-user-access/CLAUDE.md` … `docs/features/11-notifications/CLAUDE.md` | Detailed requirements and acceptance criteria per feature |
| `docs/features/03-user-access/AUTH_PLAN.md` | Authentication slice (AUTH-xx, SVC-xx, AC-AUTH-xx) |
| `docs/features/<NN>-<slug>/TASKS.md` (if present) | Task breakdown for implementation |

---

## 11. Requirement writing conventions (in force)
1. Requirements only; no DB, API, framework, UI component.
2. Keep original IDs; new requirements take the next number tagged `[NEW: from XF-xx/A-xx]`; splits use child IDs.
3. Self-chosen values must point to an A-xx in the root register; no local assumptions; never silently answer an open question.
4. Feature files follow the root §10.1 template; ACs in Given/When/Then form `AC-<PREFIX>-NN`, each requirement has at least 1 happy-path and 1 negative AC; ACs are mandatory for permission denied, not found/soft delete, inactive, boundary values, time/timezone, and concurrency where relevant.
5. Each feature lists its sensitive fields and the permission that may view them.
6. Feature files never resolve cross-feature conflicts themselves; they propose additions to root.
7. Every document change is recorded in that file's Revision log.

---

## 12. NDIS / Australian provider revision (R4, root R8) — summary
Context: Australian disability provider delivering NDIS supports; staff employed under the SCHADS Award (MA000100). All regulatory figures below are secondary-source interim assumptions pending stakeholder/legal verification.

**Scope boundary:** payroll, award interpretation and NDIS claiming/invoicing are done in external systems (e.g. ShiftCare). This app captures complete records and exports them (16); it never computes pay, generates claims or submits to PRODA/portals or the NDIS Commission.

| # | Feature | Purpose | Req IDs | File |
|---|---|---|---|---|
| 12 | Worker Screening & Credentials | NDIS Worker Screening Check, WWCC, driver licence, first aid/CPR, configurable types, verification, expiry warnings; gate on assigned work (XF-08) | WS-01..WS-07 | `docs/features/12-worker-screening/CLAUDE.md` |
| 13 | Client Care Information & Consents | Alerts, allergies, medication support, mobility/wheelchair, communication, BSP and restrictive practice authorisation (summary only), dietary needs, consents with expiry; separate permission and view audit (XF-09) | CC-01..CC-08 | `docs/features/13-client-care-information/CLAUDE.md` |
| 14 | Incident Management | Incidents on sessions/routes, reportable classification, 24h / 5 business-day notification deadlines, overdue warnings, notification recorded (XF-10) | IN-01..IN-09 | `docs/features/14-incident-management/CLAUDE.md` |
| 15 | Staffing, Ratios, Vehicles & Work Records | Group ratio and 1:1 needs, rostering support workers, Publish warning / Start block, vehicles and capacity, staff actual times/breaks/travel/km (XF-11) | SV-01..SV-12 | `docs/features/15-staffing-vehicles/CLAUDE.md` |
| 16 | Data Exports | Attendance/cancellation dataset for claiming, staff work dataset for payroll, credential, care, incident, migration, access-log datasets (XF-12) | EX-01..EX-08 | `docs/features/16-data-exports/CLAUDE.md` |

**Changed business rules:**
- Short-notice cancellation: organisation setting default 7 days before the reference point (A-38), only for client-initiated cancellations of Confirmed bookings, and for Absent with category client no-show / cancelled on the day; applied period stored and exported (A-300, A-301, A-313; supersedes the 24-hour A-94; pending Q1, Q100).
- Restrictive practice uses during outings recorded and exported for the provider's monthly reporting (A-314, Q125).
- Transport consent enforcement setting, default Warn (A-316); external geocoding/routing only with information-sharing consent (A-318).
- Staffing ratio: Start blocked when unmet; Coordinator/Admin override with reason (A-352); driver counting rule (A-317).
- Client: Funding type, NDIS participant number (9 digits), plan management type, plan manager, plan dates (A-302); client number is an internal reference (A-303).
- Service price / session / booking carry an NDIS support item number and unit; prices remain informational (A-304, A-305).
- Timezone: per venue among Australian zones (A-306), replacing a single organisation timezone for session rules.
- Privacy: health information is sensitive information under the Privacy Act 1988 (APPs) and state health records laws; views of sensitive/care/incident data are audited (A-307, supersedes A-155); retention ≥ 7 years (A-308, Q17, Q106); Australian hosting (A-309, Q104, blocking go-live with Q17).
- Progress notes added to feedback as versioned case notes (A-312); emergency contact absence warns at booking/Start (A-310).
- New roles: Support worker, Incident reviewer (root §3.3).

**New go-live blockers:** Q104 (data residency), Q106 (retention periods), Q120 (incident rules verification), together with Q17.

| 12–16 req IDs (R5) | WS-01..WS-07, CC-01..CC-09, IN-01..IN-10, SV-01..SV-13, EX-01..EX-08 |
|---|---|

---

## Appendix: original spec excerpt
Excerpt from "OutingCo Feature Requirements Specification v1.0" (3 Dec 2026, Draft for review). Original English wording and limits are kept; the phrases "per spec §x" / "deviates from spec" in root and feature files point to this appendix (§ uses the original spec numbering). **Do not modify the appendix content**; all interpretations/additions go in root (A-xx, XF, D-x) or feature files. Parts fully recorded elsewhere (roles §1, GEN-01..09 → root §4, NF-01..05 → §7) are not repeated.

### P.1 Original fields and lengths (req = required, opt = optional)
| Spec § | Object | Fields |
|---|---|---|
| 3.1 | Staff user | First name req ≤50; Last name req ≤100; DOB opt; Email req ≤254, unique across users; Phone opt ≤15; Active default true (inactive cannot log in or be assigned new work) |
| 3.2 | Login account | User req; Login email req ≤254; Login method Local (default) / Microsoft (SSO); Password only for Local, stored securely, never shown; External ID for Microsoft |
| 3.3 | Role / Permission | Role name req ≤64 unique; description opt ≤255. Permission: Resource ≤64, Feature ≤100, Action ≤50 req; description opt ≤255 |
| 4.1 | Client | Case manager req (staff user); First name req ≤50; Last name req ≤100; Email req ≤254; Address opt (GEN-09) = default pick-up location; DOB opt; Client number opt ≤9; Phone opt ≤15; Emergency contact: name ≤150, relationship ≤50, primary phone ≤20; Active default (inactive cannot be booked onto new sessions) |
| 4.2 | Service price | Name req ≤100; Price req, 2 decimals, ≤9,999.99; Active default (only active chosen for new bookings) |
| 5 | Venue | Name req ≤60; Address (GEN-09); Global venue link (catalogue venue + catalogue version last copied); Overridden Y/N default N; Last synced datetime |
| 6.1 | Template | Name req ≤100; Description opt long text; Global Y/N default N; Parent template opt; Version int starts 1; Active default |
| 6.2 | Template question | Question req ≤200; Help text opt ≤500; Answer type Yes/No (default) / Multiple choice / Text / Numeric / Scale; Options (MC choices, Scale range); Weight default 1.00 ≤999.99; Required default Yes; Booking-related default No; Category opt ≤60; Order |
| 6.3 | Venue risk assessment | Venue req; Template (version) req; OutingCo reference opt; Risk score req 2 decimals ≤999.99; Expert analysis opt; Published at; Valid until; Active default |
| 7.1 | Event | Name req ≤100 |
| 7.2 | Session | Event req; Venue opt while planning, needed before publishing; Description opt; Date req; Start/end time opt, end > start; Max participants req; Registration link = unique hard-to-guess token per session; Registration closes opt datetime; Status; Actual start/end |
| 8 | Booking | Session req; Client req; Service price opt; Price ≤9,999.99 copied at booking time; Status Confirmed (default) / Wait-listed / Cancelled / Attended / Absent; Waitlist position; Note opt ≤500; Check-in/out datetime; Absence reason ≤100; Cancellation: who, when, reason ≤255, short-notice flag |
| 9.1 | Route | Session req; Driver req (staff user); Status Draft (default) / Optimised / In progress / Completed; Total distance / est. duration; Departure address + time; Map link |
| 9.2 | Stop | Route req; Client req, one stop per client; Location lat/long (normally from client address); Order; Estimated/actual pick-up; Status Pending (default) / Picked up; Note opt ≤255 |
| 10 | Feedback | Booking req; Engagement level (scale TBC Q3); Observation note opt ≤500 |
| 11.1 | Email template | Name req ≤100; Layout long text |
| 11.2 | Email group | Name req ≤50; Description opt ≤254; Members = staff users |
| 11.3 | Session email | Session req; Template opt; Subject ≤100; Body long text; Recipients ≥1 email group; Status Draft (default) / Approved / Sent / Failed; Approval who/when; Sent time |

### P.2 Original lifecycle
- Session (7.2): Draft (default, not bookable) → Published | Cancelled; Published (open until registration closes or capacity reached) → In progress | Cancelled; In progress (actual start recorded) → Completed; Completed (actual end recorded; attendance & feedback finalised) terminal; Cancelled (booked clients should be notified) terminal. (Interpretation: D-1, D-2.)
- Route (9.1): Draft = stops add/remove/reorder; Optimised = order optimised, distance/duration/pick-up times calculated; In progress = driver started; Completed = all stops done.
- Session email (11.3): Draft editable; Approved (approver + time, ready); Sent (send time); Failed (retryable).

### P.3 Original requirement wording
- **UM** UM-01 Admins create/view/list/edit/deactivate/delete staff users. UM-02 Reject new user whose email already used. UM-03 Sign in with email+password or Microsoft account. UM-04 Admins create/view/list/delete login accounts for a user. UM-05 Deleting/deactivating a user prevents all their accounts from signing in. UM-06 Admins create/view/list/rename/edit/delete roles. UM-07 Admins view list of permissions (system-defined). UM-08 Grant/remove permission to role; no duplicate grant. UM-09 Assign/remove roles to user; multiple roles; no duplicate. UM-10 Effective permissions = union of all roles.
- **CL** CL-01 Staff create/view/list/edit/deactivate/delete clients. CL-02 Every client assigned to a case manager; changeable. CL-03 Emergency contact details easy to find for staff running an outing. CL-04 Client personal data sensitive; only visible with right permission. CL-05 Admins create/view/list/edit/deactivate/delete service prices. CL-06 Changing a price must not change price on existing bookings (BK-04).
- **VN** VN-01 Staff create/list/view/edit/delete venues. VN-02 Import/sync with global catalogue; record catalogue version + sync time. VN-03 Local edit of synced venue → overridden; later syncs must not overwrite local changes. VN-04 Venue's latest valid risk assessment visible from venue.
- **RA** RA-01 Risk assessors create/view/list/edit/deactivate/delete templates. RA-02 Template can be created from existing one (e.g. local copy of global); remembers parent. RA-03 Changing a template already used creates new version (version++), past assessments keep their questions. RA-04 Add/view/edit/reorder/delete questions. RA-05 Displayed in order, grouped by category. RA-06 MC question ≥2 options. RA-07 Start assessment for venue by choosing active template; answer every question. RA-08 Answer stored per question; must match question type. RA-09 Risk score computed from answers with weights (formula TBC, Q4). RA-10 Publish only when all required answered; records publish datetime. RA-11 Valid until; expired stay in history, not current. RA-12 Staff view/list/delete assessments and answers. RA-13 Scheduling session at venue without current published assessment → warn coordinator.
- **EV** EV-01 Coordinators CRUD events. EV-02 Coordinators CRUD sessions for an event. EV-03 Publish only with date, venue, capacity. EV-04 Registration link accepts bookings only while Published and before close time. EV-05 Start records actual start; complete records actual end. EV-06 Cancelling session cancels its open bookings and prompts coordinator to notify affected people.
- **BK** BK-01 Staff book an active client onto a Published session; view/list/edit/delete bookings. BK-02 No two active bookings for same client on same session. BK-03 Confirmed reach max → new bookings wait-listed with next position. BK-04 Service price amount copied onto booking. BK-05 Cancel records who/when/reason. BK-06 Cancellation too close to session flagged short-notice (threshold TBC Q1). BK-07 Freed place → first waitlisted moved to Confirmed, positions move up (auto or manual, Q2). BK-08 On the day check in/out; check-in → Attended + time. BK-09 No-shows marked Absent with reason. BK-10 Per session counts of confirmed/waitlisted/cancelled/attended/absent vs capacity.
- **TR** TR-01 Coordinators CRUD routes and stops. TR-02 Only clients with confirmed booking on the session can be stops. TR-03 Optimise stop order, compute distance, duration, est. pick-up per stop; route → Optimised. TR-04 Drivers see route on map with stops in order. TR-05 Pick-up → stop Picked up + actual time. TR-06 Route Completed when all stops picked up (or skipped with a note).
- **FB** FB-01 After session record feedback per attended client; view/list/edit/delete. FB-02 Only for bookings with status Attended. FB-03 Case managers see feedback history of their clients across sessions.
- **NT** NT-01 Admins CRUD email templates. NT-02 Admins CRUD email groups. NT-03 Add/remove users; user once per group. NT-04 Coordinators write email for session, optional template, choose groups. NT-05 Must be approved before sent; records approver/time. NT-06 Approved sent to all members of chosen groups; send time recorded or Failed. NT-07 Staff view/list/delete session emails and recipient groups.

### P.4 Original GEN wording (canonical interpretation in root §4)
GEN-02 "hidden from all screens/lists, kept for history; never physically erased". GEN-03 Active flag on users, clients, prices, venues, templates, assessments; "inactive stay visible for history but must not be chosen for new work". GEN-06 "clear 'not found' message". GEN-09 "street number, address line, city, state, postcode, 2-letter country code (AU, GB)".

### P.5 Original open questions (spec §13; full register: root §8)
Q1 Short-notice threshold & consequences? Q2 Waitlist promotion auto or manual; client notified? Q3 Engagement scale? Q4 Risk score formula & low/med/high ranges? Q5 What does "booking-related" flag do? Q6 Default assessment validity; can session publish without current assessment? Q7 Self-registration via link by clients/families, or staff only? Q8 Should clients/emergency contacts get emails? Q9 Global venue catalogue source & sync frequency? Q10 Payment/invoicing in scope or reporting only?
