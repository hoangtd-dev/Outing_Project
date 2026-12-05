# 12 Worker Screening & Credentials

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version (root R8). Owner of XF-08. A-320..A-326, Q110..Q114. Regulatory facts are secondary-source, pending verification. |
| R1 | 2026-12-05 | Root R8.1 (review round 1): DOB-linked data removed from §2; under-18 staff warning uses the staff DOB of 03 (A-327); NDIS Worker Screening Check default validity 60 months (A-320); compliance kind **Team leader** added (A-328); compliance API receives the session's local date from the caller (A-329); full lifecycle with forbidden transitions; XF-02 effects (A-319); new ACs AC-WS-20..AC-WS-26. No disagreements. |

---

## 1. Purpose & Scope
**Purpose:** record and verify screening checks and credentials of staff users so only screened and qualified staff are assigned to work with NDIS participants (drivers, support workers, team leaders rostered on sessions).

**In scope:** configurable credential types (WS-01), credentials per staff user with verification (WS-02, WS-03), required types per compliance kind (WS-04), assignment gate (WS-05, XF-08), expiry warnings (WS-06), own view (WS-07), export via 16 (EX-03).

**Out of scope:** online checks with state screening units or the NDIS Worker Screening Database (manual verification, Q112); certificate upload (Q114); HR/training records beyond configured types; payroll.

---

## 2. Actors & Permissions
| Resource / Feature / Action | Seed role | Scope |
|---|---|---|
| Worker / Credential types / Create, View, Edit, Deactivate, Delete | Administrator: all. Coordinator: View | All |
| Worker / Credentials / Create, View, Edit, Delete | Administrator: all. Coordinator: View | All |
| Worker / Credentials / Verify (incl. Revoke) | Administrator | All |
| (implicit) own credentials | Every staff user, read only | Own |

- **Sensitive:** the credential **Number** is HR-sensitive. Only users with `Worker / Credentials / View` and the holder see it; users who assign work see only the compliance indicator (Compliant / Expiring / Non-compliant + missing type names) (A-324).
- GEN-06, A-41, A-52 apply.

---

## 3. Data fields

### 3.1 Credential type
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Name | Yes | Text ≤100 | – | Trimmed, non-empty | Non-deleted types, case-insensitive | No |
| Has expiry | Yes | Yes/No | Yes | – | – | No |
| Default validity (months) | No | Integer 1..120 | Seed: NDIS Worker Screening Check 60, First aid 36, CPR 12 (A-320) | Suggests expiry from issue date | – | No |
| Requires issuing state | Yes | Yes/No | Seed: WWCC, Driver licence Yes | – | – | No |
| Warning lead time (days) | Yes | Integer 0..365 | 30 (A-322) | – | – | No |
| Required for Driver | Yes | Yes/No | Seed: NDIS Worker Screening Check, Driver licence | – | – | No |
| Required for Support worker | Yes | Yes/No | Seed: NDIS Worker Screening Check, First aid, CPR (A-321, Q110) | – | – | No |
| Required for Team leader | Yes | Yes/No | Seed: same as Support worker (A-328) | – | – | No |
| Active | Yes | Yes/No | Yes | GEN-03 | – | No |

WWCC is seeded as not required; the session flag "children/young people attending" (15) makes WWCC required for that session's rostered staff and drivers (WS-04.1, A-323, Q111).

### 3.2 Credential
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Staff user | Yes | Reference | – | Not deleted | – | No |
| Credential type | Yes | Reference | – | Active type for new records | – | No |
| Number | Yes | Text ≤50 | – | Trimmed | (type, number, state) among non-deleted credentials | **Yes** |
| Issuing state/territory | If the type requires | NSW, VIC, QLD, WA, SA, TAS, ACT, NT | – | – | – | No |
| Licence class / notes | No | Text ≤100 | – | – | – | No |
| Issue date | No | Date | – | Not in the future | – | No |
| Expiry date | If Has expiry | Date | Issue date + default validity (suggestion) | ≥ issue date | – | No |
| Verification status | Auto | Unverified / Verified / Revoked | Unverified | Only via §4 | – | No |
| Verified by / at / method | On Verify | Method text ≤200 | – | Required on Verify | – | No |
| Revoked by / at / reason | On Revoke | Reason ≤255 | – | Required | – | No |
| Audit | GEN-01 | – | – | – | – | – |

---

## 4. Status lifecycle (Credential)
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| (new) → Unverified | Create | Admin | – | Compliance re-evaluated; credential-changed event |
| Unverified → Verified | Verify | Admin with Verify, not the holder (A-325) | Method entered; expiry (if any) ≥ today | Audit who/when/method |
| Verified → Unverified | Edit of Number, State, Type or Expiry | Admin | – | Must be re-verified (A-321) |
| Unverified/Verified → Revoked | Revoke | Admin with Verify | Reason | Holder non-compliant immediately; warnings XF-08.3 |
| Unverified/Verified/Revoked → (soft deleted) | Delete | Admin | – | Compliance re-evaluated; stored for retention (A-308) |

**Forbidden:** Revoked → Verified/Unverified (create a new record); Verify by the holder; Verify with expiry in the past; editing a Revoked credential; any change to a deleted credential ("not found"). Expiry is derived: **valid on date D** = Verified, not deleted, not Revoked, and (no expiry or expiry ≥ D) (A-321).

---

## 5. Functional requirements
- **WS-01** Admin manages credential types (CRUD, deactivate/reactivate). Seed per A-320. Delete allowed: existing credentials keep the stored type name; deleted/inactive types are no longer required or selectable (XF-03).
- **WS-02** Admin records credentials for a staff user; list per staff user (A-42), paginated/sortable.
- **WS-03** Verify and revoke per §4.
- **WS-04** Compliance for kind K (Driver, Support worker, Team leader) on date D: the user holds a valid credential of every Active type required for K.
  - **WS-04.1** Session flag "children/young people attending" (15) adds WWCC to the required types for that session (A-323, Q111).
  - **WS-04.2** `[NEW: from A-329]` The compliance check receives the **session's local date** (venue timezone, computed by the caller via 07 EV-11), never "today".
  - **WS-04.3** `[NEW: from A-327]` A staff user aged under 18 on the session date (DOB from 03; no DOB → no warning) triggers a non-blocking warning when rostered or assigned as driver.
- **WS-05** `[from XF-08]` Assignment gate:
  - Assigning a route driver (09) and rostering staff on a session (15) are **blocked** when the user is not compliant for the kind on the session date; the message lists missing/expired/unverified/revoked types.
  - Starting a route (09) is blocked when the driver is not compliant; at Start session, non-compliant rostered staff do not count toward the ratio (XF-11.2).
  - No override in v1 (A-326, Q113).
- **WS-06** Expiry warnings: credentials expiring within the type's lead time appear on "Credentials expiring" (Admin, Coordinator) and flag the staff user; a future session/route whose assigned staff will be non-compliant on its date shows a warning (XF-08.3).
- **WS-07** Every staff user views their own credentials and compliance read only, including numbers.

---

## 6. Business rules
- BR-WS-1 Compliance is evaluated on the session's local date (WS-04.2).
- BR-WS-2 Changing/deleting/revoking a credential never cancels assignments automatically; it produces warnings and blocks Start.
- BR-WS-3 (XF-02.8) Deactivated/deleted staff keep their credentials for history and export; they are already excluded from new work (XF-02.2).
- BR-WS-4 Credentials are retained per A-308 and never physically deleted.

---

## 7. Cross-feature impacts
Upstream: 03 (staff users, DOB, permissions, XF-02). Downstream: 09 (driver gate), 15 (roster gate, ratio counting), 07 (Start via 15), 16 (EX-03).

---

## 8. Edge cases
1. Credential expires between rostering and the session date → warning; driver Start blocked; support worker not counted.
2. Same NDIS clearance number for two users → blocked by uniqueness.
3. Type made inactive → no longer required; credentials remain visible.
4. Admin verifies own credential → blocked.
5. Type without expiry → valid until revoked.
6. Session at a Perth venue, credential expiring on the session date → valid for the whole session date in Perth time.

---

## 9. Acceptance criteria
AC-WS-01 [WS-01] Given an admin When creating type "Manual handling" with lead time 30 Then saved; " manual HANDLING " is rejected as duplicate.

AC-WS-02 [WS-01, GEN-08] Given a Coordinator When creating a credential type Then "permission denied".

AC-WS-03 [WS-02, GEN-07] Given a Driver licence with expiry before issue date, or a number of 51 characters Then field errors; 50 characters saves.

AC-WS-04 [WS-02] Given a type requiring issuing state When state is empty Then error.

AC-WS-05 [WS-03, A-321] Given a Verified credential When its Number is edited Then status returns to Unverified.

AC-WS-06 [WS-03, A-325] Given admin A holds a credential When A verifies it Then blocked.

AC-WS-07 [WS-03] Given a Revoked credential When trying to Verify or edit Then blocked.

AC-WS-08 [WS-05, XF-08] Given U's Driver licence expires 09/03 and a session dated 10/03 When assigning U as driver Then blocked "Driver licence expired on session date".

AC-WS-09 [WS-05] Given U compliant for Driver on the session date When assigned Then succeeds.

AC-WS-10 [WS-05, A-321] Given U's NDIS Worker Screening Check is Unverified When rostered as support worker Then blocked "NDIS Worker Screening Check not verified".

AC-WS-11 [WS-05] Given U assigned as driver while compliant, then the licence is revoked When the route is Started Then blocked with the reason.

AC-WS-12 [WS-04.1, A-323] Given a session flagged "children/young people attending" and U without WWCC When rostering U Then blocked; on an unflagged session allowed.

AC-WS-13 [WS-06] Given CPR lead time 30 days and U's CPR expires in 20 days When opening "Credentials expiring" Then listed; expiring in 31 days not listed.

AC-WS-14 [WS-06, XF-08.3] Given U rostered on a session in 40 days and first aid expiring in 35 days When viewing the session Then warning that U will be non-compliant.

AC-WS-15 [§2, A-324] Given a Coordinator and a user with only Session View When viewing U Then the coordinator sees numbers; the other user sees only the indicator.

AC-WS-16 [WS-07] Given U without Worker permissions When opening own profile Then own credentials visible read only; another user's credentials "not found".

AC-WS-17 [GEN-06] Given a deleted credential When accessed directly Then "not found".

AC-WS-18 [GEN-03] Given an inactive credential type When creating a credential Then not selectable.

AC-WS-19 [WS-04.2, A-306, A-329] Given a session dated 10/03 at an Australia/Perth venue and a licence expiring 10/03 When assigning as driver at 01:00 on 11/03 Sydney time (22:00 on 10/03 Perth) Then allowed; with expiry 09/03 blocked.

AC-WS-20 [WS-03] Given an Unverified credential with expiry next year When an admin (not the holder) verifies with method "Checked NDIS WS Database" Then Verified with who/when/method.

AC-WS-21 [WS-03, §4] Given an Unverified credential with expiry yesterday When verifying Then blocked "expired".

AC-WS-22 [WS-03] Given a Verified credential When revoked without reason Then error; with reason Then Revoked and U becomes non-compliant immediately.

AC-WS-23 [WS-02] Given NDIS check "1234567" for U When the same type and number is entered for V Then rejected; after U's record is deleted V's entry is accepted.

AC-WS-24 [WS-04, A-328] Given U lacks CPR When rostered as Team leader Then blocked; as Driver (CPR not required) allowed.

AC-WS-25 [WS-04.3, A-327] Given U turns 18 after the session date When rostered Then warning "under 18 on session date"; assignment proceeds if compliant.

AC-WS-26 [BR-WS-3, XF-02.8] Given U is deactivated When an admin opens U's credentials Then still listed; U is not selectable for new assignments.

---

## 10. Assumptions
Root: A-306, A-308, A-319, A-320..A-329; A-25, A-41, A-51, A-52.

## 11. Open questions
Q110, Q111, Q112, Q113, Q114.
