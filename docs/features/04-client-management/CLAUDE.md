# 04 Client Management

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-03 | First version from original spec §4 (CL-01..CL-06), client profiles and service prices. Applies XF-02.3, XF-03, A-21, A-23, A-25, A-37. |
| R0.1 | 2026-12-03 | Synced with root R1: renumbered proposals to A-57..A-60, A-55. CL-01.1 per seed K5. Out of scope uses Q17 wording. Reactivate A-51; A-39 only when an address is entered; "permission denied" (A-52). |
| R1 | 2026-12-03 | Review round 1: sensitive-field write rules (CL-04.1..04.3, A-57), inactive client only blocks new bookings (A-65), driver Own scope (A-66), measurable CL-03 (CL-03.1..03.3), proposals Q31..Q33, delete-client gap raised to root, ACs AC-CL-25..44, emergency contact partial entry (A-67). No disagreements. |
| R2 (final) | 2026-12-03 | APPROVED round 2; split AC-CL-27/43/44; seed note for A-57; Deactivate includes Reactivate. |
| R3 | 2026-12-03 | Synced with root R4/R4.1: delete client blocked while an active booking exists on a session not Completed/Cancelled (XF-03, A-154); feedback after client deletion per A-154; AC-CL-45. |
| R4 | 2026-12-05 | Root R8 (NDIS/AU) addendum: CL-07, CL-05.1, CL-03.4, A-303, A-307, A-308. |
| R5 | 2026-12-05 | Root R8.1 (review round 1 of R8): **whole file translated to English**, addendum merged. BR-4 now requires view audit (A-307; A-155 Superseded). Added Claiming system client ID (A-336), privacy collection notice reference (13 consents, A-335), retention (A-308), client delete blocked by open incidents (XF-10.2), Support worker Own-rostered scope (A-332). Care information and consents live in 13. New ACs AC-CL-51..AC-CL-54. No disagreements. |

---

## 1. Purpose & Scope
**Purpose:** staff manage client profiles (each client has exactly one case manager), protect personal data, record the NDIS participant/plan details needed for claiming elsewhere, and admins manage the service price list (with optional NDIS support items) used when booking.

**In scope:** CL-01..CL-07; sensitive fields (NF-02); XF-02.3, XF-03, XF-10.2 for clients and service prices.

**Out of scope**
- Client login/self-service.
- Invoicing, payment, NDIS claiming, price-limit enforcement (Q10, Q102; done in external systems, 16 exports data).
- Emails to clients/emergency contacts (Q8).
- Search/filter (Q30).
- Several emergency contacts; price history over time.
- Care information and consents (feature 13).
- Erasure/de-identification: out of scope pending Q17/Q106 (does not block development, blocks go-live with real data). Delete stays soft delete (GEN-02); retention A-308.

## 2. Actors & Permissions
| Resource / Feature / Action | Description | Seed (root §3.2, §3.3) |
|---|---|---|
| Client / Profiles / Create, View, Edit, Deactivate, Delete | CL-01. "Deactivate" covers deactivate and reactivate | Admin all; Case manager C V E X (Own; on create only self as case manager); Coordinator V (All); Driver V (Own); Support worker V (Own-rostered) |
| Client / Profiles / Reassign | CL-02 | Admin |
| Client / Sensitive data / View | CL-03, CL-04, CL-07 | Admin; Case manager (Own); Coordinator (All); Driver (Own); Support worker (Own-rostered) |
| Price / Service prices / Create, View, Edit, Deactivate, Delete | CL-05 | Admin all; Case manager, Coordinator: View |

**Own scope** (A-25, pending Q15; outside scope → "not found", A-41):
- Case manager: non-deleted clients they manage, including inactive ones.
- Driver: clients with a stop on the driver's non-deleted route in Draft, Optimised or In progress (A-66).
- Support worker (Own-rostered): clients booked on sessions the user is rostered to, from 2 days before the session date until 2 days after Completed (A-332).

**Sensitive fields** (A-57, pending Q33): Email, Address, DOB, Phone, Emergency contact (name, relationship, primary phone), and the NDIS fields of CL-07 (NDIS participant number, plan management type, plan manager details, plan dates, funding notes, claiming system client ID). Without `Client / Sensitive data / View` a user sees only First/Last name, Client number, Case manager, Active, Funding type.

**View audit (A-307):** every view of sensitive fields (detail, list columns, from booking/stop, export) records who, when, which client, context. Replaces the old "no view audit" rule (A-155 Superseded).

**Inactive client** (A-65): still viewable, editable, reassignable, reactivatable, deletable per permission.

## 3. Data fields

### 3.1 Client
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Case manager | Yes | Staff user | – | New choice: Active, not deleted (XF-02.2) | – | No |
| First name | Yes | Text ≤50 | – | GEN-07 | – | No |
| Last name | Yes | Text ≤100 | – | GEN-07 | – | No |
| Email | Yes | Email ≤254 | – | Email format | Not unique (A-58, Q16) | Yes |
| Address | No | GEN-09, lengths A-152 | – | May be entirely empty; if entered the A-39 fields are required | – | Yes |
| Date of birth | No | Date | – | Not in the future (A-55) in the organisation timezone (A-306) | – | Yes |
| Client number | No | Text ≤9 (spec) | – | Internal provider reference, not the NDIS number (A-303) | Not unique (A-58) | No |
| Phone | No | Text ≤15 | – | GEN-07 | – | Yes |
| Emergency contact name | No (A-67) | Text ≤150 | – | GEN-07 | – | Yes |
| Emergency contact relationship | No | Text ≤50 | – | GEN-07 | – | Yes |
| Emergency contact primary phone | No (A-67) | Text ≤20 | – | GEN-07 | – | Yes |
| Funding type | Yes | NDIS / Other | NDIS | – | – | No |
| NDIS participant number | Required when Funding type = NDIS (A-302, pending Q101) | Exactly 9 digits after trim | – | Digits only | Among non-deleted clients | Yes |
| Plan management type | Required when NDIS | NDIA-managed / Plan-managed / Self-managed | – | – | – | Yes |
| Plan manager name / email / phone | Name and email required when Plan-managed | ≤100 / email ≤254 / ≤20 | – | Email format | – | Yes |
| Plan start / Plan end | No | Date | – | end ≥ start | – | Yes |
| Funding notes | No | Text ≤500 | – | No clinical content (A-333) | – | Yes |
| Claiming system client ID | No | Text ≤50 | – | External ID for the claiming/CRM system (A-336) | Among non-deleted clients | Yes |
| Active | Yes | Yes/No | Yes | – | – | No |

Notes: Address is the default pick-up location (09). Emergency contact is optional (A-59, Q32); if any emergency contact field is entered, name and primary phone are required (A-67); a missing emergency contact triggers warnings at booking and session Start (CL-03.4, A-310).

### 3.2 Service price
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Name | Yes | Text ≤100 | – | GEN-07 | Not unique (A-60) | No |
| Price | Yes | Number, 2 decimals | – | 0.00 ≤ price ≤ 9,999.99; organisation currency AUD (A-37, A-60). Informational only | – | No |
| Support item number | No | Text ≤20 | – | Format `NN_NNN_NNNN_N_N` (A-304) | – | No |
| Unit | Required when support item set | Hour / Each / Day | – | – | – | No |
| Registration group / category | No | Text ≤100 | – | – | – | No |
| Active | Yes | Yes/No | Yes | – | – | No |

## 4. Status lifecycle
Actors are given by permission (roles are configurable); seed in brackets.

### 4.1 Client
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| Active → Inactive | Deactivate | `Client / Profiles / Deactivate` in scope (Admin; Case manager Own) | – | Only blocks new bookings; existing bookings unaffected (A-23, A-65); audit |
| Inactive → Active | Reactivate (A-51) | as above | Not deleted | Bookable again; audit |
| Active/Inactive → Deleted | Delete | `Client / Profiles / Delete` (Admin) | No active booking (Confirmed, Wait-listed, Attended, Absent) on a session not Completed/Cancelled (XF-03, A-154); not involved in a non-Closed, non-Voided incident (XF-10.2) | Hidden from lists; booking history shows the stored name; feedback read-only, no new feedback, FB-03 hides the client (A-154); care information and consents kept for retention (A-308); audit |

### 4.2 Service price
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| Active → Inactive | Deactivate | `Price / Service prices / Deactivate` (Admin) | – | Not selectable for new bookings; old bookings keep copied amount and support item (CL-06) |
| Inactive → Active | Reactivate (A-51) | same | Not deleted | Selectable again |
| Any → Deleted | Delete | `Price / Service prices / Delete` (Admin) | – (XF-03 allows) | Old bookings keep copied values |

Forbidden: Deleted → any state.

## 5. Functional requirements
- **CL-01** Staff create/view/list/edit/deactivate/delete clients (in scope).
  - CL-01.1 A user without Reassign who creates a client is always the case manager. A user with Reassign may choose any Active user.
  - CL-01.2 Inactive clients remain in lists, marked Inactive (GEN-03).
- **CL-02** Every client has exactly one case manager, changeable with Reassign.
  - CL-02.1 The new case manager must be Active and not deleted (XF-02.2), checked server-side.
  - CL-02.2 Clients whose case manager is inactive show the flag "case manager inactive" (XF-02.3).
- **CL-03** Emergency contact is easy to find for staff running an outing:
  - CL-03.1 On the client detail the emergency contact (name, relationship, primary phone) is shown immediately, without opening a tab or sub-section.
  - CL-03.2 From a session booking (08) or a route stop (09) the emergency contact opens in 1 action.
  - CL-03.3 Both only for users with `Client / Sensitive data / View` in scope. 08 and 09 have matching ACs.
  - CL-03.4 `[NEW: from A-310]` Missing emergency contact: warning at booking (08 BK-01.5) and at session Start (07); pending Q32.
- **CL-04** Personal data is sensitive and shown only with `Client / Sensitive data / View` (NF-02).
  - CL-04.1 Creating a client needs `Client / Profiles / Create` **and** `Client / Sensitive data / View` (Email is required and sensitive) (A-57).
  - CL-04.2 Without Sensitive View, sensitive fields are neither shown nor editable; editing other fields keeps them unchanged (A-57).
  - CL-04.3 Submitting a sensitive field value without Sensitive View is refused with "permission denied" (A-52).
- **CL-05** Admins create/view/list/edit/deactivate/delete service prices.
  - CL-05.1 `[NEW: from A-304]` A service price may carry an NDIS support item number, unit and category. Prices remain informational; no claiming and no per-state/zone price-limit enforcement (Q102). Bookings copy the support item and unit with the price (08 BK-04.1).
- **CL-06** Changing a price does not change existing bookings (BK-04).
- **CL-07** `[NEW: from A-302, A-336]` NDIS participant and plan fields per §3.1. A plan end before the session date warns at booking (08 BK-01.5). The NDIS number and claiming system client ID are exported for claiming (16 EX-01).

## 6. Business rules
- BR-1 An inactive client is only blocked from new bookings (GEN-03). All operations on existing bookings (edit, cancel, promote, stop, check-in/out, Absent, feedback) are unaffected (A-23, A-65).
- BR-2 Inactive/deleted service prices cannot be chosen for new bookings.
- BR-3 Masking of sensitive fields applies everywhere a client is shown (list, detail, booking, route), including audit trail old → new values, and server-side (GEN-08). Users without Sensitive View cannot sort by sensitive fields.
- BR-4 Audit (GEN-01) for every change, incl. reassignment (old → new). **Views** of sensitive fields are audited (A-307; supersedes A-155).
- BR-5 Client records are retained at least 7 years after the client's last service (A-308, pending Q17, Q106); no physical deletion.

## 7. Cross-feature impacts
- **Upstream:** 03 (case manager = staff user). XF-02.3/A-21: user delete blocked while case manager of non-deleted clients, incl. inactive.
- **Downstream:**
  - 08: only Active clients can be newly booked; inactive clients' existing bookings unaffected (A-65); price and support item copied (BK-04, BK-04.1); delete blocked by active bookings (XF-03, A-154); CL-03.2 AC from booking; plan-end and emergency-contact warnings.
  - 09: address = default pick-up location (A-172); driver Own (A-66); inactive client with a Confirmed booking can be a stop (A-65); CL-03.2 AC from stop.
  - 10: case manager feedback history (FB-03); A-154 after deletion.
  - 13: care information and consents of the client.
  - 14: delete blocked by open incidents (XF-10.2).
  - 16: NDIS fields and claiming ID in EX-01, EX-07.

## 8. Edge cases & error conditions
- Case manager deactivated after assignment → client keeps them, flagged.
- Reassign to an inactive/deleted user → refused.
- User without Reassign changes the case manager → "permission denied".
- Partial address (city only) → missing required fields (A-39).
- Country not ISO alpha-2 → error.
- Price 0.00 and 9,999.99 valid; 10,000.00, negative, 3 decimals → error.
- Emergency contact with only relationship → name and primary phone missing (A-67).
- User without Sensitive View edits the client name → sensitive fields unchanged.
- Delete with a Confirmed booking on a Published session → blocked, naming bookings/sessions.
- Delete with bookings only on Completed/Cancelled sessions → allowed.
- Delete with Attended/Absent booking on an In progress session → blocked (A-154).
- Delete with only Cancelled bookings on a Published session → allowed.
- Driver's route becomes Completed → driver no longer sees the client (A-66).
- Funding type changed from NDIS to Other → NDIS number may be cleared; existing bookings keep their copied support items.

## 9. Acceptance criteria
```
AC-CL-01 [CL-01] Given a case manager (Sensitive View Own) When creating a client with First/Last name and valid Email Then created, Active = Yes, case manager = the user
AC-CL-02 [CL-01, GEN-07] Given creating a client When First name 51, Last name 101, Email 255, Client number 10, Phone 16, EC name 151, EC relationship 51, EC phone 21 characters Then not saved, per-field errors; boundary values 50/100/254/9/15/150/50/20 save
AC-CL-03 [CL-01, GEN-09, A-39] Given an address with only city When saving Then errors for address line, postcode, country
AC-CL-04 [CL-01, A-25] Given case manager A and client X of case manager B When A opens X Then "not found" (A-41)
AC-CL-05 [CL-01, GEN-08] Given a user whose only role grants Venue View (no Client permission) When creating a client or opening a client directly Then create "permission denied"; open "not found"
AC-CL-06 [CL-01, GEN-06] Given a soft-deleted client When accessed directly Then "not found", absent from lists
AC-CL-07 [CL-01, GEN-03, A-23] Given an inactive client with a Confirmed booking on a future session When booking onto another session Then refused; the old booking stays
AC-CL-08 [CL-01, XF-03] Given 2 Confirmed bookings on 2 Published sessions When the admin deletes the client Then blocked; the message states at least the count (2) and the sessions
AC-CL-09 [CL-01, XF-03] Given only bookings on a Completed session (1 Attended with feedback), or only Cancelled bookings on a Published session When deleting Then soft deleted; history shows the name; feedback read-only; FB-03 no longer shows the client (A-154)
AC-CL-45 [CL-01, XF-03, A-154] Given an Attended booking on an In progress session When deleting Then blocked, naming the booking/session
AC-CL-10 [CL-02] Given case manager A and an admin with Reassign When changing to Active B Then saved, audit A → B
AC-CL-11 [CL-02.1, XF-02.2] Given inactive user C When the admin opens the case manager picker Then C is not listed (server-side negative: AC-CL-32)
AC-CL-12 [CL-02, GEN-08] Given a case manager without Reassign When changing own client's case manager Then "permission denied"
AC-CL-13 [CL-02.2, XF-02.3] Given the case manager was deactivated When viewing the client Then the "case manager inactive" flag shows and the case manager is unchanged
AC-CL-14 [CL-03.1, CL-04] Given a coordinator with Sensitive View and a client with an emergency contact When opening the client Then name, relationship and primary phone show immediately
AC-CL-15 [CL-04, NF-02] Given Profiles View without Sensitive View When viewing the list or detail Then Email, Address, DOB, Phone, emergency contact and NDIS fields are not returned
AC-CL-16 [CL-05] Given an admin When creating service price "Standard" 9,999.99 Then saved
AC-CL-17 [CL-05, GEN-07] Given creating/editing a price When Price = 10,000.00, -1, 12.345 or Name 101 characters Then error
AC-CL-18 [CL-05, GEN-08] Given a case manager When creating/editing a price Then "permission denied"; viewing the list works
AC-CL-19 [CL-06, BK-04] Given a booking copied 50.00 When the price changes to 60.00 Then the old booking keeps 50.00; new bookings use 60.00
AC-CL-20 [CL-05, GEN-03] Given an inactive price When creating a booking Then not selectable; existing bookings unchanged
AC-CL-21 [CL-05, GEN-06, XF-03] Given a deleted price When accessed directly Then "not found"; old bookings keep the amount
AC-CL-22 [GEN-04] Given more than one page of clients When sorting by Last name Then paginated and sorted correctly
AC-CL-23 [CL-01.1, CL-02] Given case manager A without Reassign When creating a client with case manager B Then refused; only A is allowed
AC-CL-24 [CL-01, GEN-09, A-39] Given creating a client When the address is entirely empty Then saved
AC-CL-25 [CL-04.1, A-57] Given Profiles Create without Sensitive View When creating a client Then "permission denied"
AC-CL-26 [CL-04.2, A-57] Given Profiles Edit without Sensitive View, client Email "x@y.com" When changing Last name Then Last name changes; sensitive fields unchanged
AC-CL-27 [CL-04.3, A-52] Given Profiles Edit without Sensitive View When submitting a new Email Then "permission denied", Email unchanged
AC-CL-43 [BR-3, A-57] Given no Sensitive View When sorting clients by DOB or Email Then refused or option unavailable
AC-CL-44 [BR-3, A-57] Given no Sensitive View and a Phone change in history When viewing the audit trail Then who/when visible, old/new Phone hidden
AC-CL-28 [A-25, A-66] Given driver D with an Optimised route containing client X When D opens X Then sees details and emergency contact
AC-CL-29 [A-25, A-66] Given driver D and client Y not on D's routes (or only on Completed/deleted routes) When D opens Y Then "not found"
AC-CL-30 [A-25] Given case manager A with 3 of 10 clients When listing clients Then only A's 3 (incl. inactive)
AC-CL-31 [CL-03.2, CL-03.3] Given Booking View without Sensitive View When opening a client from a booking or stop Then no emergency contact; with Sensitive View it opens in 1 action
AC-CL-32 [CL-02.1, XF-02.2] Given inactive user C and deleted user E When a direct reassign request to C or E is sent Then refused
AC-CL-33 [CL-01, GEN-07] Given creating a client When First name, Last name, Email or Case manager is missing Then required-field errors
AC-CL-34 [CL-01, A-55] Given DOB = tomorrow (organisation timezone) Then error; today saves
AC-CL-35 [CL-05, A-60] Given Price 0.00 and Name of 100 characters Then saved
AC-CL-36 [CL-01, A-51] Given an inactive client When the case manager (Own) reactivates Then Active = Yes, bookable, audited
AC-CL-37 [CL-05, A-51] Given an inactive price When reactivated Then selectable for new bookings
AC-CL-38 [CL-01.2, GEN-03] Given an inactive client When listing Then listed and marked Inactive
AC-CL-39 [CL-01, A-52] Given a coordinator with only Client View When editing a client Then "permission denied"
AC-CL-40 [BR-1, A-65] Given an inactive client with Wait-listed position 1 and a freed place When the coordinator promotes Then Confirmed normally
AC-CL-41 [A-67] Given only emergency contact relationship entered Then errors for name and primary phone; no emergency contact fields at all saves
AC-CL-42 [CL-02, A-65] Given an inactive client When the admin reassigns or the case manager (Own) edits Phone Then saved
AC-CL-46 [CL-07, A-302] Given Funding type NDIS When the NDIS number is "43012345" or "43012345X" or empty Then error; "430123456" saves; another non-deleted client with the same number is rejected
AC-CL-47 [CL-07] Given Plan-managed When plan manager email is empty Then error; plan end before plan start Then error
AC-CL-48 [CL-07, §2] Given no Sensitive View When viewing the client Then NDIS number, plan fields and claiming ID are hidden; Funding type is shown
AC-CL-49 [CL-05.1, A-304] Given support item "04_104_0125_6_1" with unit Hour Then saved; "4_104" rejected; a support item without unit rejected
AC-CL-50 [BR-4, A-307] Given a coordinator opens a client's sensitive data Then a view-audit entry (coordinator, time, client, context "client detail") exists
AC-CL-51 [CL-07, A-336] Given claiming system client ID "C-001" on client X When saving the same ID on non-deleted client Y Then rejected; 51 characters rejected
AC-CL-52 [§2, A-332] Given support worker S rostered on a session dated tomorrow with client X booked When S opens X Then S sees X's details and emergency contact; a client not on S's rostered sessions returns "not found"
AC-CL-53 [§4.1, XF-10.2] Given client X involved in an Under review incident and no active bookings When the admin deletes X Then blocked, naming the incident
AC-CL-54 [CL-03.4, A-310] Given a client without emergency contact When the client is saved Then saved without error (warnings appear only at booking and Start)
```

## 10. Assumptions
A-19, A-21, A-23, A-25 (blocking, Q15), A-37, A-39, A-41, A-42, A-51, A-52, A-55, A-57, A-58, A-59, A-60, A-65, A-66, A-67, A-152, A-154, A-302, A-303, A-304, A-306, A-307, A-308, A-310, A-332, A-333, A-336. A-155 Superseded (R8) by A-307.

## 11. Open questions
Q8, Q10, Q15 (blocking), Q16, Q17 and Q106 (block go-live), Q19, Q30, Q31 (Decided-interim, A-307), Q32, Q33, Q101, Q102.
