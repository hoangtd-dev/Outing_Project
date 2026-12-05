# OutingCo: Root Requirement Index

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-03 | First version. Written from the initial master plan (now merged into `docs/requirements/SYSTEM_REQUIREMENTS.md`), section "Root CLAUDE.md" and the 6 mandatory points in its Conclusion: (1) Glossary, (2) XF-01..XF-03 plus new XF-04..XF-07, (3) 4 interim decisions for direct conflicts, (4) A-01..A-42 and Q1..Q30 (Q15, Q17 blocking), (5) feature file template and ID/AC conventions, (6) default roles and permission seed. No disagreements. Note: Q29 duplicates A-26, so A-26 is marked "interim assumption, pending Q29". |
| R1 | 2026-12-03 | Fixes from review round 1 (root). **B1**: added A-43 (staff book after close; in v1 Registration closes is only stored and validated), D-1 points to A-43. **B2**: XF-03 fixes the template/assessment rule (dropped "File 06 to confirm"), added A-44 (draft on deleted/deactivated template, deleted parent, deleting the current assessment re-triggers the RA-13 warning). **B3**: XF-03 adds Session (A-45), Email group (A-46), Email template (A-47). Venue delete blocked while a session is not Completed/Cancelled. **B4**: defined "admin"; XF-02.6 blocks every path bringing the admin count to 0, incl. removing a role, deleting a role, removing a permission (A-48). XF-02.7 adds exceptions. **B5**: Q17 states it does not block writing/developing 03–11 but blocks go-live with real data; file 04 marks erasure Out of scope. **B6**: XF-01.2 fixes Draft/Optimised routes soft deleted, Completed routes kept. XF-01.3 is a suggestion to open the compose form, saved only when a group is chosen, can be skipped. **K1**: A-10 adds Mark absent only while In progress; note for 07 about the date precondition on Start (A-49). **K2**: A-19 adds trim and case-insensitivity for user email, login email, Microsoft matching. **K3**: XF-05.2 date change also re-checks RA-13, Optimised route back to Draft. **K4**: empty Valid until means no expiry (A-50, pending Q6). **K5**: seed states Edit after Completed is Admin only, Driver has Skip stop, Case manager creating a client can only assign self. **K6**: reactivate becomes A-51; A-39 applies only when an address is entered; GEN-06 adds the permission denied message (A-52). **K7**: XF-02.4 also covers deleted drivers. No disagreements. |
| R2 | 2026-12-03 | Review round 2. (1) Synced the register with the body: A-02 (Draft/Optimised routes soft deleted, Completed kept), A-03 (suggestion only, saved when ≥1 group chosen), A-24 (venue delete blocked while a session is not Completed/Cancelled), A-39 ("when an address is entered"). Q table: Q7 and Q28 add A-43, Q6 adds A-50. (2) A-49 switched to option (a): Start when today ≥ session date, overdue sessions may be Started; file 08 states how check-in/out times are recorded when back-filled. Recommendations: A-46 block message lists the count and the emails; XF-02.6 notes lockout by deleting the last login account (details in 03). No new A. No disagreements. |
| R3 | 2026-12-03 | Per review round 1 of file 03, #1, #2: redefined Admin (Active, ≥1 non-deleted login account, minimum permission set matching seed §3.2) in Glossary and A-48. XF-02.6 adds "delete login account", removing a permission in the minimum set, atomicity under concurrency. §4 Timezone adds Start session (A-49). No new A. No disagreements. |
| R4 | 2026-12-03 | Merged from 03–06 (APPROVED). §7 adds A-53..A-68, A-70..A-79, A-100..A-109, A-140..A-143, A-145 (numbers and content kept). A-144 dropped as directed; A-146 does not exist in the files. §8 adds Q31..Q33, Q35..Q38, Q40. XF-03 client: delete blocked while any non-deleted booking exists on a session not Completed/Cancelled; feedback/FB-03 behaviour after deletion (A-154). XF-02.3/A-21: count non-deleted clients incl. inactive. Seed: RiskAssessment Deactivate (A-70), Create client needs Sensitive View (A-57), Deactivate includes reactivate. GEN-06: A-71 is a deliberate exception to A-41. Settled points from 05 §12: A-150 (Publish blocked when venue inactive, XF-05.4), A-151 (venue address change sends Optimised routes back to Draft, XF-05.3), A-152 (address lengths, GEN-09), A-153 (assessment when venue deleted, XF-03). No disagreements. |
| R4.1 | 2026-12-03 | Per review R4: (1) XF-03 Client and A-154 use the term "active booking". (3) A-154: feedback of a deleted client is read-only. (4) XF-05.4/A-150: sessions Published before the venue was deactivated stay as is and Start normally; XF table adds triggers Publish and venue address change, Affected adds 05. (5) A-151 states how it differs from XF-05.2. (6) Q table adds assumptions: Q4 (with sub-questions), Q6, Q9, Q15, Q16, Q24, Q29. (7) A-155 for Q31. No disagreements. |
| R5 | 2026-12-03 | Final merge from 07–11. §7: adds A-80..A-96, A-98, A-99 (07, 08), A-110..A-139 (09, 10, 11), A-160..A-168 (11, incl. A-166), A-170..A-179 (09); A-97 withdrawn, not registered; register sorted ascending (A-155 moved into place). A-16 updated per new XF-04.2. A-33 fixed to "Approver ≠ creator and ≠ last content editor (A-168)". A-98 states: Start time change blocked when a route is In progress, End time only change just warns. §8: adds Q41..Q44, Q50..Q57, Q59, Q60, Q70..Q72; Q41, Q44 Decided-interim; Q58 merged into Q14; Q43, Q53 sent with Q17/Q33; Q22, Q23 gain assumptions. XF: adds XF-07.4, XF-05.5; XF-04.2 allows cancel only for the 3 stop cases; XF-04, XF-05, XF-07 summary rows updated. Seed: Route adds Pick-up, Skip stop; Approver adds Email groups / View; Booking/Attendance drops "Admin: V" (no View action). No disagreements. |
| R5.1 | 2026-12-03 | R-final: §9 feature index updated with new and child IDs. Synced root R5 references in 07, 08, 09, 10. No business changes. |
| R6 | 2026-12-05 | Documentation change, no business rule changes. Created `docs/requirements/SYSTEM_REQUIREMENTS.md` (consolidated system requirements) replacing `OVERVIEW_REVIEW.md` (removed; conventions still in force moved into SYSTEM_REQUIREMENTS). Removed `LOGIN_EMAIL_CONFIRM_PLAN.md` (email confirmation code on login dropped; Local login returns tokens directly). References to the deleted `docs/reviews/` folder changed to "review round N". |
| R6.1 | 2026-12-05 | Per tasks-review R1 points 8 and 18. (1) §7 registers A-200..A-206, A-208..A-218 from `docs/features/03-user-access/AUTH_PLAN.md` §10.1 (numbers and content kept; A-207 merged into A-211, not reused). (2) §8 registers Q80..Q91 from AUTH_PLAN §11; Q80 Decided (user). (3) XF-02.1, XF-02.7 updated per Q80: each service verifies tokens locally; session revocation and permission changes take effect immediately at identity-service (requests starting after T), at other services at most after T + X, X = short access token lifetime, default 10 minutes (A-205, A-215). The phrase "next request" in UM-05, UM-10, BR-2, AC-UM-10/18/22/39/51 of 03 is read under this bound. (4) §1, §3.2 replace `OVERVIEW_REVIEW.md` references with `docs/requirements/SYSTEM_REQUIREMENTS.md` (consolidated, replacement). No disagreements. |
| R6.2 | 2026-12-05 | Removed dependency on the separate original spec file: parts of spec v1.0 not recorded elsewhere (field lengths, original requirement wording, original lifecycle, original Q1..Q10) merged into "Appendix: original spec excerpt" of `docs/requirements/SYSTEM_REQUIREMENTS.md`. Priority becomes: SYSTEM_REQUIREMENTS.md (incl. appendix) > interim decisions/XF > feature files. Removed every path to the original spec file in root, SYSTEM_REQUIREMENTS and feature files; phrases "deviates from spec"/"per spec §x" kept as historical names, now pointing to the appendix. No business rule changes. |
| R7 | 2026-12-05 | Translated to English. No business rule changes. |
| R8 | 2026-12-05 | NDIS / Australian disability-provider revision (SCHADS Award MA000100 staff), per binding user scope decisions: payroll and NDIS claiming/invoicing out of scope (ShiftCare and similar); the app captures complete, standards-aligned data and exports it (also for migration). New features 12 Worker screening & credentials, 13 Client care information & consents, 14 Incident management, 15 Staffing/ratios/vehicles/work records, 16 Data exports (§9). New XF-08..XF-12 (§5.1), A-300..A-364 (§7.1), Q100..Q142 (§8.1); seed additions incl. new roles Support worker and Incident reviewer (§3.3). Business logic changed: short-notice 24h constant → organisation setting default 7 days, client-initiated only (A-300 supersedes A-94; A-301 cancellation initiator); view audit of sensitive/care/incident data (A-307 supersedes A-155, Q31 Decided-interim); timezone per venue among Australian zones (A-306 refines A-36 and the Timezone row of §4); retention ≥7 years (A-308); Q17 reworded for Australian law (UK GDPR removed); NDIS client fields (A-302, A-303), support items (A-304, A-305), progress notes (A-312), emergency-contact warnings (A-310). Every regulatory number is a secondary-source assumption pending stakeholder/legal verification. Feature files 04, 05, 07, 08, 09, 10 received English R8 addenda that override their Vietnamese bodies; full translation of those bodies is pending. No disagreements. |
| R8.1 | 2026-12-05 | Fixes for pm-reviewer round 1 of R8 (all REQUIRED 1–18 and RECOMMENDED 19–35). (1) 04, 05, 07, 08, 09, 10 CLAUDE.md and TASKS.md fully translated to English with R8 merged; superseded text removed. (3) Glossary adds Cancellation initiator, Support item, Venue timezone, Credential, Compliant, Rostered/counting/required staff, Care information/summary, Consent current, Progress note, Incident/Reportable/Became aware at, Work record, Vehicle; Short-notice row per A-300/A-301/A-313; Assigned new work includes rostering; status list and GEN-03 extended. (4) XF-02.8 and XF-03 R8 rows; Affected columns add 12–15. (5) §3.3 seed rewritten: Support worker Own-rostered Booking View, Attendance, Client Profiles View, Sensitive data View; ratio override = Start + override permission for Coordinator and Admin; incident permissions aligned with 14 (Drafts per A-315); EX-03/EX-04 permissions. (6) A-317 driver counting, A-328 Team leader. (7) XF-09.1/09.2 rewritten (A-316, A-318). (8) A-313 absence category. (9) EX-01/EX-07 columns. (10) Shared view-audit and export components (A-366). (11–13) Task ownership and dependencies fixed in all TASKS.md. (14) Missing ACs added. (15) A-346..A-349. (16) State machines for incidents, consents, work records, roster entries. (17) A-314, Q125. (18) Register fixes: A-94, A-155 Superseded; A-36 Refined; A-110 Amended; A-162 extended; A-351/A-352 revised; Q1, Q18, Q43, Q53, Q72 point to new A. Recommended: A-367 rollout (T12-0), Q100 extended, A-347, A-327, A-335/Q119, A-336, A-365, A-359/XF-11.4, one hook owner per outing-service hook, A-329, incidents in outing-service, Broken_Hill/Lord_Howe, delivery order (§9), progress-note rules. New A: A-313..A-319, A-327..A-329, A-335, A-336, A-346..A-349, A-359, A-365..A-367. New Q: Q118, Q119, Q125. No disagreements. |
| R8.2 | 2026-12-05 | Round 2 APPROVED; 10 recommended follow-ups applied. (1) 11 CLAUDE.md/TASKS.md and 03 TASKS.md translated to English; 11 adds NT-04.3 (A-162 wording) and AC-NT-46. (2) A-342 reworded. (3) Q115 adds A-316; XF-11 trigger adds Complete; XF-11.3 before XF-11.4; Q120 before Q125. (4) 09 TR-16 split into TR-16.1/TR-16.2; AC-VN-45 split into AC-VN-45 (T05-9) and AC-VN-46 (T09-13). (5) AC-CC-13, AC-CC-29, AC-IN-12 reworded to API/contract level; end-to-end ACs AC-BK-75 (T08-13), AC-IN-33 (T14-1), AC-FB-35 (T10-7), AC-EV-62 (T07-17). (6) A-335 redaction for single-client export, Q119. (7) A-318: excluded stop fixed at its manual index; later estimates computed skipping its legs, flagged partial. (8) A-314: restrictive-practice use recordable from a Picked up stop before check-in; Q125. (9) A-368 under-18 client warning; XF-09.3. (10) T16-8, T16-9 ACs AC-EX-23, AC-EX-24. No disagreements. |

---

## 1. Purpose and how to read
- **Purpose:** root index of the OutingCo requirement set. An internal web platform for staff: register clients, manage venues and risk assessments, schedule sessions, take bookings (incl. waitlist and cancel), plan pick-up routes, record attendance/feedback, send approved emails to groups.
- **Sources:** `docs/requirements/SYSTEM_REQUIREMENTS.md` (consolidated system requirements, incl. "Appendix: original spec excerpt" keeping spec v1.0 fields/lengths/wording) together with root `CLAUDE.md` and the feature files. The original spec v1.0 lives only in that appendix. Whenever this document or a feature file differs from the original spec, an A-xx or XF-xx must explain why.
- **Requirements only:** no DB schema, API, framework or UI component.
- **Reading order:** Glossary (§2), Roles/Permissions (§3), GEN/NF (§4), XF (§5), interim decisions (§6), A-xx (§7), Q-xx (§8), then feature files (§9).
- **Priority on conflict:** SYSTEM_REQUIREMENTS.md (incl. original spec appendix) > interim decisions (§6) and XF > feature files. A feature file must not resolve a cross-feature conflict itself; it must propose an addition to root.

---

## 2. Glossary
| Term | Definition |
|---|---|
| Staff user | Internal user who logs in (§3.1). A client is **not** a user. |
| Login account | How a staff user logs in: Local (password) or Microsoft (SSO). A user may have several login accounts. |
| Role / Permission | Permission = `Resource / Feature / Action`. A role is a named set of permissions. Effective permissions are the union of all assigned roles (UM-10). |
| Scope Own / All | Record-level scope (interim assumption A-25, pending Q15). Own = only records tied to the user (clients they manage, routes they drive). All = everything. |
| Client | Outing participant. Does not log in. Has exactly one case manager. |
| Case manager | Staff user responsible for a group of clients (CL-02). |
| Event | Outing type (e.g. "Bowling"). |
| Session | One concrete occurrence of an Event, with a date and venue. Clients are booked onto sessions. |
| Booking | One client on one session. |
| **Active booking** | Booking whose status is not Cancelled **and** not soft deleted. Used by BK-02. |
| **Open booking** | Booking with status Confirmed or Wait-listed (and not soft deleted). Used by EV-06/XF-01. |
| Freed place | A Confirmed place released by cancel, soft delete or a Max participants increase (BK-07, A-06, A-12). |
| Short-notice | (R8) Flag on a Confirmed booking cancelled by the client/representative less than the organisation's notice period (default 7 days) before the reference point A-38, or marked Absent as client no-show / cancelled on the day; the applied period is stored (A-300, A-301, A-313; pending Q1, Q100). |
| Cancellation initiator | Who initiated a cancellation: Client/representative, Provider, Other (A-301). Cascades are Provider. |
| Support item | NDIS support item number and unit carried by a service price, event/session and copied to the booking; informational, no claiming (A-304, A-305). |
| Venue timezone | Australian IANA timezone of a venue; all date/time rules of its sessions use it (A-306). |
| Credential | A screening check or qualification of a staff user (e.g. NDIS Worker Screening Check, WWCC, driver licence, first aid, CPR) with number, expiry and verification (12). |
| Compliant | A staff user holds a valid (Verified, not revoked, not expired on the session's local date) credential of every required type for a kind: Driver, Support worker, Team leader (A-321, A-328). |
| Rostered / counting / required staff | Rostered: staff with a roster entry on a session (15). Counting: rostered, not removed, Active, compliant, and not driving an In progress route of the session at Start (A-317). Required: staff needed by the group ratio and per-client 1:1/2:1 needs (A-350). |
| Care information / care summary | Structured, non-clinical client support information (13); the care summary is the restricted view for staff running an outing (CC-06). |
| Consent current | A consent of a type with status Given, recorded on or before date D, not expired on D (A-331). |
| Progress note | Versioned case note on a feedback entry (10 FB-04, A-312). |
| Incident / Reportable incident / Became aware at | Incident: an event recorded in 14. Reportable: classified in a category of A-340 with a notification deadline. Became aware at: when the reporter became aware; deadlines run from it (A-346). |
| Work record | A staff member's actual times, breaks, travel and km for a session or route (15 §3.5). |
| Vehicle | Provider, hired or staff private vehicle with seats, wheelchair spaces, rego and insurance expiry (15). |
| Waitlist position | Contiguous 1..n order of Wait-listed bookings in a session (A-12). |
| Venue | Place where an outing happens, may link to the global catalogue (VN-02). |
| **Current assessment** | Venue risk assessment that is Published, not deleted, Active, and `Valid until ≥ session date`. If several, the one with the latest Published at (A-26, pending Q29). Empty Valid until means no expiry (A-50, pending Q6). Without a session context (e.g. viewed from the venue, VN-04) compare against today. |
| Template version / parent | Version: same template, version +1 when a used template is edited (RA-03). Parent: source template a new template was copied from (RA-02). |
| Route | A driver's pick-up plan for a session. |
| Stop | One client on a route. A client has at most one stop on a route (A-31: at most one stop across all routes of the same session). |
| Email group | Named group of staff users, used as recipients of session emails. |
| Session email | Email tied to a session, goes Draft → Approved → Sent/Failed. |
| **Active / Inactive** | Active flag (GEN-03). Inactive records still appear in history but cannot be chosen for new work. Not the same as soft delete. |
| **Soft delete** | GEN-02: record hidden from every screen/list, direct access returns "not found", kept for history/audit. No physical deletion (see Q17). |
| Assigned new work | Any of the following new assignments: case manager of a new or reassigned client, driver of a route, member of an email group, approver of a session email, **roster entry on a session**, owner of a private vehicle used on a route (XF-02, XF-08). |
| **Admin** (for lockout purposes) | Staff user that is Active, not deleted, has ≥1 non-deleted login account, and has at least the effective permissions: `Role / Roles & permissions / Grant, Assign`; `User / Staff users / Create, Edit, Deactivate`; `User / Login accounts / Create` (names match seed §3.2) (A-48). |
| Overdue session | Published session past its date that has not been Started (A-08). |

Status names are always written in English exactly as in the spec: Draft, Published, In progress, Completed, Cancelled, Confirmed, Wait-listed, Attended, Absent, Optimised, Pending, Picked up, Skipped, Approved, Sent, Failed. R8 adds: Unverified, Verified, Revoked (credential); Given, Refused, Withdrawn, Not recorded (consent); Submitted, Under review, Closed, Voided (incident); Rostered, Started, Removed (roster entry); Submitted, Approved (work record; Draft shared).

---

## 3. Roles and default permission matrix (seed)
Roles and permissions are **configurable** (UM-06..UM-10). The table below is only the **default seed** at system initialisation. The permission list is system-defined (UM-07): each feature file declares its permissions as `Resource / Feature / Action`, and root aggregates them here. When a feature file adds or changes a permission, this table must be updated.

### 3.1 Default roles
| Role | Description (per spec §1) |
|---|---|
| Administrator | Manages staff users, login accounts, roles, permissions, service prices, email templates, email groups |
| Case manager | Responsible for clients. Registers clients and books them onto outings |
| Outing coordinator | Events/sessions, venue choice, bookings, attendance, routes, session emails |
| Risk assessor | Risk assessment templates, venue risk assessments |
| Driver | Views assigned routes, records pick-ups |
| Approver | Approves session emails |
| Client | **Not a login role.** Data only. |

### 3.2 Permission seed
Legend: C=Create, V=View/List, E=Edit, D=Delete, X=Deactivate, plus specific actions. (Own) = Own scope per A-25.

| Resource / Feature | Actions | Admin | Case mgr | Coordinator | Risk assessor | Driver | Approver |
|---|---|---|---|---|---|---|---|
| User / Staff users | C V E X D | all | V | V | – | – | – |
| User / Login accounts | C V D | all | – | – | – | – | – |
| Role / Roles & permissions | C V E D, Grant, Assign | all | – | – | – | – | – |
| Client / Profiles | C V E X D, Reassign | all | C V E X (Own; on create can only assign self as case manager); Reassign: no | V (All) | – | V (Own: clients on own routes) | – |
| Client / Sensitive data (personal, emergency contact) | View | all | V (Own) | V (All) | – | V (Own) | – |
| Price / Service prices | C V E X D | all | V | V | – | – | – |
| Venue / Venues | C V E D, X, Sync | all | V | C V E X | V | V | – |
| RiskTemplate / Templates & questions | C V E X D | V | – | V | all | – | – |
| RiskAssessment / Assessments | C V D X, Answer, Publish (X per A-70) | V | – | V | all | – | – |
| Event / Events | C V E D | V | V | all | – | – | – |
| Session / Sessions | C V E D, Publish, Start, Complete, Cancel | V | V | all | – | V (Own) | V |
| Booking / Bookings | C V E D, Cancel, Promote | V | C V E, Cancel (Own) | all | – | – | – |
| Booking / Attendance | Check-in, Check-out, Mark absent (incl. editing check-in/out and Absence reason) | – | – | all | – | – | – |
| Route / Routes & stops | C V E D, Optimise, Start, Pick-up, Skip stop | V | – | all | – | V, Start, Pick-up, Skip stop (Own) | – |
| Feedback / Feedback | C V E D, Edit after Completed | all | V (Own) | C V E D | – | – | – |
| Notification / Email templates | C V E D | all | – | V | – | – | – |
| Notification / Email groups | C V E D, Manage members | all | – | V | – | – | V (A-161) |
| Notification / Session emails | C V E D, Approve, Send, Retry | V | – | C V E D, Send, Retry | – | – | V, Approve |

Notes:
- `Booking / Attendance` has no View action. Admin sees attendance data through `Booking / Bookings / View`.
- The Deactivate (X) action covers both deactivate and reactivate (A-51).
- Creating a client needs both `Client / Profiles / Create` and `Client / Sensitive data / View` (Email is required and sensitive) (A-57).
- `Feedback / Edit after Completed` is deliberately seeded for Administrator only. A coordinator who needs to edit after Completed must be granted it by an admin (A-32, pending Q14).
- The seed is an interim assumption (A-25, pending Q15). Feature files may propose adjustments, recorded in the root Revision log.
- Sensitive fields (NF-02, CL-03, CL-04): each feature must list exactly which fields are sensitive and which permission may view them (per `docs/requirements/SYSTEM_REQUIREMENTS.md`). Drivers/coordinators need emergency contact, address and phone while running an outing.

### 3.3 R8 seed additions
New default roles: **Support worker** (staff rostered to sessions; A-351) and **Incident reviewer** (classifies incidents and records Commission notifications; A-341). New permissions are added to the system catalogue by each feature's first task; the one-off R8 seed (T12-0, A-367) creates the two roles where absent and grants the R8 rows below to Administrator and the R8 seed roles, on new **and** existing installations, without touching custom roles or previously removed grants (A-211).

"Own-rostered" = sessions the user is rostered to, from 2 days before the session date until 2 days after it is Completed (A-332).

| Resource / Feature | Actions | Admin | Case mgr | Coordinator | Risk assessor | Driver | Approver | Support worker | Incident reviewer |
|---|---|---|---|---|---|---|---|---|---|
| Worker / Credential types | C V E X D | all | – | V | – | – | – | – | – |
| Worker / Credentials | C V E D, Verify | all | – | V | – | – | – | – | – |
| Client / Profiles | View | (unchanged) | (unchanged) | (unchanged) | – | (unchanged) | – | V (Own-rostered) | – |
| Client / Sensitive data | View | (unchanged) | (unchanged) | (unchanged) | – | (unchanged) | – | V (Own-rostered; for emergency contacts) | – |
| Client / Care information | View, Edit | all | V E (Own) | V (All) | – | V (Own, A-66) | – | V (Own-rostered) | – |
| Client / Consents | View, Edit | all | V E (Own) | V (All) | – | V (Own) | – | V (Own-rostered) | – |
| Booking / Bookings | View | (unchanged) | (unchanged) | (unchanged) | – | – | – | V (Own-rostered) | – |
| Booking / Attendance | Check-in, Check-out, Mark absent, Record restrictive practice use | – | – | all | – | – | – | all (Own-rostered) | – |
| Incident / Incidents | Create | yes | yes | yes | – | yes | – | yes | yes |
| Incident / Incidents | View | All (incl. Drafts) | non-Draft involving own clients | All non-Draft | – | own reports | – | own reports | All non-Draft |
| Incident / Incidents | Edit (amend), Classify, Record notification, Close | yes | – | – | – | – | – | – | yes |
| Incident / Incidents | Void | yes | – | – | – | – | – | – | – |
| Session / Sessions | View | (unchanged) | (unchanged) | (unchanged) | – | (unchanged) | (unchanged) | V (Own-rostered) | V |
| Session / Sessions | Start with ratio override (requires Start) | yes | – | yes | – | – | – | – | – |
| Session / Staffing | View, Roster | V | V | all | – | V (Own) | – | V (Own) | – |
| Vehicle / Vehicles | C V E X D | all | – | C V E X | – | V | – | – | – |
| Work / Work records | Record own, View, Edit, Approve, Return | V | – | all | – | Record own, V (Own) | – | Record own, V (Own) | – |
| Export / Attendance, Staff work, Credential, Care, Migration, Access log datasets | Run | all (Care also needs Care information View All, A-361) | – | – | – | – | – | – | – |
| Export / Incident register | Run | yes | – | – | – | – | – | – | yes |

Notes: the reporter of an incident always views and edits their own Draft; Drafts are otherwise visible only to Administrators (A-315). Every staff user views their own credentials read-only (12 WS-07). Care information View is separate from `Client / Sensitive data / View` (A-332). Viewing care information, client sensitive data, progress notes and incidents is view-audited (A-307).

---

## 4. Canonical interpretation of GEN-01..09 and NF-01..05
Feature files **only reference** these items, never copy them. They record only exceptions or feature-specific application.

| ID | Canonical interpretation |
|---|---|
| GEN-01 | Every record automatically stores created by/at and last changed by/at. Every status change, cancel, delete, deactivate, approve and send must be traceable to who and when. |
| GEN-02 | Delete = soft delete. The record is hidden from every list/screen, direct access returns "not found" (GEN-06). Historical records referencing it still show the stored name/value. Delete may be **blocked** while the record is referenced (XF-03). Conflict with the legal right to erasure: Q17 (blocking). |
| GEN-03 | Active flag applies to: users, clients, service prices, venues (A-24), templates, assessments, credential types and vehicles (R8). Inactive: still shown in lists/history (marked), **cannot be chosen for new work**, existing references stay (A-23). Deactivate and reactivate are both allowed (A-51). |
| GEN-04 | Every list is paginated and sortable. No general search/filter (Q30). Child lists are filtered by parent context (A-42). |
| GEN-05 | View permission shows the full record detail, except sensitive fields requiring a separate permission (NF-02). |
| GEN-06 | Missing records, soft deleted records, **and records the user may not view** all return the same "not found" message, never revealing existence (A-41). If the user may view the record but lacks permission for an action on it, the action is refused with "permission denied" (distinct from "not found") (A-52). Deliberate exception to A-41: the current assessment indicator (yes/no, Valid until) is shown to anyone with Session View or Venue View; the shared wording when absent is "No current assessment" (A-71). |
| GEN-07 | Validate before saving: required, length, format, time relations (end > start). Report specific errors per field. Lengths exactly per spec. |
| GEN-08 | Every action is permission-checked server-side, not merely hidden in the UI. Own/All scope may apply (A-25, Q15). |
| GEN-09 | Address consists of street number, address line, city, state, postcode, country. When an address is entered, address line, city, postcode, country are required (A-39). If the address is optional (e.g. client) it may be left entirely empty. Lengths: street number ≤10, address line ≤255, city ≤100, state ≤100, postcode ≤10, country 2 characters; applies to 04, 05, 09 (A-152). Country is ISO 3166-1 alpha-2, not limited to AU/GB. |
| **Uniqueness** | Uniqueness counts only **non-soft-deleted** records. Exception: user email and Microsoft External ID are globally unique, including deleted records (A-19). Uniqueness applies on both create and edit. Emails are trimmed and compared case-insensitively. Applies to user email, login email and Microsoft account matching (A-19, A-40). |
| **Timezone** | (R8, A-306) An organisation default timezone plus a timezone per venue (Australian IANA zones). All date/time reference points of a session (registration close, short-notice, check-in, overdue, Start session per A-49, incident deadlines, credential/consent validity on the session date) use the session's venue timezone; the organisation timezone applies when no venue is set (A-36 refined, pending Q18, Q103). |
| **Currency** | One currency configured for the organisation. Prices have 2 decimals, max 9,999.99 (A-37, pending Q19). No invoicing in v1 (Q10). |
| NF-01 | Passwords stored securely, never shown. Microsoft SSO supported. Every action permission-checked. Password policy/MFA: Q24. |
| NF-02 | Client personal data and emergency contacts are shown only to authorised staff. |
| NF-03 | Audit exists (GEN-01). No physical deletion (GEN-02, pending Q17). |
| NF-04 | Lists paginated/sortable, clear validation messages. |
| NF-05 | One web app, its own DB, deployable as containers. (Platform constraint, not design.) |

---

## 5. Cross-feature Rules (XF)
| ID | Rule | Owner | Affected | Trigger |
|---|---|---|---|---|
| XF-01 | Cancel session cascade | 07 | 08, 09, 11 | Session moves to Cancelled |
| XF-02 | Inactive/deleted user holding duties | 03 | 04, 09, 11, 12, 14, 15 | Deactivate/delete user, delete role, remove role |
| XF-03 | Delete/deactivate of a referenced record | Root (applied per feature) | 04, 05, 06, 07, 08, 09, 10, 11, 12, 13, 14, 15 | Delete/deactivate client, venue, event, session, price, booking, template, assessment, email group, email template |
| XF-04 | Booking changes affecting stops and feedback | 08 | 09, 10 | Delete booking, cancel booking (stop per XF-04.2), Attended ↔ Absent |
| XF-05 | Editing a Published session; venue changes affecting sessions | 07 | 05, 08, 09, 11 | Edit date/venue/Max participants/Start time/End time of a Published session; Publish session (inactive venue); venue address change (05) |
| XF-06 | Waitlist promotion | 08 | 07 | Freed place |
| XF-07 | Complete session | 07 | 08, 09, 10 | Session moves to Completed |

### XF-01 Cancel session (EV-06)
- XF-01.1 Every open booking (Confirmed, Wait-listed) becomes Cancelled. Cancelled by = the person cancelling the session, reason = "Session cancelled" (plus any typed reason), **short-notice = No**. No waitlist promotion (A-01).
- XF-01.2 Cancel is **blocked** while the session has an In progress route. Draft/Optimised routes of the session are **soft deleted** (audit reason "Session cancelled"). Completed routes are kept as history (A-02, pending Q11).
- XF-01.3 After cancelling, the system **suggests** the coordinator open the session email compose form for that session. No record is created automatically. The email is saved (Draft) only once the coordinator has chosen at least 1 email group. The coordinator may skip the suggestion (A-03, pending Q12).
- XF-01.4 Draft/Approved session emails of a Cancelled session can still be sent, with a warning about the session status (A-04).
- XF-01.5 Attended/Absent bookings are unchanged (they only exist while the session is In progress, and an In progress session cannot be cancelled per lifecycle §7.2).

### XF-02 Inactive/deleted user
- XF-02.1 Deactivating/deleting a user revokes their existing sessions; no login account can log in (UM-05). Per Q80 (Decided, user): each service verifies tokens locally. Let T be when the operator receives the success result: at identity-service every request starting after T is refused and the session cannot refresh tokens; at other services revocation propagates via an asynchronous notification and takes effect at the latest for every request starting after T + X, X = short access token lifetime, default 10 minutes (A-205, A-215, A-218; value of X pending Q91). Requests started before T complete.
- XF-02.2 An inactive user cannot be chosen for "assigned new work" (Glossary).
- XF-02.3 Case manager: deactivation allowed, with a warning showing the number of clients they manage. Clients keep their case manager and show a "case manager inactive" flag. **Delete is blocked** until all clients are reassigned (A-21). "Clients managed" (the warning count and the blocking condition) counts every **non-deleted client, including inactive ones**.
- XF-02.4 Inactive or deleted driver on a Draft/Optimised route: the route cannot be Started; the driver must be changed.
- XF-02.5 Inactive/deleted email group members are skipped when sending. If the total number of valid recipients is 0, sending is refused (A-22).
- XF-02.6 Lockout: **every** action bringing the Admin count (Glossary) to 0 is blocked, including: deactivate/delete user, delete login account, removing a role from a user (incl. by someone else), delete role, removing from a role (UM-08) any permission in the Admin minimum set. Under concurrency, check and execution must be atomic: the Admin count must never reach 0. Additionally, users cannot remove their own admin rights nor deactivate/delete themselves (A-48). Note: deleting the last login account of the last admin can also cause lockout. Details in file 03.
- XF-02.7 Deleting a role that is assigned: show a warning (number of affected users). Users lose the corresponding permissions under the same bound as XF-02.1: immediately at identity-service, at the latest after T + X at other services (A-205). This applies to every change of effective permissions (remove role, remove permission, delete role). If the action violates XF-02.6 it is blocked.
- XF-02.8 (R8, A-319) Deactivated or deleted user and R8 data: future roster entries are flagged and not counted toward ratios (15), the session shows a warning; private vehicles they own become non-selectable for routes; their credentials stay for history/export (12); their Draft/Submitted work records can be submitted/approved by a coordinator (15); incidents they reported continue normally (14). Delete user is not blocked by these records.

### XF-03 Delete/deactivate while referenced
| Record | Deactivate | Delete |
|---|---|---|
| Client | Allowed. Existing future bookings are kept (A-23, A-65) | Blocked while any **active booking** (Glossary: Confirmed, Wait-listed, Attended, Absent; Cancelled excluded; not deleted) exists on a session not Completed/Cancelled. After deletion: existing feedback stays in history with the stored name, read-only; no new feedback for the deleted client; the case manager's FB-03 no longer shows the deleted client (GEN-02) (A-154) |
| Venue | Allowed (A-24). A Draft session holding an inactive venue cannot be Published; the venue must be changed (A-150) | Blocked while a non-deleted session not Completed/Cancelled (Draft, Published, In progress) uses the venue. After deletion: the venue's assessments stay in history, are no longer current, drafts cannot be answered/Published (A-102, A-109, A-153) |
| Event | n/a | Blocked while it has a (non-deleted) session |
| Session | n/a | Delete allowed only when the session is Draft **and** has no (non-deleted) booking, route or session email. Otherwise use Cancel (XF-01). History is not cascaded (A-45) |
| Email group | n/a | Blocked while it is a recipient of a Draft/Approved/Failed session email. Sent emails still show the group name in history (A-46) |
| Email template | n/a | Allowed. Session emails created from the template keep their subject/body. A deleted template cannot be chosen for new emails (A-47) |
| Service price | Allowed. Old bookings keep the copied amount (CL-06) | Allowed. Old bookings keep the copied amount |
| Booking | n/a | Per A-15 (see XF-04) |
| Template | Allowed. Old assessments keep the questions of the version used (RA-03). Draft assessments using this template can still be answered and Published (A-44) | Soft delete allowed, even for used templates. History unchanged. Draft assessments on a deleted template **cannot be Published** and must be recreated with an active template. Child templates keep the parent reference, showing the parent as "deleted" (A-44) |
| Assessment | Allowed. An inactive assessment is no longer current | Allowed. If it is the current assessment, a warning is shown before deletion. After deletion, RA-13 is re-evaluated and warns for Draft/Published sessions using that venue (A-44) |
| User | XF-02 | XF-02 |
| Vehicle (R8) | Allowed; not selectable for new routes | Blocked while assigned to a route in Draft, Optimised or In progress (15 §4.3) |
| Credential type (R8) | Allowed; no longer required or selectable | Allowed; credentials keep the stored type name (12) |
| Credential (R8) | n/a (use Revoke) | Soft delete allowed; kept for retention (A-308) |
| Incident (R8) | n/a | Never deleted; Administrator may **Void** with reason (A-344) |
| Care item (R8) | n/a | Soft delete with history (13, A-308) |
| Consent (R8) | n/a | Never deleted; status changes only, history kept (13 §4) |
| Roster entry (R8) | n/a | Removed only before actual start (15 §4.1) |
| Work record (R8) | n/a | Only Draft can be deleted; Submitted/Approved never (15 §4.2) |
| Public holiday (R8) | n/a | Allowed; deadlines already computed are not recomputed (A-345) |

### XF-04 Booking → stop/feedback
- XF-04.1 Delete booking (soft) = correcting a data entry mistake. Allowed only when the booking is Confirmed/Wait-listed **and** has no stop/feedback (A-15, pending Q25).
- XF-04.2 Applies only to manual **cancel** of a booking (deleting a booking with a stop is always blocked per XF-04.1; the cascade cancel from 07 handles routes per XF-01.2). Booking cancelled while the client already is a stop (A-16, A-175; Q44 Decided-interim):
  - Pending stop on a Draft/Optimised route: stop removed, Order compacted; an Optimised route returns to Draft.
  - Pending or Picked up stop on an In progress route: cancel **blocked**, message names the route.
  - Skipped stop (any route status) or any stop on a Completed route: cancel allowed, **stop kept**, route unchanged. This is a historical exception to TR-02 (stop pointing to a Cancelled booking).
- XF-04.3 Attended → Absent when feedback exists: blocked; the feedback must be deleted first (A-17).

### XF-05 Editing a Published session
- XF-05.1 Max participants cannot drop below the current Confirmed count. Increasing Max participants is handled as a freed place (XF-06) (A-06).
- XF-05.2 Date/venue change: show a warning and suggest opening a session email (as XF-01.3). A venue **or date** change must re-check RA-13 (current assessment evaluated against the session date). Optimised routes of the session return to Draft because old pick-up times are no longer valid. Blocked if a route is In progress.
- XF-05.3 Venue address change (edit or sync): Optimised routes of sessions not Completed/Cancelled using the venue return to Draft; In progress routes only get a warning (A-151).
- XF-05.4 Publishing a session with an inactive venue is blocked; the venue must be changed (A-150, pending Q37). Sessions Published before the venue was deactivated stay as is and Start normally (A-24).
- XF-05.5 Changing the Start time of a Published session: handled like XF-05.2 (blocked when a route is In progress; warn and suggest an email; Optimised routes back to Draft; the short-notice reference A-38 shifts to the new time for later cancels, stored flags are not recomputed; Registration closes must remain valid A-82). RA-13 is not re-checked. Changing only End time: not blocked, routes not sent back to Draft, only warn and suggest an email (07 BR-Time, A-98).

### XF-06 Waitlist promotion (BK-07)
- XF-06.1 Triggers: cancelling a Confirmed booking, soft deleting a Confirmed booking, capacity increase. Promotion only while the session is still Published (A-12).
- XF-06.2 Interim mode: **manual** (A-14, pending Q2). No notification to the client (Q8).
- XF-06.3 While the waitlist is not empty, new bookings always go to Wait-listed (A-13).
- XF-06.4 The Confirmed count **never** exceeds Max participants, even when two staff act concurrently.

### XF-07 Complete session
- XF-07.1 Complete is refused while Confirmed bookings remain unprocessed (they must be Attended or Absent) (A-07, pending Q13).
- XF-07.2 Wait-listed bookings automatically become Cancelled with reason "Session completed", short-notice = No.
- XF-07.3 After Completed: attendance is locked. Feedback per A-32.
- XF-07.4 Routes (Q41 Decided-interim, A-177): Complete is **blocked** while the session has an In progress route (message names the route). On successful Complete: Draft/Optimised routes are soft deleted (audit "Session completed"); Completed routes are kept.

### 5.1 R8 cross-feature rules
| ID | Rule | Owner | Affected | Trigger |
|---|---|---|---|---|
| XF-08 | Credential gate for assigned work | 12 | 07, 09, 15 | Assign driver, roster staff, Start route/session, credential change |
| XF-09 | Care information and consents affect operations | 13 | 07, 08, 09, 15 | Add stop, Optimise, booking, Start session, consent change |
| XF-10 | Incidents vs session/client lifecycle | 14 | 04, 07 | Complete session, delete client |
| XF-11 | Staffing ratio | 15 | 07, 08 | Publish, Start, booking/promote, Complete |
| XF-12 | Exports are read-only snapshots of stored values | 16 | 04, 07, 08, 12–15 | Export run |

- **XF-08.1** "Assigned new work" (XF-02.2) additionally requires compliance (12 WS-04) on the session date: assigning a route driver or rostering a staff member is blocked when not compliant (A-321, A-326).
- **XF-08.2** Start route is blocked when its driver is not compliant on the session date; at Start session non-compliant rostered staff do not count toward the ratio (XF-11.2).
- **XF-08.3** Credential changes never remove assignments automatically; affected future sessions/routes show warnings (12 WS-06).
- **XF-09.1** Transport consent is checked at add stop, Optimise, Start route and vehicle change (09 TR-14.1). Organisation setting Transport consent enforcement = Block or Warn, default Warn until consents are migrated (A-316, Q115, Q118). Block: refused/blocked; Warn: proceeds with warning and audited confirmation. Withdrawal: Pending stops on Draft/Optimised routes removed (Block) or flagged (Warn); In progress routes warned only.
- **XF-09.2** Without current third-party information-sharing consent neither the client's address nor the stop coordinates are sent to external geocoding/routing; the stop is excluded from optimisation and keeps its manual position (A-318; 09 TR-14.3; Q72).
- **XF-09.3** Booking and Start session show non-blocking warnings: missing emergency contact (A-310), overdue care review (A-330), expired restrictive practice authorisation, plan end before session (A-302), client under 18 on the session date while the session's "children/young people attending" flag is No (A-368).
- **XF-09.4** Client support ratio need and wheelchair travel feed staffing (XF-11) and vehicle capacity (A-355).
- **XF-10.1** Complete session is not blocked by non-Closed incidents; a warning lists them.
- **XF-10.2** Delete client is blocked while the client is involved in a non-Closed, non-Voided incident (in addition to XF-03).
- **XF-11.1** Publish: warning when rostered counting staff < staff required at Max participants (A-350).
- **XF-11.2** Start session: blocked when counting staff (Glossary, A-317) < staff required for Confirmed clients; a Coordinator or Administrator with `Start with ratio override` may Start with a mandatory reason; Administrators are notified in-app; audited (A-352, Q130).
- **XF-11.3** Booking/promotion exceeding the rostered ratio on a Published session: warning only.
- **XF-11.4** Complete session warns (does not block) when rostered staff have work records not Submitted (A-359).
- **XF-12.1** Exports contain stored values (copied price and support item, stored short-notice flag and applied notice period), never recomputed; every run is audited and counts as a view of the sensitive data it contains (A-307, A-363).

---

## 6. Interim decisions for direct conflicts
| # | Conflict | Interim decision | Pending |
|---|---|---|---|
| D-1 | §7.2 "Published open until … capacity reached" vs BK-03 (full → waitlist) | A full session is **not** closed. New bookings go to Wait-listed (A-05). Registration close time only closes the registration link (EV-04). Staff can still book after close time while the session is Published. Since the public page is out of scope (A-09), in v1 the Registration closes field is **only stored and validated, it does not block staff bookings** (A-43) | Q28 |
| D-2 | §7.2 Completed = "feedback finalised" vs FB-01 "after session" | Feedback can be recorded when the booking is Attended and the session is In progress or Completed. Editing/deleting after Completed needs the separate permission `Feedback / Feedback / Edit after Completed` (A-32) | Q14 |
| D-3 | TR-06 "skipped with a note" vs §9.2 stop only has Pending/Picked up | Add stop status **Skipped**, note required. A route is Completed when every stop is Picked up or Skipped (A-29) | Q21 |
| D-4 | GEN-03 lists venue as having Active vs §5 has no Active field | Add Active (default true) to venue. Inactive venues cannot be chosen for new sessions (A-24) | Q20 |

---

## 7. Assumption register (A-01..A-218, numbering not contiguous, sorted ascending; A-97, A-144, A-207 withdrawn)
Every self-chosen value in a feature file must point here. No local assumptions. Status: Interim = interim assumption, awaiting an answer.

| ID | Assumption | Feature | Pending Q | Status |
|---|---|---|---|---|
| A-01 | Open booking = Confirmed + Wait-listed. On session cancel they become Cancelled, who = canceller, reason "Session cancelled", short-notice = No, no promotion | 07, 08 | – | Interim |
| A-02 | Session cancel blocked while a route is In progress. Draft/Optimised routes soft deleted. Completed routes kept (XF-01.2) | 07, 09 | Q11 | Interim |
| A-03 | "Prompt notify" = suggest opening the session email compose form, no record auto-created. Draft saved only when the coordinator picks ≥1 group. Can be skipped (XF-01.3) | 07, 11 | Q12 | Interim |
| A-04 | Emails of a Cancelled session can still be sent, with a warning | 11 | – | Interim |
| A-05 | A full session is not closed; new bookings go to Wait-listed | 07, 08 | Q28 | Interim |
| A-06 | Capacity cannot drop below the Confirmed count. Capacity increase = freed place. Date/venue change warns and suggests notifying | 07, 08 | – | Interim |
| A-07 | No Complete while unprocessed Confirmed bookings remain. Wait-listed auto-Cancelled with reason "Session completed" | 07, 08 | Q13 | Interim |
| A-08 | A Published session past its date does not change status automatically; lists show an "overdue" warning | 07 | – | Interim |
| A-09 | v1 only generates a unique registration token. Public page out of scope. File 07 must state whether the token can be regenerated | 07 | Q7 | Interim |
| A-10 | Only Confirmed bookings can be checked in, and only while the session is In progress (interim choice; the "Published on the day" option was rejected so file 08 has a single rule). Check-out needs a prior check-in, check-out ≥ check-in. Mark absent also only while In progress. Absent requires a reason. Absent ↔ Attended editable until the session is Completed | 08 | – | Interim |
| A-11 | Picked up and check-in are independent, not automatic | 08, 09 | Q26 | Interim |
| A-12 | Promotion only while the session is Published. Waitlist positions always contiguous 1..n | 08 | Q2 | Interim |
| A-13 | While the waitlist is not empty, new bookings always go to Wait-listed | 08 | Q2 | Interim |
| A-14 | Promotion is manual, client not notified | 08 | Q2, Q8 | Interim |
| A-15 | Delete booking only when Confirmed/Wait-listed and without stop/feedback | 08 | Q25 | Interim |
| A-16 | Cancel booking: Pending stop on Draft/Optimised route auto-removed, Optimised route back to Draft; Pending/Picked up stop on In progress route blocks; Skipped stop or stop on Completed route kept (XF-04.2, A-175) | 08, 09 | Q44 | Interim |
| A-17 | Attended → Absent blocked when feedback exists | 08, 10 | – | Interim |
| A-18 | Editing a booking cannot change session/client. Rebooking after cancel creates a new record | 08 | – | Interim |
| A-19 | Uniqueness counts only non-deleted records. User email and Microsoft External ID globally unique. Uniqueness also on edit. Emails trimmed and case-insensitive (user email, login email, Microsoft matching). Consequence: a returning employee cannot reuse their old email; mention when asking Q16 | All | Q16 | Interim |
| A-20 | Login email unique per login method among non-deleted accounts | 03 | – | Interim |
| A-21 | Deactivating a case manager allowed with warning, clients show a flag. Delete blocked until all reassigned. Count non-deleted clients incl. inactive | 03, 04 | – | Interim |
| A-22 | Inactive/deleted members skipped when sending. 0 recipients → not sent | 11 | – | Interim |
| A-23 | Inactive clients keep existing future bookings | 04, 08 | – | Interim |
| A-24 | Venue has an Active flag. Delete blocked while a session not Completed/Cancelled (Draft, Published, In progress) uses the venue | 05 | Q20 | Interim |
| A-25 | Add Own/All scope to client, feedback, route permissions (and session/booking when needed) | All | Q15 | Interim, **blocking** |
| A-26 | Current assessment as defined in Glossary. Warn when assigning a venue and on Publish; warn only, never block | 06, 07 | Q29, Q6 | Interim |
| A-27 | An assessment is locked after publish; to change it, create a new assessment. Draft = no Published at | 06 | – | Interim |
| A-28 | Risk score required at publish time, absent while draft. Booking-related only stored, no behaviour yet | 06 | Q4, Q5 | Interim |
| A-29 | Stop has a Skipped status, note required | 09 | Q21 | Interim |
| A-30 | Stop location may be entered manually. No location → cannot optimise | 09 | – | Interim |
| A-31 | Several routes per session allowed. Each client on at most one route of the session. Pick-up direction only | 09 | Q27 | Interim |
| A-32 | Feedback when Attended and session In progress/Completed. Editing after Completed needs a separate permission. At most 1 feedback per booking | 10 | Q14 | Interim |
| A-33 | Editing an Approved email returns it to Draft. Approver ≠ creator and ≠ last content editor (A-168) | 11 | Q22, Q55 | Interim |
| A-34 | Recipient list snapshotted at send. Any failed recipient makes the email Failed. Retry sends only to failed recipients | 11 | Q23 | Interim |
| A-35 | v1 templates have no merge fields/placeholders | 11 | – | Interim |
| A-36 | One timezone for the organisation. **Refined (R8) by A-306:** organisation timezone is the default; session rules use the venue timezone | All | Q18, Q103 | Refined (R8) |
| A-37 | One currency for the organisation | 04, 08 | Q19 | Interim |
| A-38 | Short-notice reference = date + start time; without start time, 00:00 on the session date | 08 | Q1 | Interim |
| A-39 | When an address is entered, address line, city, postcode, country are required. Country ISO 3166-1 alpha-2 | All | – | Interim |
| A-40 | No SSO auto-provisioning. Microsoft login must match an existing login account | 03 | Q24 | Interim |
| A-41 | No view permission → "not found", as for a missing record | All | – | Interim |
| A-42 | Child lists filtered by parent context, no search | All | Q30 | Interim |
| A-43 | Staff can book after Registration closes while the session is Published. v1: Registration closes is only stored and validated, does not block staff bookings | 07, 08 | Q28, Q7 | Interim |
| A-44 | Template/assessment: a draft assessment on an inactive template can still be answered and Published; on a deleted template it cannot be Published. Child templates keep a reference to a deleted parent. Deleting the current assessment warns, then RA-13 is re-evaluated for Draft/Published sessions | 06, 07 | – | Interim |
| A-45 | Delete session only when Draft and without bookings/routes/session emails. Otherwise use Cancel | 07, 08, 09, 11 | – | Interim |
| A-46 | Delete email group blocked while it is a recipient of a Draft/Approved/Failed email. The block message lists the count and the session emails using the group | 11 | – | Interim |
| A-47 | Delete email template allowed; created emails unchanged | 11 | – | Interim |
| A-48 | Admin = Active user, ≥1 non-deleted login account, at least Role/Roles & permissions/Grant, Assign; User/Staff users/Create, Edit, Deactivate; User/Login accounts/Create. Every action bringing the Admin count to 0 is blocked (incl. delete login account), atomic under concurrency | 03 | – | Interim |
| A-49 | File 07 must state the date precondition for Start session. Interim: Start allowed when today ≥ session date (venue timezone A-306). Early Start blocked; overdue sessions (A-08) may be Started to back-fill attendance. File 08 must state how check-in/out times are recorded when back-filled | 07, 08 | – | Interim |
| A-50 | Empty Valid until → assessment never expires | 06, 07 | Q6 | Interim |
| A-51 | Inactive records can be reactivated | All | – | Interim |
| A-52 | Record viewable but action not permitted → "permission denied" | All | – | Interim |
| A-53 | Staff DOB and Phone have no separate view permission; anyone with `User / Staff users / View` sees them. Every user can view their own profile (name, email, DOB, phone, roles, login accounts without password), read-only | 03 | Q38 | Interim |
| A-54 | A user with no role can still log in and only see their own profile | 03 | – | Interim |
| A-55 | DOB cannot be in the future (staff and clients) | 03, 04 | – | Interim |
| A-56 | A Microsoft login account must have an External ID when created by the admin | 03 | Q24 | Interim |
| A-57 | Sensitive client fields = Email, Address, DOB, Phone, emergency contact; client name is not sensitive. Without Sensitive View only name, client number, case manager, Active are visible. Creating a client needs Create and Sensitive View. Without Sensitive View sensitive fields cannot be edited; edit keeps hidden values. Hidden in the audit trail too, no sorting by sensitive fields | 04 | Q33 | Interim |
| A-58 | Client email and client number are not unique | 04 | Q16 | Interim |
| A-59 | Emergency contact optional (spec does not mark it required) | 04 | Q32 | Interim |
| A-60 | Service price name not unique; price ≥ 0.00 | 04 | – | Interim |
| A-61 | Venue name not unique | 05 | – | Interim |
| A-62 | Venue address required with the A-39 required fields. **Deviates from spec** (§5 does not mark it req) | 05 | – | Interim |
| A-63 | Each catalogue venue links to at most one non-deleted venue | 05 | Q9 | Interim |
| A-64 | Overridden venues are fully skipped on sync (version/Last synced unchanged). No "revert to catalogue" in v1. Manual sync | 05 | Q9, Q36 | Interim |
| A-65 | An inactive client is only blocked from new bookings. All actions on existing bookings (edit, cancel, promote, stop, check-in/out, Absent, feedback) are unaffected. Inactive clients can still be edited and reassigned | 04, 08, 09, 10 | – | Interim |
| A-66 | Driver Own scope = clients with a stop on the driver's own non-deleted routes in Draft/Optimised/In progress. Completed/deleted routes no longer count | 04, 09 | Q15 | Interim |
| A-67 | Entering any emergency contact field requires name and primary phone | 04 | Q32 | Interim |
| A-68 | No user undelete. Deleting a user does not delete login accounts (they stay blocked, login email remains taken). Login accounts cannot be edited in v1 | 03 | Q16 (login email occupancy part only) | Interim |
| A-70 | Add action `RiskAssessment / Assessments / Deactivate` to the seed (Risk assessor) | 06 | – | Interim |
| A-71 | Shared by RA-13 (07) and VN-04 (05). Anyone with Session View or Venue View sees an indicator of whether a current assessment exists, with Valid until (or "never expires"). Details (score, answers, Expert analysis, OutingCo reference, Published at) and the link only with `RiskAssessment / Assessments / View`. Deliberate exception to A-41. Shared wording when absent: "No current assessment" | 05, 06, 07 | – | Interim |
| A-72 | Template Name not unique | 06 | – | Interim |
| A-73 | Multiple choice picks exactly 1 option | 06 | Q4 | Interim |
| A-74 | OutingCo reference max 100 characters (not stated in spec) | 06 | – | Interim |
| A-75 | Risk score computed by the system only, no manual override. Score > 999.99 cannot be Published. May be reversed if Q4 allows override | 06 | Q4 | Interim |
| A-76 | Valid until (if present) must be ≥ the publish date, checked at Publish. Saving a draft checks only the format | 06 | Q6 | Interim |
| A-77 | "Used" is per version: referenced by any assessment (incl. drafts and deleted ones). Only question changes on the latest used version create a new version. Old versions are read-only. Name/Description/Global/Active are template-level; old assessments show current values | 06 | – | Interim |
| A-78 | An Inactive assessment cannot be answered or Published; reactivate first | 06 | – | Interim |
| A-79 | RA-02 copies the questions of the latest version. The source may be Inactive, not deleted. The copy has Global = No, Version = 1 | 06 | – | Interim |
| A-80 | Registration token generated automatically on session create, globally unique (incl. deleted sessions), not editable, not regenerable in v1 | 07 | Q7 | Interim |
| A-81 | Max participants is an integer 1..999 | 07, 08 | – | Interim |
| A-82 | "Registration closes limit" = date + start time; without start time, 23:59 on the session date. Differs from the short-notice reference A-38 (07 BR-Ref) | 07 | Q7, Q28 | Interim |
| A-83 | Actual start/end = moment Start/Complete is performed (not typed), incl. when Starting an overdue session | 07 | – | Interim |
| A-84 | Session cancel reason optional, ≤236 characters; booking reason = "Session cancelled" or "Session cancelled: <reason>" (≤255) | 07, 08 | – | Interim |
| A-85 | No unpublish. A session's event cannot change after creation. Editable scope by status per 07 EV-02.1 | 07 | – | Interim |
| A-86 | Draft sessions may be created with a past Date. End time only entered when Start time exists | 07 | – | Interim |
| A-87 | Event has no Active flag, Name not unique | 07 | – | Interim |
| A-88 | An overdue Published session still accepts new bookings, with a warning, for back-filling | 07, 08 | Q28 | Interim |
| A-89 | Check-in/out times: date must equal the session date (venue timezone A-306), not in the future, check-out ≥ check-in. Today = session date → default to now; today > session date (regardless of when Started) → time required, date fixed to the session date. Not tied to Actual start. No overnight | 08 | – | Interim |
| A-90 | Manual cancel only while the session is Published; reason required; Cancelled is terminal | 08 | Q25 | Interim |
| A-91 | Manual promote only for position 1 (FIFO), only when Confirmed < Max | 08 | Q2 | Interim |
| A-92 | Session, Client, Service price, Price not editable after booking creation | 08 | – | Interim |
| A-93 | No undo of check-in (Attended → Confirmed). Absent → Attended clears absence reason; Attended → Absent clears check-in/out | 08 | – | Interim |
| A-94 | ~~Short-notice: constant 24 hours in v1~~ — replaced by A-300, A-301, A-313 | 08 | Q1 | **Superseded (R8)** |
| A-95 | Case manager Own scope by the client's current case manager: book/edit Note/cancel; list shows only own clients' bookings, BK-10 still totals | 08 | Q15 | Interim |
| A-96 | Delete booking only while the session is not Completed/Cancelled (supplements A-15) | 08 | Q25 | Interim |
| A-98 | Changing Start time of a Published session: blocked when a route is In progress; warn, suggest email, Optimised routes back to Draft (XF-05.5). End time only: not blocked, warn and suggest email only | 07, 09, 11 | – | Interim |
| A-99 | Publishing a session with a past Date is allowed, with an overdue warning | 07 | – | Interim |
| A-100 | Interim risk score formula: score = Σ (weight × normalised score) over answered questions. Yes/No: Yes = 1, No = 0. MC with n options: option i = (i − 1)/(n − 1). Scale: (value − min)/(max − min). Text, Numeric, blank: not counted. Rounded once on the final total, 2 decimals, half-up. Score ≥ 0. Label "interim, pending Q4". When Q4 is settled, Published scores stay unchanged | 06 | Q4 | Interim |
| A-101 | Ties on Published at → the later-created one is current | 06 | Q29 | Interim |
| A-102 | Drafts of an Inactive venue can still be answered and Published. Drafts of a deleted venue cannot | 05, 06 | – | Interim |
| A-103 | MC options must not duplicate (trimmed, case-insensitive). Scale is integer, min < max. Weight ≥ 0 | 06 | – | Interim |
| A-104 | Text answers trimmed; whitespace only = unanswered. Numeric allows negatives, max 2 decimals | 06 | – | Interim |
| A-105 | Category groups ordered by the smallest Order in the group. "No category" group last | 06 | – | Interim |
| A-106 | No assessment Start when the template's latest version has no questions | 06 | – | Interim |
| A-107 | Non-Required questions may be blank at Publish | 06 | – | Interim |
| A-108 | Warn before deleting/deactivating an assessment that is current as of today, or current for any Draft/Published session using that venue | 06 | – | Interim |
| A-109 | Assessments of a deleted venue have no entry point via lists (kept only for audit) | 05, 06 | Q40 | Interim |
| A-110 | Routes created while the session is Draft/Published. **Amended (R8.1):** the driver must be an Active staff user compliant for kind Driver on the session date (XF-08); the Driver role is not required; warn if the user lacks Route View/Pick-up | 09 | Q15 | Interim (amended R8.1) |
| A-111 | Start route when the session is Published/In progress and today = session date (venue timezone A-306). Differs from A-49 (≥ session date) because pick-up needs no back-fill. Overdue sessions cannot Start routes | 09 | Q51 | Interim |
| A-112 | Optimise needs Departure address + time (date = session date), every stop has a Location, session Published or In progress. Re-Optimise from Optimised allowed. Distance km with 2 decimals, duration in minutes. Routing errors keep the previous state | 09 | – | Interim |
| A-113 | Changes to stops/Location/Departure while Optimised send the route back to Draft and clear results. Order contiguous 1..n. Driver change does not reset | 09 | – | Interim |
| A-114 | A route with 0 stops cannot be Optimised/Started. An un-optimised Draft route can still Start using manual Order, without estimates (fallback when routing fails) | 09 | Q71 | Interim |
| A-115 | In progress route: no adding/removing/reordering stops, no driver change. Coordinator may Pick-up/Skip on behalf of the driver | 09 | Q52 | Interim |
| A-116 | Picked up/Skipped are terminal, no undo; confirmation step before saving; Actual pick-up = moment of the action | 09 | Q50 | Interim |
| A-117 | Route auto-Completed when the last stop is processed, records Completed at | 09 | Q21 | Interim |
| A-118 | Delete route only when Draft/Optimised | 09 | Q11 | Interim |
| A-119 | Stop Location, pick-up address, Map link, map/pin screen are sensitive (per Client/Sensitive data/View). Stop note is not sensitive. Map link URL ≤2048. Lat -90..90, long -180..180, ≤6 decimals | 09 | Q33 | Interim |
| A-120 | Engagement level required, interim scale integer 1..5 | 10 | Q3 | Interim |
| A-121 | A feedback's booking cannot change after creation | 10 | – | Interim |
| A-122 | Creating feedback after Completed needs no special permission and has no time limit; only edit/delete need Edit after Completed | 10 | Q14 | Interim |
| A-123 | Default sort of FB-03 history: newest session date first, same date → later start time first, no start time last | 10 | – | Interim |
| A-124 | Observation note does not require Client/Sensitive data/View, only Feedback/View | 10 | Q53 | Interim |
| A-125 | Case manager Own scope = non-deleted clients whose current case manager is the user (04 §2); applies to FB-03 and the per-session feedback list | 10 | Q15 | Interim |
| A-126 | Edit after Completed checked against the session status at save time, not when the form opens | 10 | – | Interim |
| A-127 | Missing feedback does not block Complete session; only an indicator for users with Feedback/View | 07, 10 | Q54 | Interim |
| A-128 | Mark absent and creating feedback on the same booking are mutually exclusive under concurrency | 08, 10 | – | Interim |
| A-129 | Edit/delete via Edit after Completed: audit stores old → new value (or the deleted value) | 10 | – | Interim |
| A-130 | Email template: Layout required; Name unique among non-deleted templates, case-insensitive; templates have no Active flag | 11 | – | Interim |
| A-131 | Email group Name unique among non-deleted groups, case-insensitive; groups may be empty | 11 | – | Interim |
| A-132 | Session emails can be created for sessions in any status (except deleted) | 11 | – | Interim |
| A-133 | Choosing a template copies Layout into Body, Subject empty; no later sync | 11 | – | Interim |
| A-134 | Approver ≠ creator and ≠ last content editor (A-168); no override in v1 | 11 | Q22, Q55 | Interim |
| A-135 | Snapshot de-duplicates users across groups, sends to the staff user's email | 11 | Q23 | Interim |
| A-136 | Failed emails cannot be edited, only Retried or deleted; snapshot keeps history of each attempt; Sent at = latest Delivered time | 11 | Q23 | Interim |
| A-137 | Delete session email = soft delete in every status (per spec NT-07), except while sending | 11 | Q56 | Interim |
| A-138 | Delivered = accepted by the email provider; no bounce tracking | 11 | Q57 | Interim |
| A-139 | Retry: only Failed recipients; recipients now inactive/deleted become Skipped; uses the user's current email; no Failed/Unknown left → email Sent | 11 | Q23 | Interim |
| A-140 | Invalid catalogue data (Name >60, address missing A-39 fields) → import refused, sync leaves the venue unchanged and reports an error | 05 | Q9 | Interim |
| A-141 | Venue no longer in the catalogue: sync leaves data unchanged, keeps the link, reports an error | 05 | Q35 | Interim |
| A-142 | Sync for 1 venue and in bulk. One venue's failure does not stop others. Result report: success / skipped because Overridden / error (name, reason) | 05 | Q9 | Interim |
| A-143 | Overridden = Yes only when an Edit actually changes Name/Address (after trim; case differences count). Deactivate/reactivate do not change Overridden | 05 | Q36 | Interim |
| A-145 | Role name unique among non-deleted roles, trimmed and case-insensitive | 03 | – | Interim |
| A-150 | Publishing a session whose assigned venue is inactive: Publish blocked, venue must be changed (GEN-03 "not used for new work"). Sessions Published before the venue was deactivated stay as is and Start normally (A-24) | 05, 07 | Q37 | Interim |
| A-151 | Venue address change (edit or sync) while a session not Completed/Cancelled has an Optimised route using the venue: route back to Draft; In progress route only warned (differs from XF-05.2: only warns for In progress because sync cannot be blocked) | 05, 07, 09 | – | Interim |
| A-152 | Address component lengths (GEN-09): street number ≤10, address line ≤255, city ≤100, state ≤100, postcode ≤10, country 2 characters | 04, 05, 09 | – | Interim |
| A-153 | Venue deleted: assessments stay in history with the stored venue name, no longer current, drafts cannot be answered/Published; access via the venue returns "not found" | 05, 06 | Q40 | Interim |
| A-154 | Delete client blocked while any active booking (Glossary: Confirmed, Wait-listed, Attended, Absent; Cancelled excluded; not deleted) exists on a session not Completed/Cancelled. After deletion: existing feedback kept in history with the stored name, read-only; no new feedback; FB-03 no longer shows the deleted client | 04, 08, 10 | Q17 | Interim |
| A-155 | ~~v1 does not audit views of sensitive data~~ — replaced by A-307 | 04, 08, 09 | Q31 | **Superseded (R8)** |
| A-160 | Subject, Body, Layout required (spec does not mark them req); every required text field checked non-empty after trim | 11 | – | Interim |
| A-161 | Approver is seeded with `Notification / Email groups / View`, so they see groups, members and emails when approving. No permission exception | 11 | – | Interim |
| A-162 | The system does not inspect Subject/Body content; the compose form reminds not to include sensitive client data, **care information, progress notes or incident details** (R8.1, 13 BR-CC-3) | 11 | Q60 | Interim |
| A-163 | Body/Layout are plain text in v1 | 11 | Q59 | Interim |
| A-164 | An Unknown send result counts as an error for the email status but is not automatically resent on Retry; the coordinator picks manually with a duplicate warning | 11 | Q23, Q57 | Interim |
| A-165 | Approval is bound to the content version the approver saw. Send/Retry/Edit/Delete on the same email are mutually exclusive; no edit/delete while sending | 11 | – | Interim |
| A-166 | Email compose suggestions (XF-01.3, XF-05.2, XF-05.5) only appear when the actor has Session emails/Create | 07, 11 | – | Interim |
| A-167 | Inactive/deleted members still appear in the group with a flag (deliberate exception to GEN-02); admins can remove them | 11 | – | Interim |
| A-168 | "Last content editor" = the last person who edited Subject/Body/Recipients/Template, not the audit "last changed by" | 11 | Q22 | Interim |
| A-170 | Changing a session Date clears the Departure time of Draft/Optimised routes | 09 | – | Interim |
| A-171 | Routes end at the session venue; distance/duration computed to the venue | 09 | Q70 | Interim |
| A-172 | Client address change: Pending stops on Draft/Optimised routes re-geocoded, Optimised route → Draft; In progress/Completed routes unchanged | 04, 09 | – | Interim |
| A-173 | Stop Location not editable while the route is In progress/Completed | 09 | – | Interim |
| A-174 | Departure time or Estimated pick-up after the session Start time: warn, do not block | 09 | – | Interim |
| A-175 | Picked up/Skipped stops are never removed. Cancel booking allowed when the stop is Skipped or the route Completed; blocked when the stop is Pending/Picked up on an In progress route (XF-04.2) | 08, 09 | Q44 | Interim |
| A-176 | A driver has at most 1 In progress route at a time | 09 | – | Interim |
| A-177 | Complete session blocked while a route is In progress; Draft/Optimised routes soft deleted when the session is Completed; an In progress route past midnight can still Pick-up/Skip (XF-07.4) | 07, 09 | Q41 | Interim |
| A-178 | Start route concurrent with session cancel/date change/booking cancel: result equivalent to sequential; never an In progress route on a Cancelled/other-day session, never a Pending stop of a Cancelled booking | 09 | – | Interim |
| A-179 | Stop pointing to a deleted client (only when the booking is Cancelled, stop Skipped or route Completed): show the stored name only | 09 | – | Interim |
| A-200 | Logout ends only the current session; v1 has no "log out everywhere". Logging out an invalid session returns success, not audited | 03 | Q86 | Interim |
| A-201 | Audit: successful login (user, login account, method, time); failed login (login email per A-213, method, time, internal reason; no password); logout of a valid session; session revocation (reason, actor). Failure reasons are not returned to the user. No audit viewing feature | 03 | Q24, Q88 | Interim |
| A-202 | A user may have unlimited concurrent sessions | 03 | Q86 | Interim |
| A-203 | Microsoft matching by External ID only, not email; Microsoft-side errors/cancellation return a generic message | 03 | Q82 | Interim |
| A-204 | Reactivating a user does not restore revoked sessions | 03 | – | Interim |
| A-205 | Session revocation and permission change (T = when the operator receives success): immediate at identity-service for every request starting after T; at other services via asynchronous notification (usually near-immediate), at the latest for every request starting after T + X (A-215). Requests started before T complete | 03 (all) | Q80 (Decided) | Interim |
| A-206 | Session lifetime absolute from login, no extension, no idle timeout, no "remember me". Configurable, default 8 hours; tests may set it shorter | 03 | Q83 | Interim |
| A-208 | Passwords not trimmed, exact match | 03 | Q24 | Interim |
| A-209 | Timing criterion: median response time difference between failed login branches ≤ 50 ms, measured ≥ 50 times per branch | 03 | Q90 | Interim |
| A-210 | External ID is an immutable, unique identifier of the account in the organisation's Microsoft tenant, discoverable by the admin, not an email | 03 | Q82 | Interim |
| A-211 | Seed: bootstrap credential mandatory on first initialisation (missing → clear failure); bootstrap Admin uses Local; re-running does not recreate renamed/deleted roles, removed grants, or recreate/reset the bootstrap Admin; new permissions are added to the catalogue but not auto-granted | 03 | Q84, Q87 | Interim |
| A-212 | Token expired and cannot be refreshed because identity-service is down: refused with "temporarily unavailable, retry"; the session is not ended | 03 (all) | Q80 (Decided) | Interim |
| A-213 | Failed login audit stores the login email field only when it is a well-formed email; otherwise nothing | 03 | – | Interim |
| A-214 | Test data (users, roles, grants, Microsoft accounts) exists only in the test environment, not in the production seed | 03 | – | Interim |
| A-215 | X = maximum revocation/permission change delay at other services = short access token lifetime; configurable, default 10 minutes (suggested 5–15 minutes); test environments may set it shorter | 03 (all) | Q91 | Interim |
| A-216 | Access token refreshed automatically without user action; never beyond the absolute session limit A-206; refused if the session is revoked/expired | 03 | Q83 | Interim |
| A-217 | identity-service being down does not make other services refuse requests with a valid access token; only login or token refresh are affected | 03 (all) | – | Interim |
| A-218 | Other services apply the latest revocation/permission state received; lost notifications never exceed the X bound | 03 (all) | – | Interim |

**R8 supersession notes:** A-94 (24-hour short-notice) is superseded by A-300/A-301/A-313. A-155 (no view audit) is superseded by A-307. A-36 is refined by A-306. A-59 stays (emergency contact optional) but A-310 adds warnings. A-110 amended (driver must be compliant, XF-08). A-124 stays for the observation note; progress notes follow A-312. A-351 driver counting moved to A-317; A-352 revised.

### 7.1 R8 assumption register (A-300..A-368)
All regulatory statements are from secondary sources and are **interim pending stakeholder/legal verification**.

| ID | Assumption | Feature | Pending Q | Status |
|---|---|---|---|---|
| A-300 | Short-notice = manual cancellation of a Confirmed booking initiated by the client/representative when (reference point A-38 − cancel time) < notice period, measured as days × 24 elapsed hours; also Absent with category no-show/cancelled on the day (A-313). Notice period is an organisation setting, default 7 days (NDIS Pricing Arrangements and Price Limits 2025-26, secondary source; "clear days" wording and any longer tier pending Q100). Applied period stored on the booking; flags never recomputed. Provider/Other initiated, Wait-listed and cascades = No. Supersedes A-94 | 08, 16 | Q1, Q100 | Interim |
| A-301 | Manual cancel requires Cancellation initiator (Client/representative, Provider, Other); cascades store Provider | 08, 16 | Q100 | Interim |
| A-302 | Client Funding type (NDIS/Other); NDIS participant number exactly 9 digits, required when NDIS, unique among non-deleted clients; plan management type (NDIA-managed/Plan-managed/Self-managed), plan manager name+email required when plan-managed; plan start/end optional, end ≥ start; plan end before session date warns at booking | 04, 08, 16 | Q101 | Interim |
| A-303 | Client number is an optional internal provider reference (≤20), distinct from the NDIS number, not unique (A-58) | 04 | Q16 | Interim |
| A-304 | Service price may carry an NDIS support item number (format NN_NNN_NNNN_N_N), unit (Hour/Each/Day) and category text; prices remain informational, no per-state/zone price-limit enforcement, no claiming | 04, 08 | Q102 | Interim |
| A-305 | Event default and session support item/unit; booking copies support item and unit (price's own first, else session's) and never changes it | 07, 08 | Q102 | Interim |
| A-306 | Organisation default timezone plus venue timezone (Australian IANA zones incl. non-DST Brisbane/Perth/Darwin); session rules use the venue timezone; exports carry offsets | 05, 07, 08, 12, 14, 15, 16 | Q18, Q103 | Interim |
| A-307 | Views of client sensitive data, care information, consents, progress notes and incidents are audited (who, when, record, context), including inclusion in exports; no audit-viewing screen, log exportable by Administrator. Supersedes A-155 | 04, 08, 09, 10, 13, 14, 16 | Q31, Q88, Q107 | Interim |
| A-308 | Client records, attendance, progress notes, incidents, credentials and work records are retained at least 7 years after the client's last service (or staff's last work) before any destruction/de-identification; v1 never physically deletes | All | Q17, Q106 | Interim |
| A-309 | Hosting and backups in Australia; no client data sent offshore except through consented third parties (XF-09.2) | All | Q104 | Interim |
| A-310 | Emergency contact stays optional on the client (A-59) but its absence warns at booking and session Start | 04, 08, 13 | Q32 | Interim |
| A-311 | Booking Absence category, Absence reason, Note and restrictive practice use records are shown only with Client / Sensitive data / View (in scope) or Booking / Attendance permission; views audited | 08 | Q43 | Interim |
| A-312 | Feedback has an optional Progress note ≤4000 (case note) distinct from Observation note; versioned on edit; requires Feedback View + Sensitive data View; view-audited; edit/delete after Completed needs Edit after Completed; Support worker cannot author in v1 | 10 | Q53, Q105 | Interim |
| A-313 | (R8.1) Absence category required on Mark absent: Client no-show / Client cancelled on the day / Provider-related / Other. The first two set short-notice = Yes with the applied period; the others No; re-evaluated on category change; reset on Absent → Attended | 08, 16 | Q100 | Interim |
| A-314 | (R8.1, R8.2) Uses of restrictive practices during outings are recorded on Attended bookings or from a Picked up stop before check-in (type, authorised Y/N prefilled from 13, start/end, staff, description) and exported for the provider's monthly reporting; unauthorised uses prompt an incident | 08, 13, 14, 16 | Q125 | Interim |
| A-315 | (R8.1) Incident Drafts are visible only to their reporter and Administrators; "View All" covers non-Draft incidents | 14 | – | Interim |
| A-316 | (R8.1) Organisation setting Transport consent enforcement = Block / Warn, default Warn until consents are migrated; checked at add stop, Optimise, Start route, vehicle change; Warn confirmations audited | 09, 13 | Q115, Q118 | Interim |
| A-317 | (R8.1) Counting staff = rostered entries not Removed, user Active, compliant on the session date, excluding a Driver entry whose user is driving an In progress route of the session at Start. Supersedes the driver part of A-351 | 15, 07 | Q131 | Interim |
| A-318 | (R8.1, R8.2) Without current information-sharing consent neither address nor coordinates are sent externally; the stop is excluded from optimisation and fixed at its manual Order index, the other stops are optimised around it; the excluded stop gets no Estimated pick-up; estimates of later stops are computed skipping the excluded stop's legs (no dwell time for it) and the route is flagged "partial"; all stops excluded → Optimise blocked | 09, 13 | Q72 | Interim |
| A-319 | (R8.1) Deactivated/deleted users: roster entries flagged and not counted; owned private vehicles not selectable; credentials kept; open work records submittable by a coordinator; reported incidents unaffected (XF-02.8) | 12, 14, 15 | – | Interim |
| A-320 | Credential types configurable; seed: NDIS Worker Screening Check (default validity 60 months), WWCC, Driver licence, First aid (36 months), CPR (12 months) | 12 | Q110 | Interim |
| A-321 | A credential is valid on date D when Verified, not deleted, not revoked and expiry (if any) ≥ D; editing key fields returns it to Unverified; Unverified counts as missing. Required: Driver = NDIS check + Driver licence; Support worker = NDIS check + First aid + CPR | 12 | Q110, Q112 | Interim |
| A-322 | Expiry warning lead time per type, default 30 days | 12 | – | Interim |
| A-323 | WWCC required only for sessions flagged "children/young people attending" | 12, 15 | Q111 | Interim |
| A-324 | Credential numbers visible only with Worker / Credentials / View and to the holder; others see a compliance indicator | 12 | – | Interim |
| A-325 | A user cannot verify their own credential | 12 | – | Interim |
| A-326 | No override of the credential gate in v1 | 12 | Q113 | Interim |
| A-327 | (R8.1) Staff aged under 18 on the session date (DOB from 03) trigger a non-blocking warning when rostered or assigned as driver | 12 | Q110 | Interim |
| A-328 | (R8.1) Compliance kind Team leader; seed requirements as Support worker | 12, 15 | Q110 | Interim |
| A-329 | (R8.1) Callers pass the session's local date (venue timezone) to the compliance check; never "today" | 12, 09, 15 | – | Interim |
| A-330 | Care information has a review date, default +12 months; overdue review warns | 13 | Q105 | Interim |
| A-331 | Consents per type with status Given/Refused/Withdrawn/Not recorded, given by, date, expiry; expired Given = Not recorded; transport consent required for stops; third-party sharing consent required for external geocoding/routing | 13, 09 | Q72, Q115, Q116 | Interim |
| A-332 | Care information/consents need their own permission (not Sensitive data View). Support worker scope = clients booked on sessions the user is rostered to, from 2 days before the session date to 2 days after Completed | 13 | Q15, Q117 | Interim |
| A-333 | No clinical records/documents: only the structured summary fields of 13 | 13 | Q33 | Interim |
| A-334 | Medication support recorded as need/instructions only; administration recording out of scope | 13 | Q113 | Interim |
| A-335 | (R8.1, R8.2) Consent type "Privacy collection notice provided" (APP 3/5) seeded; APP 12 access requests served interim by the single-client migration export with redaction: other clients' data and staff personal information (staff names replaced by role, no staff emails/phones/IDs) are excluded | 13, 16 | Q119 | Interim |
| A-336 | (R8.1) External IDs: client "Claiming system client ID" ≤50 and staff "Payroll employee ID" ≤50, each unique among non-deleted records, exported | 04, 15, 16 | Q141 | Interim |
| A-340 | Reportable incident categories (NDIS (Incident Management and Reportable Incidents) Rules 2018, secondary source): death, serious injury, abuse or neglect, unlawful sexual or physical contact/assault, sexual misconduct, unauthorised use of a restrictive practice. Deadline from awareness: 24 hours; unauthorised restrictive practice (without other harm): 5 business days | 14 | Q120 | Interim |
| A-341 | New role Incident reviewer; reporters see own reports, case managers incidents involving own clients | 14 | – | Interim |
| A-342 | Final report dates are recorded manually; follow-up report due date per A-347 | 14 | Q122 | Interim |
| A-343 | In-app notification to reviewers on Submit; Draft older than 2 hours warns the reporter | 14 | – | Interim |
| A-344 | Incidents are never deleted; Admin may Void with reason; post-submit changes are amendments | 14 | Q17 | Interim |
| A-345 | Business days = Monday–Friday excluding public holidays configured by Administrator for the organisation | 14 | Q121 | Interim |
| A-346 | (R8.1) 24-hour deadline = Became aware at + 24 elapsed hours (DST-safe). 5-business-day deadline = 23:59:59 (incident timezone) of the 5th business day after the awareness day; the awareness day is not counted; awareness on a non-business day starts counting the next business day. Became aware at is the reporter's awareness, used as proxy for the provider's | 14 | Q120 | Interim |
| A-347 | (R8.1) Follow-up report due = 5 business days after Became aware at for 24-hour categories (computed); final report dates recorded manually | 14 | Q122 | Interim |
| A-348 | (R8.1) Incident record content: support being provided, description, immediate actions, person's involvement and views, contact details of other people/witnesses, investigation findings, corrective actions (owner, due), outcome | 14 | Q120 | Interim |
| A-349 | (R8.1) Incident warnings: <4 hours left (24-hour categories), last business day (5-day category), overdue after the deadline | 14 | – | Interim |
| A-350 | Session group ratio "1:N", N 1..15, default from event else 1:4; required staff = ceil(Group clients / N) + 1 per 1:1 client + 2 per 2:1 client | 15 | Q133 | Interim |
| A-351 | New role Support worker. (Driver counting moved to A-317 in R8.1) | 15 | – | Interim |
| A-352 | (revised R8.1) Start blocked when ratio unmet; a Coordinator or Administrator with Start + "Start with ratio override" may Start with a mandatory reason; Administrators notified in-app; audited | 15, 07 | Q130 | Interim |
| A-353 | A staff user cannot be rostered/driving in overlapping times | 15 | – | Interim |
| A-354 | Vehicle requires rego and insurance expiry; inactive or expired on the session date → not selectable, route Start blocked | 15, 09 | Q132 | Interim |
| A-355 | Route capacity: seated stops ≤ passenger seats − other staff travelling; wheelchair-seated stops ≤ wheelchair spaces; warn on add, block Optimise/Start | 15, 09 | Q132 | Interim |
| A-356 | Route records odometer start/end or km (1 decimal, 0..2000) | 15, 09 | Q142 | Interim |
| A-357 | No pay logic: minimum engagement, broken shift span, travel time as work, vehicle allowance (SCHADS MA000100 concepts) are applied by payroll software; the app records actual times, breaks, travel segments and private-vehicle km; sleepover not applicable | 15, 16 | Q142 | Interim |
| A-358 | Work records may cross midnight (unlike attendance A-89) | 15 | – | Interim |
| A-359 | (R8.1) Complete session warns (not blocks) when rostered staff have work records not Submitted (XF-11.4) | 07, 15 | – | Interim |
| A-360 | Export format: CSV UTF-8, header, RFC 4180, ISO 8601 with venue offset, Y/N booleans, minutes + hours durations | 16 | Q141 | Interim |
| A-361 | Datasets including care information require Care information View All in addition to the export permission | 16 | – | Interim |
| A-362 | Attendance export: date range ≤ 93 days; duration from check-in/out, else scheduled times with a source column | 16 | Q141 | Interim |
| A-363 | Exports never recompute stored values | 16 | – | Interim |
| A-364 | Background export files downloadable by the requester only for 24 hours | 16 | – | Interim |
| A-365 | (R8.1) Staff work export default status filter = Approved; includes venue state and timezone | 16 | Q141 | Interim |
| A-366 | (R8.1) Shared export library in the common module; each service produces datasets for its own data; view-audit records are stored per service and collected by the access-log export | 16, 13 | – | Interim |
| A-367 | (R8.1) One-off R8 seed creates Support worker and Incident reviewer where absent and grants R8 permissions to Administrator and the R8 seed roles on new and existing installations; custom roles and removed grants untouched (A-211) | 03, 12 | Q87 | Interim |
| A-368 | (R8.2) Booking a client whose DOB makes them under 18 on the session date while the session's "children/young people attending" flag is No shows a non-blocking warning (prompting the coordinator to set the flag, which triggers WWCC requirements); no DOB → no warning | 08, 15 | Q111 | Interim |

---

## 8. Open questions (Q1..Q91; numbering not contiguous; Q58 merged into Q14; Q73 dropped)
Status: Open = no answer yet. Decided-interim = coordinator decided for now, still awaiting stakeholder confirmation. Blocking = the feature cannot be finalised without an answer. **Q15 and Q17 must be sent to stakeholders now. Q33, Q43, Q53 go with Q17 (privacy).**

| Q | Question | Feature | Blocking | Status | Interim assumption |
|---|---|---|---|---|---|
| Q1 | Short-notice threshold and consequences (R8: see Q100) | 08 | No | Open | A-38, A-300, A-301, A-313 (A-94 Superseded) |
| Q2 | Waitlist promotion auto or manual. Is the client notified | 08 | **Yes (08)** | Open | A-12, A-13, A-14 |
| Q3 | Engagement level scale | 10 | No | Open | – |
| Q4 | Risk score formula, low/med/high thresholds. Can the expert override. Sub-questions: MC single or multiple options; is Numeric scored; question/option direction convention (is Yes and the last option higher or lower risk) | 06 | Partial (RA-09: formula TBC, only compute and display required) | Open | A-28, A-73, A-75, A-100 |
| Q5 | What does the "booking-related" flag do | 06 | No | Open | A-28 |
| Q6 | Default assessment validity. Can a session be Published without a current assessment | 06, 07 | No | Open | A-26, A-50, A-76 |
| Q7 | Can clients/families self-register via the link, or staff only | 07 | **Yes (EV-04 link)** | Open | A-09, A-43 |
| Q8 | Do clients/emergency contacts receive emails | 08, 11 | No | Open | A-14 |
| Q9 | Global venue catalogue source, sync frequency | 05 | **Yes (VN-02, may be split into a phase)** | Open | A-63, A-64, A-140, A-142 |
| Q10 | Is payment/invoicing in scope | 04, 08 | No | Open | No invoicing in v1 |
| Q11 | Routes when the session is cancelled or a route is In progress | 07, 09 | No | Open | A-02 |
| Q12 | Who are the "affected people". Ad-hoc recipients outside groups | 07, 11 | No | Open | A-03 |
| Q13 | Complete session while Confirmed or Wait-listed remain | 07, 08 | No | Open | A-07 |
| Q14 | Editing feedback after Completed. Merged Q58: is there a time limit for creating feedback after Completed | 10 | No | Open | A-32, A-122 |
| Q15 | Row-level scope (Own/All) for case managers, drivers | All | **Yes** | Open | A-25, A-66 |
| Q16 | Is client email required/unique. Is client number unique. Can an email be reused after deletion | 03, 04 | No | Open | A-19, A-58, A-68 |
| Q17 | (R8 reworded, Australian law) Privacy Act 1988 / APP 11.2 (destroy or de-identify personal information no longer needed) and state health records laws (e.g. Health Records Act 2001 (Vic), HRIP Act 2002 (NSW)) vs "never physically erased"; NDIS record-keeping obligations; retention period and de-identification process | All | **Yes (legal):** does not block writing/developing 03–11 (still soft delete per GEN-02); **blocks go-live with real data** | Open | – (no assumption. Features must not define anonymisation themselves. File 04 states "erasure/anonymise: Out of scope, pending Q17") |
| Q18 | Timezone | All | No | Open | A-36 (refined), A-306 |
| Q19 | Currency | 04, 08 | No | Open | A-37 |
| Q20 | Does venue have an Active flag | 05 | No | Open | A-24 |
| Q21 | Does a stop have a Skipped status | 09 | No | Open | A-29 |
| Q22 | Approver ≠ author. Editing after Approved | 11 | No | Open | A-33, A-134, A-168 |
| Q23 | Partial send failure, retry, recipient snapshot. Also: a permanently Failed email deleted and recreated causes duplicate sends; Unknown is not resent so an email may stay Failed forever | 11 | No | Open | A-34, A-135, A-136, A-139, A-164 |
| Q24 | Password policy, reset, lockout, MFA, SSO provisioning | 03 | No | Open | A-40, A-56 |
| Q25 | Booking delete and cancel rules | 08 | No | Open | A-15 |
| Q26 | Does Picked up automatically become Attended | 08, 09 | No | Open | A-11 |
| Q27 | Several routes per session. Drop-off direction | 09 | No | Open | A-31 |
| Q28 | Full → close or waitlist. Can staff book after close time | 07, 08 | No | Open | A-05, A-43, D-1 |
| Q29 | Is "current assessment" evaluated against the session date or today | 06, 07 | No | Open | A-26, A-101 |
| Q30 | Search/filter on lists | All | No | Open | A-42 |
| Q31 | Must **views** of sensitive client data be audited | 04 (08, 09, 13) | No | **Decided-interim** (R8: health information is sensitive information; views audited) | A-307 (supersedes A-155) |
| Q32 | Is the emergency contact required; is partial entry valid | 04 | No | Open | A-59, A-67 |
| Q33 | List of sensitive client fields (is the name sensitive); may drivers see emergency contacts | 04, 08, 09 | No | Open | A-57 |
| Q35 | Venue removed from the global catalogue: what happens to the local venue (keep link, remove link, deactivate) | 05 | No | Open | A-141 |
| Q36 | Overridden per whole venue or per field; is "revert to catalogue" needed | 05 | No | Open | A-64, A-143 |
| Q37 | Can a session be Published while the venue is inactive | 05, 07 | No | Open | A-150 |
| Q38 | Do staff DOB/Phone need a separate view permission | 03 | No | Open | A-53 |
| Q40 | Where to view assessments of a deleted venue, or accept no access | 05, 06 | No | Open | A-109, A-153 |
| Q41 | Complete session while Draft/Optimised/In progress routes remain | 07, 09 | No | **Decided-interim** (coordinator interim decision, XF-07.4) | A-177 |
| Q42 | Walk-in/back-filled client after the session has Started, or into an overdue session that is full/has a waitlist: book straight to Confirmed/Attended | 07, 08 | No | Open | A-88 |
| Q43 | Are Absence reason and booking Note sensitive data needing a separate permission. **Send with Q17/Q33** | 08 | No | Open | A-311 (shown only with Sensitive data View or Booking Attendance) |
| Q44 | Cancelling a booking with a stop on a Completed route/Skipped: remove or keep the stop | 08, 09 | No | **Decided-interim** (coordinator interim decision, XF-04.2) | A-16, A-175 |
| Q50 | Can a driver undo a mistaken Picked up/Skipped, and who undoes it | 09 | No | Open | A-116 |
| Q51 | Are there pick-up routes before the session date (multi-day outings) | 09 | No | Open | A-111 |
| Q52 | In progress route gaining a new client or changing driver midway; does a coordinator picking up on behalf enter the real time | 09 | No | Open | A-115 |
| Q53 | Observation and progress notes may contain health information (sensitive information under the Privacy Act 1988): separate permission needed. **Send with Q17/Q33** | 10 | No | Open | A-124, A-312 |
| Q54 | Is feedback mandatory for every Attended booking before Complete session | 07, 10 | No | Open | A-127 |
| Q55 | Limit approvers per session/group; approval deadlock in small teams, is an override needed | 11 | No | Open | A-33, A-134 |
| Q56 | Can Sent/Failed emails be deleted (loss of communication history; deleting a Sent email unblocks deleting a Draft session) | 11 | No | Open | A-137 |
| Q57 | Track bounces after the provider has accepted | 11 | No | Open | A-138, A-164 |
| Q59 | Body/Layout plain text or HTML | 11 | No | Open | A-163 |
| Q60 | Inspect/block sensitive data in email Bodies sent to groups | 11 | No | Open | A-162 |
| Q70 | Do routes always end at the session venue or another destination | 09 | No | Open | A-171 |
| Q71 | Accept Starting a route from Draft without estimates when routing fails | 09 | No | Open | A-114 |
| Q72 | May client addresses be sent to a third-party geocode/routing service, under what conditions | 09, 13 | No | Open | A-318, A-331 (consent-gated) |
| Q80 | Session revocation/permission change mechanism at other services | 03 (all) | No | **Decided (user)**: services verify tokens locally; revocation propagates via asynchronous notification, maximum delay X (XF-02.1) | A-205, A-212, A-215..A-218 |
| Q81 | Is rate limiting/password brute-force protection needed in v1 (incl. the risk of failed-login audit bloating data) | 03 | No | Open | Out of scope |
| Q82 | Restrict Microsoft to the organisation tenant; which identifier is the External ID; do Microsoft-side errors need a specific message | 03 | No (blocks Microsoft login configuration) | Open | A-203, A-210 |
| Q83 | Session lifetime, idle timeout, "remember me". Risk: 8 absolute hours may log drivers/coordinators out mid-way through a long outing day | 03 | No | Open | A-206, A-216 |
| Q84 | Bootstrap Admin Local or Microsoft; who holds the credential; the deployer knows the password while v1 has no self password change | 03 | No | Open | A-211 |
| Q85 | Include minimal admin actions in the Authentication slice to test session revocation | 03 | No | **Decided-interim**: deactivate, reactivate, delete login account; delete user in CRUD | – |
| Q86 | Limit on concurrent sessions / "log out everywhere" | 03 | No | Open | A-200, A-202 |
| Q87 | Are new system-defined permissions in later releases auto-granted to default roles | 03 | No | Open | A-211 (not auto-granted) |
| Q88 | Is an audit viewing feature (incl. login audit) needed, who may view it | All | No | Open | Out of scope |
| Q89 | Must traffic between services on the internal network be encrypted | All | No | Open | – |
| Q90 | Confirm the A-209 timing threshold (≤ 50 ms, ≥ 50 runs/branch) | 03 | No | Open | A-209 |
| Q91 | Value of X (maximum revocation/permission change delay at other services, 5–15 minutes) acceptable to stakeholders | 03 (all) | No | Open | A-215 (10 minutes) |

### 8.1 R8 open questions (Q100..Q142). Q1, Q32, Q72 updated in effect by R8 assumptions (A-300, A-310, A-331), still Open.
| Q | Question | Feature | Blocking | Status | Interim assumption |
|---|---|---|---|---|---|
| Q100 | Verify the NDIS short-notice cancellation rule in the current Pricing Arrangements: notice period for group/centre-based activities; "clear days" vs 7 × 24 hours; whether a no-show or same-day cancellation counts; any longer notice tier (e.g. supports of 8 hours or more, or above a price threshold); claimable %; whether the period must be configurable per support item | 08, 16 | No | Open | A-300, A-301, A-313 |
| Q101 | Are all clients NDIS participants, or must non-NDIS (private/state/aged care) clients be supported; is NDIS number mandatory | 04 | No | Open | A-302 |
| Q102 | Should the NDIS support catalogue (support items, price limits per state/remote zone) be imported and kept current, or entered manually | 04, 07, 08 | No | Open | A-304, A-305 |
| Q103 | Does the organisation operate in several states (timezones, public holidays, WWCC schemes) | All | No | Open | A-306, A-345 |
| Q104 | Data residency: must hosting/backups/third-party processors (email, routing) be in Australia; privacy policy and APP 8 cross-border disclosure | All | **Yes (go-live, with Q17)** | Open | A-309 |
| Q105 | Progress notes: who writes them, required for every attended client, structure (goals), care-info review cycle | 10, 13 | No | Open | A-312, A-330 |
| Q106 | Retention periods per state health-records law and NDIS rules (e.g. 7 years; minors until age 25) and de-identification after expiry | All | **Yes (go-live, with Q17)** | Open | A-308 |
| Q107 | Who reviews the view-access log, how long it is kept | All | No | Open | A-307 |
| Q110 | Which credentials are mandatory per role and state (first aid/CPR validity, manual handling, medication competency) | 12 | No | Open | A-320, A-321 |
| Q111 | Is WWCC needed when participants are adults only | 12 | No | Open | A-323, A-368 |
| Q112 | Verification method against the NDIS Worker Screening Database; accept "application in progress" clearances under supervision | 12 | No | Open | A-321 |
| Q113 | Overrides of the credential gate; licence class vs vehicle; medication administration recording during outings and staff competency | 12, 13 | No | Open | A-326, A-334 |
| Q114 | Upload/storage of certificate documents | 12 | No | Open | – (out of scope) |
| Q115 | Is transport consent a hard requirement for stops or a warning | 13, 09 | No | Open | A-331, A-316 |
| Q116 | Evidence of authority for consent given by guardian/nominee | 13 | No | Open | A-331 |
| Q117 | Support worker access window to care information | 13 | No | Open | A-332 |
| Q118 | When are existing clients' consents migrated, so that transport consent enforcement can switch from Warn to Block | 09, 13 | No | Open | A-316 |
| Q119 | How are APP 12 access and APP 13 correction requests handled (who, timeframe, format); is the interim redacted single-client export (other clients' data and staff personal information excluded) acceptable | 13, 16 | No | Open | A-335 (redacted single-client export) |
| Q120 | Verify reportable incident categories, 24-hour and 5-business-day deadlines and their triggers (awareness) | 14 | **Yes (go-live)** | Open | A-340, A-346 |
| Q121 | Business days: which public holidays (state/national) | 14 | No | Open | A-345 |
| Q122 | Should follow-up/final report timelines be tracked with computed deadlines | 14 | No | Open | A-342, A-347 |
| Q123 | Record incidents unrelated to outings | 14 | No | Open | – (out of scope) |
| Q124 | WHS notifiable incidents to state regulators | 14 | No | Open | – (out of scope) |
| Q125 | Restrictive practice use: what the provider must report monthly to the NDIS Commission, which fields are required, whether outings record uses or only incidents, and whether uses during transport (before check-in) must be captured | 08, 13, 14 | No | Open | A-314 |
| Q130 | Ratio unmet at Start: block with Admin override, or warn only; who may override | 15, 07 | No | Open | A-352 |
| Q131 | Does the driver count toward the ratio | 15 | No | Open | A-351 |
| Q132 | Vehicle accessibility details (restraints, hoist), hired vehicles, insurance requirements for private vehicles | 15 | No | Open | A-354, A-355 |
| Q133 | Default ratio per event type | 15 | No | Open | A-350 |
| Q140 | Is CSV import needed for migration into the app (clients, staff, credentials) | 16 | No | Open | – (export only) |
| Q141 | Exact file layouts required by ShiftCare / the claiming system in use | 16 | No | Open | A-360, A-362 |
| Q142 | Break/travel/km granularity payroll needs to apply SCHADS (broken shifts, travel time, vehicle allowance, and any excursion/outing provisions of MA000100 for social and community services employees) | 15, 16 | No | Open | A-356, A-357, A-365 |

---

## 9. Feature index, dependencies and writing order
| Folder | Spec § | Original IDs | AC prefix | Notes |
|---|---|---|---|---|
| `docs/features/03-user-access/CLAUDE.md` | 3 | UM-01..UM-11 (UM-03.1, UM-03.2) | AC-UM | Owner of XF-02 |
| `docs/features/04-client-management/CLAUDE.md` | 4 | CL-01..CL-06 | AC-CL | Includes service prices. Downstream is 08 |
| `docs/features/05-venue-management/CLAUDE.md` | 5 | VN-01..VN-04 | AC-VN | VN-02 depends on Q9 (external, may be split into a phase) |
| `docs/features/06-venue-risk-assessment/CLAUDE.md` | 6 | RA-01..RA-14 (RA-03.1..03.7, RA-13.1..13.5) | AC-RA | Owns the current assessment definition |
| `docs/features/07-events-sessions/CLAUDE.md` | 7 | EV-01..EV-09 (EV-01.1, EV-02.1..02.3, EV-05.1, EV-06.1..06.3, EV-08.1) | AC-EV | Owner of XF-01, XF-05, XF-07 |
| `docs/features/08-bookings-attendance/CLAUDE.md` | 8 | BK-01..BK-11 (BK-01.1..01.4, BK-03.1, BK-08.1..08.3) | AC-BK | Owner of XF-04, XF-06 |
| `docs/features/09-transport-routes/CLAUDE.md` | 9 | TR-01..TR-12 (TR-01.1..01.5, TR-02.1..02.2, TR-03.1..03.3, TR-04.1, TR-05.1..05.2, TR-06.1, TR-08.1..08.3, TR-09.1) | AC-TR | TR-03 routing/geocoding is external |
| `docs/features/10-feedback/CLAUDE.md` | 10 | FB-01..FB-03 (FB-01.1..01.4, FB-02.1..02.2, FB-03.1..03.2) | AC-FB | |
| `docs/features/11-notifications/CLAUDE.md` | 11 | NT-01..NT-07 (NT-02.1, NT-03.1, NT-04.1..04.2, NT-05.1..05.2, NT-06.1..06.6) | AC-NT | Depends on XF-01, Q8, Q12 |
| `docs/features/12-worker-screening/CLAUDE.md` | – (R8) | WS-01..WS-07 (WS-04.1..04.3) | AC-WS | Owner of XF-08 |
| `docs/features/13-client-care-information/CLAUDE.md` | – (R8) | CC-01..CC-09 | AC-CC | Owner of XF-09; highly sensitive; shared view-audit component |
| `docs/features/14-incident-management/CLAUDE.md` | – (R8) | IN-01..IN-10 | AC-IN | Owner of XF-10; deadlines pending Q120; outing-service |
| `docs/features/15-staffing-vehicles/CLAUDE.md` | – (R8) | SV-01..SV-13 | AC-SV | Owner of XF-11; work records for payroll export |
| `docs/features/16-data-exports/CLAUDE.md` | – (R8) | EX-01..EX-08 | AC-EX | Owner of XF-12; no pay/claim logic; shared export library |

R8/R8.1 new IDs in existing features (merged into their English bodies): 04 CL-03.4, CL-05.1, CL-07, BR-5; 05 VN-05; 07 EV-05.2, EV-05.3, EV-10, EV-11; 08 BK-01.5, BK-04.1, BK-05.1, BK-06 (replaced), BK-09.1, BK-12; 09 TR-13, TR-14 (TR-14.1..14.3), TR-15, TR-16; 10 FB-04 (FB-04.1..04.3), BR-08.

Dependencies:
```
root CLAUDE.md
  └─ 03 user-access ──┬─ 04 client (case manager = staff user; service price)
                      ├─ 05 venue ── 06 risk-assessment
                      │                 │ (RA-13 current assessment)
                      └──────────── 07 events-sessions (venue, RA-13)
                                         └─ 08 bookings (session, client, price)
                                               ├─ 09 routes (confirmed bookings, driver = user)
                                               ├─ 10 feedback (Attended bookings, case manager)
                                               └─ 11 notifications (session, groups = users, XF-01)
R8:
  03 ── 12 worker-screening (credentials of staff users)
  04 ── 13 client-care (care info, consents)
  12, 13, 07 ── 15 staffing/vehicles (roster, ratio, vehicles, work records) ── 09 (vehicle, capacity, driver gate)
  07, 09, 13 ── 14 incidents
  04, 07, 08, 12–15 ── 16 data-exports
```
R8 delivery order (review #32): **12 and 13 before 15; 15 before the 07 Start/Complete changes (T07-17); 14 after 13 (T13-2); 16 last.** Concretely: T12-1..T12-3 → T13-1, T13-2, T13-4, T13-7 → T05-9, T15-1, T15-2, T15-4 → T07-16, T12-4, T13-5, T15-3, T15-5, T13-6, T15-6, T14-x → T07-17, T08-12..T08-16, T10-7 → T12-0 (grants) → T16-x.
Writing order: **root → 03 → 04 → 05 → 06 → 07 → 08 → (09, 10, 11 in parallel)**. 07 and 08 are written back to back and reviewed as a pair. After 09/10/11 are done, update the Downstream sections of 07/08.

---

## 10. Feature file template and conventions

### 10.1 Template (`docs/features/<NN>-<slug>/CLAUDE.md`)
```
# <NN> <Feature name>
## Revision log
## 1. Purpose & Scope (In / Out)
## 2. Actors & Permissions   (Resource / Feature / Action table, Own/All scope; sensitive fields and who may view them)
## 3. Data fields            (Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive?)
## 4. Status lifecycle       (From → To | Trigger | Actor | Preconditions | Side effects; also list forbidden transitions)
## 5. Functional requirements
## 6. Business rules
## 7. Cross-feature impacts  (Upstream / Downstream, referencing XF-xx)
## 8. Edge cases & error conditions
## 9. Acceptance criteria
## 10. Assumptions           (only reference root A-xx)
## 11. Open questions        (reference Qxx)
```

### 10.2 Conventions
1. Requirements only: no DB tables, API, framework, UI components.
2. Keep original IDs (UM-01, BK-07…), never renumber. New requirements use the next number (e.g. BK-11), tagged `[NEW: from XF-xx/A-xx]`. Splitting a requirement uses child IDs (BK-03.1).
3. Terms exactly per Glossary. Status names in English as in the spec.
4. GEN/NF are only referenced, never copied. Record only exceptions or specific application.
5. Lengths and data types exactly per spec. Every self-chosen value must carry `ASSUMPTION A-xx` registered in root. A new assumption is proposed for root (the number is assigned by the coordinator and must not clash with §7), never created locally.
6. Never silently answer an open question: write "interim assumption, pending Qx".
7. Every status change must state actor, precondition, side effects on other features and audit (GEN-01).
8. Sensitive fields must be marked with the permission allowed to view them.
9. Written in English. Do not modify the original spec appendix in `SYSTEM_REQUIREMENTS.md`.

### 10.3 Acceptance criteria conventions
- ID: `AC-<PREFIX>-NN` (e.g. AC-BK-01). Numbered contiguously within each feature.
- Given / When / Then form. Each AC points to at least one requirement ID (e.g. `[BK-03, XF-06.4]`).
- Each requirement has at least 1 happy-path AC and 1 negative AC.
- ACs are mandatory for: permission denied, soft-deleted/not-found records (GEN-06), inactive records (GEN-03), boundary values (length, 9,999.99, Max participants), time (end > start, timezone), and concurrency where relevant (capacity).

Example:
```
AC-BK-05 [BK-03, XF-06.4]
Given a Published session, Max participants = 10, 9 Confirmed bookings, empty waitlist
When two staff concurrently book two different clients onto that session
Then exactly 1 booking is Confirmed and the other is Wait-listed position 1; Confirmed count = 10
```
