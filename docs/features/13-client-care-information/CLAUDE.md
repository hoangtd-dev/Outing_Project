# 13 Client Care Information & Consents

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version (root R8). Owner of XF-09. Health information is sensitive information under the Privacy Act 1988; regulatory statements pending verification (Q104, Q106). |
| R1 | 2026-12-05 | Root R8.1 (review round 1): register references aligned with root (A-307, A-308, A-310, A-316, A-318, A-330..A-335; the "A-330..A-337" range in R0 was wrong). Transport consent enforcement setting (A-316, default Warn) and re-checks at Optimise/Start/vehicle change (09 TR-14); information-sharing consent rule A-318. Full consent state machine. New consent type "Privacy collection notice provided" (APP 3/5, A-335); APP 12 access requests pending Q119. Shared view-audit component (CC-09). New ACs AC-CC-18..AC-CC-33; AC-CC-04 checks the log directly. No disagreements. |
| R2 | 2026-12-05 | Root R8.2: AC-CC-13 and AC-CC-29 reworded to API/contract level; end-to-end ACs added in hook-owning tasks (AC-BK-75 T08-13, AC-IN-33 T14-1, AC-FB-35 T10-7). |

---

## 1. Purpose & Scope
**Purpose:** give staff running an outing the minimum care information needed to support each client safely, and record the client's consents with review/expiry dates.

**In scope:** CC-01..CC-09; view audit (A-307); consent effects on transport, routing/geocoding and media (XF-09).

**Out of scope:** clinical records, diagnoses beyond short names, care plans, BSP documents, NDIS plan documents, uploads (A-333); medication administration records (A-334, Q113); restrictive practice monthly reporting to the NDIS Commission (uses are recorded in 08 BK-12 and exported; reporting is external, Q125); physical deletion/de-identification (Q17, Q106); handling APP 12 access/correction requests (Q119; interim: Administrator runs the per-client migration export, 16 EX-07).

---

## 2. Actors & Permissions
| Resource / Feature / Action | Seed role | Scope |
|---|---|---|
| Client / Care information / View | Admin: All. Case manager: Own. Coordinator: All. Driver: Own (A-66). Support worker: Own-rostered (A-332) | A-25, A-332 |
| Client / Care information / Edit | Admin: All. Case manager: Own | – |
| Client / Consents / View | as Care information / View | – |
| Client / Consents / Edit | Admin: All. Case manager: Own | – |

- **All fields are sensitive (health/sensitive information).** `Client / Sensitive data / View` (04) alone does **not** grant access (A-332).
- **View audit (A-307):** every view of care information or consents (detail, care summary on session/route, export) records who, when, client, context.
- Own follows the **current** case manager; after reassignment the old case manager loses view and edit immediately.

---

## 3. Data fields (per client; all Sensitive = Yes)
### 3.1 Care items (repeatable)
| Item | Fields | Validation |
|---|---|---|
| Medical condition / alert | Name ≤100 (required), Severity (Info / Caution / Critical), Action if triggered ≤500 | – |
| Allergy | Allergen ≤100 (required), Reaction ≤200, Severity (Mild / Moderate / Anaphylaxis), Action plan / medication carried ≤500 | Anaphylaxis requires Action plan |
| Medication support | Needed during outings (Yes/No); Medication name ≤100; Support type (Prompt / Assist / Administer); Timing/instructions ≤500 | "Administer" shows a warning that staff competency is not checked (Q113) |
| Dietary need | Type (Texture modified, Allergy-related, Cultural/religious, Other); Detail ≤300 | – |

### 3.2 Single-value fields
| Field | Required | Type/Length | Validation |
|---|---|---|---|
| Mobility aid | No | Multi-select: None, Walking aid, Manual wheelchair, Power wheelchair, Other | – |
| Travels seated in wheelchair | Required when a wheelchair is selected | Yes/No | Used for wheelchair spaces (XF-09.4, A-355) |
| Transfer assistance | No | None / 1 person / 2 people / Hoist | – |
| Communication needs | No | Text ≤500 | – |
| Interpreter required / language | No | Yes/No; Text ≤50 | Language required when Yes |
| Support ratio need | Yes | Group (default) / 1:1 / 2:1 | Required staff (XF-11, A-350) |
| Behaviour support plan in place | Yes | Yes / No / Unknown (default Unknown) | – |
| Restrictive practices authorised | Required if BSP = Yes | Yes/No | – |
| Authorised practice types | Required if authorised = Yes | Multi-select: Seclusion, Chemical, Mechanical, Physical, Environmental | Prefills 08 BK-12 |
| Restrictive practices summary | Required if authorised = Yes | Text ≤1000, summary only | A-333 |
| Authorisation expiry | Required if authorised = Yes | Date | – |
| Care info review date | Yes | Date | Default today + 12 months (A-330) |
| Last reviewed by/at | Auto | – | Set by "Mark reviewed" |

### 3.3 Consents
| Field | Required | Type/Length | Validation |
|---|---|---|---|
| Consent type | Yes | Seed types: Photo/media; Share information with third parties (incl. external routing/geocoding, Q72); Transport by provider vehicle; Transport in staff private vehicle; Emergency medical information sharing; Privacy collection notice provided (APP 3/5, A-335); further types configurable by Admin (A-331) | One current record per type |
| Status | Yes | Given / Refused / Withdrawn / Not recorded (default) | §4 |
| Given by | When Given/Refused/Withdrawn | Participant / Guardian / Nominee / Other + name ≤100 | – |
| Date recorded | When Given/Refused/Withdrawn | Date, not in the future | – |
| Expiry / review date | No | Date ≥ date recorded | – |
| Note | No | Text ≤300 | – |

**Consent current on date D** = status Given, date recorded ≤ D, and no expiry or expiry ≥ D (A-331). Every status change keeps the previous record in history (GEN-01).

---

## 4. Status lifecycle
**Care items:** no status; create, edit, soft delete (history kept, A-308).

**Consent**
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| Not recorded → Given / Refused | Record | Consents Edit in scope | Given by, date recorded | History entry; consent-changed event |
| Given → Withdrawn / Refused | Record | same | Given by, date | Event; XF-09.1/09.2 effects (09 TR-14.2) |
| Refused / Withdrawn → Given | Record | same | Given by, date | Event |
| Given → Given (renewal) | Record with new date/expiry | same | – | Event |

**Forbidden:** any status → Not recorded; editing or deleting history entries; recording a date in the future; recording by users outside scope ("not found") or without Edit ("permission denied"). Expiry is derived, not a status (an expired Given is treated as not current).

---

## 5. Functional requirements
- **CC-01** Case manager (Own) and Admin create/edit/soft-delete care items and fields (client not deleted; inactive allowed, A-65).
- **CC-02** "Mark reviewed" sets last reviewed by/at and moves the review date (+12 months default). An overdue review warns on the client and on care summaries (A-330).
- **CC-03** Consents per §3.3 and §4, with full history.
- **CC-04** `[XF-09.1, A-316]` Transport consent is enforced in 09 (TR-14.1, TR-14.2) according to the organisation setting **Transport consent enforcement** (Block / Warn, default Warn until consents are migrated, Q118). The setting is changed by Administrators and audited.
- **CC-05** `[XF-09.2, A-318]` Client address and coordinates are sent to the external geocoding/routing service only when "Share information with third parties" is current on the session date (09 TR-03.3, TR-14.3).
- **CC-06** Care summary on session attendance and route/stop screens for users with Care information View in scope: Critical/Caution alerts, allergies (anaphylaxis highlighted), medication support during outings, mobility/transfer, wheelchair travel, communication/interpreter, support ratio need, BSP flag with authorised practice types and expiry (expired highlighted), dietary needs, photo/media consent, emergency contact (needs Sensitive data View). Each opening is view-audited.
- **CC-07** `[XF-09.3]` Warnings API for 07/08: care review overdue; restrictive practice authorisation expired on the session date; missing emergency contact (from 04, A-310). Not blocking.
- **CC-08** `[XF-09.4]` Facts API for 15: support ratio need and travels-seated-in-wheelchair per client.
- **CC-09** `[NEW: from A-307]` Shared view-audit component (common module) used by every service that shows sensitive, care, progress-note or incident data; each service stores its own view-audit records; 16 EX-06 collects them per service.

---

## 6. Business rules
- BR-CC-1 No clinical documents or diagnosis detail beyond §3 (A-333).
- BR-CC-2 Care data retained per A-308; delete is soft with audit.
- BR-CC-3 Care information is never inserted into session emails (11); the compose reminder of A-162 also names care information.
- BR-CC-4 Restrictive practice **uses** during outings are recorded in 08 BK-12; unauthorised uses are incidents (14).

---

## 7. Cross-feature impacts
Upstream: 03, 04 (client, case manager, emergency contact). Downstream: 07/08 (warnings), 09 (TR-14, care summary), 14 (authorisation check for classification suggestion), 15 (ratio, wheelchair), 16 (EX-04, EX-06).

---

## 8. Edge cases
1. Transport consent withdrawn while the client is a Pending stop on a Draft/Optimised route → removed (Block) or warned (Warn); In progress route → warning only, no change.
2. Consent expiring on the session date → current for that date (venue timezone).
3. Client reassigned → new case manager gains access, old loses it.
4. Support worker opens a care summary 3 days after Completed → "not found".
5. Consent changed while a route is In progress → no automatic stop change; warning on the route.

---

## 9. Acceptance criteria
AC-CC-01 [CC-01] Given case manager A (Own) When adding allergy "Peanut" severity Anaphylaxis without action plan Then error; with action plan saved and audited.

AC-CC-02 [CC-01, GEN-06] Given case manager B not managing the client When opening care information Then "not found".

AC-CC-03 [§2, A-332] Given Sensitive data View without Care information View When opening the client Then care fields are not returned.

AC-CC-04 [§2, A-307] Given a coordinator opens client X's care information When the view-audit store of client-service is read Then it holds an entry (coordinator, time, X, context "client detail").

AC-CC-05 [CC-02, A-330] Given review date yesterday When viewing the client Then "care information review overdue"; after Mark reviewed, review date = today + 12 months.

AC-CC-06 [§3.2] Given BSP Yes and authorised Yes When summary, practice types or expiry are empty Then errors; summary 1001 characters rejected, 1000 accepted.

AC-CC-07 [CC-03] Given photo consent Given When changed to Withdrawn Then current status Withdrawn and the Given record stays in history.

AC-CC-08 [CC-04, A-316] Given enforcement Block and transport consent Not recorded When the coordinator adds the client as a stop Then refused "transport consent not recorded"; with Given (current) allowed.

AC-CC-09 [CC-04] Given enforcement Block, transport consent Given with expiry 09/03, session 10/03 When adding the stop Then refused (not current on the session date).

AC-CC-10 [CC-05, A-318] Given information-sharing consent Refused When the route is optimised Then neither the client's address nor coordinates are sent; the stop is excluded per 09 TR-14.3.

AC-CC-11 [CC-06] Given support worker S rostered on session X dated tomorrow When opening X's attendance screen Then care summaries of Confirmed clients; a client not on X "not found".

AC-CC-12 [CC-06, A-332] Given X Completed 3 days ago When S opens a care summary of X Then "not found".

AC-CC-13 [CC-07, A-310] Given a client without emergency contact When the warnings API is called for that client and a session date Then it returns the warning "no emergency contact" (end-to-end display at booking: AC-BK-75, T08-13).

AC-CC-14 [CC-08, A-350] Given a client with ratio need 1:1 booked Confirmed When required staff is computed Then it includes +1 for this client.

AC-CC-15 [Edge 1, A-316] Given enforcement Block and a Pending stop on an Optimised route When transport consent becomes Withdrawn Then the stop is removed and the route is Draft.

AC-CC-16 [GEN-06] Given a soft-deleted care item When accessed directly Then "not found".

AC-CC-17 [CC-01, A-65] Given an inactive client When the case manager edits care information Then saved.

AC-CC-18 [§4] Given a consent Given When a user tries to set it to Not recorded Then blocked; a date recorded tomorrow Then error; Given without "Given by" Then error.

AC-CC-19 [§2, GEN-08] Given a coordinator (Consents View only) When recording a consent Then "permission denied".

AC-CC-20 [CC-05, A-318] Given information-sharing consent Given and current When adding the client as a stop Then the address is geocoded and the Location filled.

AC-CC-21 [CC-07] Given a client whose restrictive practice authorisation expired before the session date and whose care review is overdue When the warnings API is called for the session date Then both warnings are returned.

AC-CC-22 [CC-08, A-355] Given a client with Power wheelchair and travels seated = Yes When the facts API is called Then wheelchair-seated = Yes; with travels seated = No Then No (needs a seat).

AC-CC-23 [§3.2] Given a wheelchair selected When "Travels seated in wheelchair" is empty Then error.

AC-CC-24 [Edge 5] Given a Pending stop on an In progress route When transport consent is withdrawn Then the stop is unchanged and the route shows a warning.

AC-CC-25 [CC-04, SV-08] Given a private-vehicle route and the client's "Transport in staff private vehicle" consent Not recorded with enforcement Block When adding the stop Then refused, even if provider-vehicle consent is Given.

AC-CC-26 [§2, Edge 3] Given client X reassigned from A to B When A opens X's care information and B edits it Then A "not found"; B's edit saved.

AC-CC-27 [CC-04] Given an Administrator When changing enforcement from Warn to Block Then saved and audited; a coordinator attempting it gets "permission denied".

AC-CC-28 [§3.3, A-335] Given a new client When the "Privacy collection notice provided" consent is recorded as Given by Participant Then it appears in the consent list with history.

AC-CC-29 [CC-09] Given the shared view-audit component is embedded in a test service When a view with context "incident" and one with context "progress note" are recorded Then the service's view-audit store holds both entries with user, time, record and context (contract level; end-to-end in outing-service: AC-IN-33, T14-1, and AC-FB-35, T10-7).

AC-CC-30 [CC-03] Given consent history of 3 changes When viewing Then all 3 entries are visible in order with who/when.

AC-CC-31 [§3.2] Given Interpreter required = Yes When language is empty Then error.

AC-CC-32 [CC-06] Given a client with an Anaphylaxis allergy When a driver opens the care summary on own In progress route Then the allergy is highlighted and the view is audited.

AC-CC-33 [CC-01, GEN-08] Given a Support worker (View only) When editing care information Then "permission denied".

---

## 10. Assumptions
Root: A-25, A-57, A-65, A-66, A-125, A-307, A-308, A-310, A-316, A-318, A-330..A-335, A-350, A-355.

## 11. Open questions
Q17, Q31 (Decided-interim, A-307), Q33, Q53, Q72, Q104, Q106, Q113, Q115, Q116, Q117, Q118, Q119, Q125.
