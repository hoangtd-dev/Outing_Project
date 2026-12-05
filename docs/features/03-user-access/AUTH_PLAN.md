# 03 User & Access: Authentication slice requirement plan (identity-service)

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-03 | First version. Plans the Authentication slice from file 03 (APPROVED R2), root R5.1 and the `backend/` skeleton. Proposes A-200..A-207, Q80..Q86. |
| R1 | 2026-12-03 | Fixes from review round 1 (AUTH) and coordinator decisions. **#1** Added S11 (deactivate, reactivate user, delete login account; XF-02.6 atomic, BR-3/3.1/BR-4, audit; errors per GEN-06/A-52); delete user moved to the CRUD slice (AUTH-17, AC-UM-39); XF-02.3 is a known gap; mapped AC-UM-05/11/23/24/26/31..34/49; added AC-AUTH-23..25; Q85 Decided-interim. **#2** §6.3 test data only in the test environment (A-214); S7 tested by changing test data, rerun in CRUD. **#3** SVC-07: each service has a test function. **#4** "Temporarily unavailable" result (SVC-05, A-212), AC-AUTH-15 Given fixed. **#5** T = when the operator receives the success result; requests started before T complete; AC-AUTH-21 checks 6 services. **#6** SVC-06 rewritten by outcome. **#7** Logout exempt from SVC-01; revoked/expired sessions return success, not audited. **#8** A-206: absolute, no extension, no idle timeout, configurable, short in tests; Q83 adds the long outing day risk. **#9** A-201 drops "general audit view permission"; audit viewing out of scope; Q88. **#10** A-209 measurement criterion (median ≤50 ms, ≥50 runs/branch); AC-AUTH-22 more branches. **#11** A-211 seed re-run rules; Q87 are new permissions auto-granted. **#12** AUTH-05.1 meaning of External ID (A-210); merged into Q82. **#13** UM-11 in the slice; second half of AC-UM-42 moved to CRUD. **#14** Split A-203 into A-203 (Microsoft) and A-208 (password not trimmed). **#15** AUTH-09 states the GEN-07 exception. **#16** Q80 Decided-interim, trade-offs stated. **#17** §3.2 adds XF-02.2..5 notifications, cross-service created-by names; NFR-06 clarified. **#18** A-213 stores the login email only when well-formed. **#19** §13 Microsoft risk. No disagreements. |
| R2 (final) | 2026-12-03 | APPROVED round 2, 5 final recommendations applied: (1) step 6 tests BR-2 with 2 Local accounts with different login emails for the same user; the Microsoft part runs after step 7. (2) AUTH-27/28: invalid transitions refused with a reason, not audited. (3) AUTH-30: deleting a login account of a deleted user → "not found". (4) SVC-07: test functions enabled only in the test environment. (5) S7 in this slice: T = when the test data change completes. |
| R3 | 2026-12-03 | User changed Q80 → **Decided (user)**: other services verify tokens locally, not calling identity-service per request; session revocation/permission changes propagate to other services via asynchronous events, maximum delay X = short access token lifetime (A-215). Changed: Goal, S7, AUTH-15, AUTH-17, AUTH-21, SVC-01/04/05/06, A-205, A-212, NFR-04, AC-AUTH-10/11/15/21, §9, §12, §13. Added A-215..A-218. Absolute 8-hour session (A-206) kept across token refresh (A-216). |
| R4 | 2026-12-05 | Translated to English. Default seed roles follow root §3 (Risk assessor and Approver are no longer default roles, A-369); AC-AUTH-16/17 updated accordingly. No other business rule changes. |

> This document is **requirements and scope only** for developer-be. It does not choose libraries or define APIs, DB schema or token format. The business source is `docs/features/03-user-access/CLAUDE.md`; on difference, file 03 and root win.

---

## 1. Goal
Staff users can log in with Local or Microsoft; every service can authenticate requests and read effective permissions; revoked sessions or changed permissions take effect immediately at identity-service and at other services within the maximum delay X (A-205, A-215).

## 2. Context
- identity-service owns 03 and XF-02, the single source of effective permissions (UM-10, GEN-08).
- The skeleton only has ping/health; authentication is not wired. Other services have a `Resource/Feature/Action` permission check hook but no identity source.
- Every feature 04..16 depends on this slice.

## 3. Scope

### 3.1 In scope
| # | Item | Source |
|---|---|---|
| S1 | Local login | UM-03, A-19, A-20 |
| S2 | Microsoft login, External ID match, no auto-provisioning | UM-03.1, A-40 |
| S3 | Generic error message for every login failure | UM-03.2 |
| S4 | Logout of the current session | A-200 |
| S5 | "Me" + effective permissions + own profile (full UM-11) | UM-10, UM-11, A-53, A-54 |
| S6 | Session revocation: deactivate user (all sessions), delete login account (that account's sessions) | UM-05, BR-2, XF-02.1, BR-3.1 |
| S7 | Permission changes take effect from the next request at identity-service; at other services within X (A-205) | UM-10, XF-02.7 |
| S8 | Request authentication at every service (§5) | GEN-08, NF-01 |
| S9 | Seed permissions, default roles, ≥1 bootstrap Admin | root §3, file 03 §1 |
| S10 | Audit of login/logout/session revocation | A-201 |
| S11 | Minimal admin actions: deactivate user, reactivate user, delete login account (§4.9) | UM-01, UM-04, UM-05, XF-02.6, BR-3, BR-3.1, BR-4, A-51; Q85 Decided-interim |

### 3.2 Out of scope
- The rest of 03 CRUD: create/edit/list/**delete** user (incl. precondition A-21), create/view login account, role CRUD, grant/remove permission, assign/remove role (UM-01, UM-02, UM-04 except delete, UM-06..UM-09). Moved to the CRUD slice, together with the "delete" part of AUTH-17, AC-UM-39, the second half of AC-UM-42, and full reruns of AC-UM-18, AC-UM-22, AC-AUTH-10.
- XF-02.3 (client count warning when deactivating a case manager): **known gap**, because 04 does not exist yet. Added with 04.
- Notifying other services of inactive/deleted users for XF-02.2..XF-02.5 (done in the respective features).
- Showing cross-service "created by/changed by" names (this slice only ensures services know the calling user's identity).
- Audit viewing screen/feature (Q88).
- Password policy, reset/change password, lockout, MFA, SSO provisioning (Q24); rate limiting (Q81).
- SSO auto-provisioning (A-40); providers other than Microsoft; client login; self sign-up.
- Break-glass outside the app; Own/All scope (A-25, Q15); frontend; choice of technology/token format/gateway.

## 4. Functional requirements

### 4.1 Local login (UM-03)
- AUTH-01 Login email is trimmed and matched case-insensitively (A-19), only among non-deleted Local login accounts (A-20). Password is not trimmed, exact match (A-208).
- AUTH-02 Success when all hold: non-deleted Local account, correct password, user Active and not deleted. Opens a new session tied to the **specific user and login account** (for BR-2).
- AUTH-03 A user without roles can still log in (A-54); effective permissions are empty.
- AUTH-04 A user may have several concurrent sessions (A-202).

### 4.2 Microsoft login (UM-03.1)
- AUTH-05 After Microsoft authenticates, the system takes the External ID and looks up a non-deleted Microsoft login account with a matching External ID. User conditions as AUTH-02.
  - AUTH-05.1 External ID is the **immutable, unique** identifier of the account in the organisation's Microsoft tenant, which the admin can look up in the organisation's admin tools to enter when creating the account (A-56); it is **not an email** (A-210). The exact identifier: pending Q82.
- AUTH-06 No match → failure with the generic message; no user/account created (A-40).
- AUTH-07 Match only by External ID, never by email (A-203).
- AUTH-08 Microsoft refusal/cancellation/connection error: generic message (A-203, pending Q82).

### 4.3 Generic error message (UM-03.2)
- AUTH-09 Every failure (unknown email, wrong password, deleted account, Inactive/Deleted user, unmatched External ID, missing field) returns the same message and the same kind of result. "Missing field" is a **deliberate exception to GEN-07** (no per-field errors on the login screen).
- AUTH-10 Response times of the failure branches do not differ beyond the A-209 threshold (median ≤ 50 ms, measured ≥ 50 times per branch).

### 4.4 Logout
- AUTH-11 Logout ends the current session; the next request with that session is refused "unauthenticated" at every service. Other sessions are unaffected (A-200).
- AUTH-12 Logout is exempt from the SVC-01 check. Logging out with a revoked, expired or already logged-out session returns **success** and writes **no** audit record.

### 4.5 "Me" and own profile (UM-10, UM-11)
- AUTH-13 A logged-in user can get: user identifier, First/Last name, Email, DOB, Phone, their roles, their login accounts (login method, login email), the login account used by the session, effective permissions = union of the permissions of all non-deleted assigned roles, as `Resource / Feature / Action`, without duplicates.
- AUTH-14 Never returns a password (BR-1, NF-01).
- AUTH-15 "Me" (served by identity-service) reflects the current state at request time (XF-02.7).
- AUTH-16 No permission needed (A-53, A-54). View only, no edit. UM-11 is entirely in this slice, except "opening another user's profile returns not found" (moved to CRUD because there is no user view function yet).

### 4.6 Session revocation (UM-05, BR-2, XF-02.1)
- AUTH-17 Deactivated user: **every** session of the user is revoked, taking effect at **every** service per AUTH-21. (Delete user: same behaviour, implemented and tested in the CRUD slice.)
- AUTH-18 Deleted login account: only sessions opened with that account are refused; sessions with other accounts keep working (BR-2). Also applies when deleting one's own account in use (BR-3.1).
- AUTH-19 Reactivating does not restore revoked sessions (A-204).
- AUTH-20 The revocation behaviour must be reusable by the delete user action of the CRUD slice.
- AUTH-21 Reference point **T** = when the operator receives the success result (A-205):
  - AUTH-21.1 At identity-service: every request starting after T with a revoked session is refused "unauthenticated"; that session cannot refresh tokens.
  - AUTH-21.2 At other services: revocation/permission changes propagate via asynchronous notification, usually near-immediate. Every request starting after **T + X** is refused/gets the new permissions, even when the notification is delayed or lost (X = short access token lifetime, A-215). Within (T, T + X] requests may still be accepted under the old state (accepted risk, §13).
  - AUTH-21.3 Requests already being processed before T may complete, they are not cancelled.

### 4.7 Session expiry
- AUTH-22 Sessions have an **absolute lifetime from login**, not extended by activity; v1 has no idle timeout. Configurable value, default 8 hours; test environments may set it shorter (A-206, pending Q83).
  - AUTH-22.1 Access token refresh (every X) happens automatically, without re-login, but **never** extends the session beyond the absolute limit (A-216). Refresh is refused when the session is revoked/expired.

### 4.8 Bootstrap Admin and seed
- AUTH-23 First initialisation: seed every system-defined permission (root §3.2), the default roles with grants per the seed (root §3), and ≥1 user meeting the Admin definition (Glossary, A-48) with a Local login account.
- AUTH-24 The bootstrap Admin credential is provided at deployment, never in source code/documents. Not provided on first initialisation → initialisation **fails with a clear error**, no default value (A-211).
- AUTH-25 Seed re-run (A-211):
  - Does not recreate default roles an admin renamed or deleted.
  - Does not recreate removed grants; does not remove grants an admin added.
  - Does not recreate/reset the bootstrap Admin password, even if that user was deactivated, deleted, or lost their login account.
  - New system-defined permissions in later releases are added to the catalogue; whether they are auto-granted to default roles: pending Q87 (interim: **not** auto-granted).
- AUTH-26 No in-app function creates the first Admin.

### 4.9 Minimal admin actions (S11)
- AUTH-27 Deactivate user: needs `User / Staff users / Deactivate`. Self-deactivation not allowed (BR-4). Blocked if it brings the Admin count to 0 (XF-02.6, BR-3), checked atomically under concurrency. Success → every session revoked (AUTH-17); audit (GEN-01). No XF-02.3 warning (§3.2).
- AUTH-28 Reactivate user: same permission `User / Staff users / Deactivate` (A-51); only non-deleted users; audit. Does not restore old sessions (AUTH-19).
- AUTH-29 Delete login account: needs `User / Login accounts / Delete`. Applies BR-3 (atomic) and BR-3.1. Success → that account's sessions revoked (AUTH-18); audit.
- AUTH-27.1 Invalid transitions (deactivating an already Inactive user, reactivating an already Active user) are refused with a reason, not audited.
- AUTH-30 Error results per GEN-06/A-52: missing or deleted user/login account, or deleting a login account of a deleted user → "not found"; missing action permission → "permission denied"; violating XF-02.6/BR-4 → blocked with a reason.

## 5. Required behaviour of other services
- SVC-01 Every business function at every service requires an authenticated request, **except**: health/ping, login (Local, Microsoft), logout. Missing/forged/expired/revoked → result **"unauthenticated"**, distinct from "permission denied", "not found" (GEN-06, A-52) and "temporarily unavailable" (SVC-05).
- SVC-02 Each service identifies the calling user (for GEN-01) and their effective permissions at request time (GEN-08).
- SVC-03 Server-side permission check by `Resource / Feature / Action`; error results per GEN-06, A-41, A-52.
- SVC-04 Each service authenticates requests **locally**, without calling identity-service per request (Q80). Session revocation (AUTH-17, AUTH-18) and effective permission changes (S7) take effect at every service per AUTH-21 (immediate at identity-service; at most T + X at other services).
- SVC-05 identity-service being down does **not** make other services refuse requests with a valid unexpired access token (A-217). When the token expires and cannot be refreshed because identity-service is down: result **"system temporarily unavailable, retry"**, distinct from "unauthenticated"; the session is **not** ended by this error, and when identity-service is back the session continues if still valid (A-212). Revocation notifications missed during that time never exceed the T + X bound.
- SVC-06 No service-side mechanism (caching, notification consumption...) may change the results of SVC-04 and SVC-05; lost/delayed notifications may only delay the effect, by at most X. A service restarting or losing its notification connection must not accept expired tokens (A-218).
- SVC-07 To test the slice, each of the 6 services has at least: one function needing only authentication, and one function needing a specific seed permission of §3.2. These functions serve only authentication testing, carry no business logic, and are **enabled only in the test environment**.

## 6. Acceptance criteria

### 6.1 ACs referenced from file 03 (not rewritten)
| AC | Main content | Item | Note |
|---|---|---|---|
| AC-UM-05 | Case manager deactivate → permission denied | S11 | Deactivate part only; create/edit in CRUD |
| AC-UM-07 | Local login succeeds | S1 | |
| AC-UM-08 | Unknown email/wrong password → generic message | S3 | |
| AC-UM-09 | External ID not matched | S2 | |
| AC-UM-10 | Deactivate → session refused | S6, S11 | |
| AC-UM-11 | Reactivate → can log in again | S11 | |
| AC-UM-16 | Deleted account cannot log in | S6 | |
| AC-UM-22 | Remove role → next request refused | S7 | Test data change; rerun in CRUD |
| AC-UM-23 | Block deactivating the last Admin | S11 | Deactivate part only; delete/remove role in CRUD |
| AC-UM-24 | Block self-deactivation | S11 | Deactivate part only |
| AC-UM-26 | Concurrent deactivate, ≥1 Admin always remains | S11 | |
| AC-UM-31 | Block deleting the only Admin's last account | S11 | |
| AC-UM-32 | Admin without login account not counted | S11 | |
| AC-UM-33 | Deleting the account in use → current session revoked | S6, S11 | |
| AC-UM-34 | Concurrent account deletion | S11 | |
| AC-UM-36 | Microsoft login succeeds | S2 | |
| AC-UM-40 | Inactive user → generic message | S3 | |
| AC-UM-41 | Deleted account → same message as AC-UM-08 | S3 | |
| AC-UM-42 | Own profile | S5 | Second half (other user "not found") moved to CRUD |
| AC-UM-49 | Without Deactivate, reactivate refused | S11 | Reactivate part only; Edit in CRUD |
| AC-UM-51 | Delete L1 → only the L1 session revoked | S6, S11 | |

Moved to the CRUD slice: AC-UM-39 (delete user), AC-UM-18.

### 6.2 Additional ACs for the slice
```
AC-AUTH-01 [AUTH-01, A-19]
Given an Active user with Local login account "an@x.com" and the correct password
When logging in with " AN@X.com " and the correct password
Then it succeeds

AC-AUTH-02 [AUTH-03, A-54, SVC-07]
Given an Active user with a Local login account and no roles
When logging in, calling "me", then calling a test function needing a permission at another service
Then login succeeds; effective permissions are empty; the permission-protected function is refused "permission denied"

AC-AUTH-03 [AUTH-09, UM-03.2]
Given the cases: unknown email; wrong password; deleted account; Inactive user; Deleted user; unmatched External ID; empty email or password
When logging in
Then every case returns the same message and the same kind of result, no per-field errors

AC-AUTH-04 [AUTH-01, A-20]
Given a user with Microsoft login account "a@x.com" and no Local account
When logging in Local "a@x.com" with any password
Then it fails with the generic message

AC-AUTH-05 [AUTH-07, A-40, A-203]
Given a Microsoft login account with External ID "X1", login email "a@x.com"
When logging in with Microsoft using an account with email "a@x.com" but External ID "X2"
Then it fails with the generic message; no user/account is created

AC-AUTH-06 [AUTH-05, A-19]
Given the Microsoft login account with External ID "X1" was deleted
When logging in with Microsoft with External ID "X1"
Then it fails with the generic message

AC-AUTH-07 [AUTH-11]
Given a user with 2 sessions P1, P2
When logging out P1
Then the next request with P1 is refused "unauthenticated" at every service; P2 keeps working

AC-AUTH-08 [AUTH-12]
Given a session that was logged out, revoked, or expired
When logging out with that session
Then success is returned; no new logout audit record; the session stays unusable

AC-AUTH-09 [AUTH-13, UM-10, UM-11]
Given a user with role A (Booking / Bookings / View) and role B (Booking / Bookings / View, Cancel), with DOB, Phone, 1 Local account and 1 Microsoft account
When calling "me"
Then name, email, DOB, phone, 2 roles, 2 login accounts (method, login email), the account in use are shown; effective permissions are exactly View and Cancel of Booking / Bookings, without duplicates; no password

AC-AUTH-10 [AUTH-15, XF-02.7]
Given a logged-in user with role B; test data is changed directly to remove role B (or delete role B, or remove a permission from B)
When the user calls "me" and a function needing that permission at another service
Then "me" no longer has the permission from the next request; the function at the other service is refused "permission denied" for every request starting after T + X (T = when the data change completes)
(Rerun with the real actions in the CRUD slice)

AC-AUTH-11 [AUTH-17, AUTH-21, SVC-04]
Given the test environment sets X short (e.g. 1 minute); a user has an active session that successfully called the test function at all 6 services
When an admin deactivates the user (success received at T), then that session calls all 6 services again
Then requests to identity-service after T are refused "unauthenticated"; requests to every service starting after T + X are refused "unauthenticated"; with notifications working normally, other services refuse within a few seconds after T (measured and recorded, not a pass condition)

AC-AUTH-12 [AUTH-19, AUTH-28, A-204]
Given a user's session was revoked by deactivation
When an admin reactivates the user, then the old session sends a request
Then it is still refused "unauthenticated"; logging in again succeeds

AC-AUTH-13 [SVC-01]
Given a request without authentication data, or with forged/modified data
When calling a business or test function at any service
Then refused "unauthenticated"; health/ping, login, logout still work

AC-AUTH-14 [AUTH-22, A-206]
Given the test environment sets a short session lifetime (e.g. 2 minutes); a user logs in and sends requests continuously within it
When the lifetime counted from login elapses
Then the next request is refused "unauthenticated" even though the session was continuously active (no extension)

AC-AUTH-15 [SVC-05, A-212, A-217]
Given a user has a valid session with an unexpired access token; identity-service is down
When the session calls the test function at client-service before the token expires, then again after it expires (identity-service still down)
Then the first call succeeds; the second is refused "system temporarily unavailable, retry", not "unauthenticated"; when identity-service is back, the same session (still within 8 hours) succeeds

AC-AUTH-16 [AUTH-23, Glossary Admin]
Given a newly initialised system seeded with a provided bootstrap credential
When checking the data
Then every system-defined permission and the default roles of root §3 exist; ≥1 user meets the Admin definition and can log in Local

AC-AUTH-17 [AUTH-25, A-211]
Given the seed has run; an admin changed the Coordinator grants, renamed role Driver, deleted role Case manager, and the bootstrap Admin was deactivated
When the seed runs again
Then no duplicate permissions/roles; Coordinator grants unchanged; "Driver" and "Case manager" are not recreated; the bootstrap Admin stays Inactive, password unchanged

AC-AUTH-18 [AUTH-14, NFR-01]
Given every response, log and audit of the login flow, "me", S11
When checking their content
Then none contains a password (including a wrong password typed by the user)

AC-AUTH-19 [S10, A-201, A-213]
Given one successful login, one failure with a well-formed email, one failure where the email field holds a non-email string
When the tester views the stored audit data
Then all three records exist with time, result, login method; the success has user and login account; the second failure stores the trimmed login email; the third stores no email field value; the failure reason is only in the audit, never returned to the user

AC-AUTH-20 [AUTH-04, AUTH-18]
Given a user logged in with Local L1 on 2 devices and Microsoft M1 on 1 device
When an admin deletes L1
Then both L1 sessions are refused at every service; the M1 session keeps working

AC-AUTH-21 [AUTH-21, SVC-06, concurrency]
Given the test environment sets X short; revocation notifications to the 5 other services are blocked (simulating lost notifications); an admin deactivates user U and receives success at T
When U sends requests to each of the 6 services, starting after T and after T + X
Then identity-service refuses "unauthenticated" every request after T; all 6 services refuse "unauthenticated" every request starting after T + X; U cannot refresh tokens after T; U's requests started before T may complete

AC-AUTH-26 [AUTH-22.1, A-206, A-216]
Given the test environment sets a 3-minute session lifetime, X = 1 minute
When the user sends requests continuously
Then tokens are refreshed automatically without re-login; 3 minutes after login, refresh is refused and requests are refused "unauthenticated"

AC-AUTH-22 [AUTH-10, A-209]
Given the failure branches: unknown email; existing email with wrong password; Inactive user; deleted account
When logging in ≥ 50 times per branch
Then the difference in median response time between any two branches is ≤ 50 ms

AC-AUTH-23 [AUTH-29, AUTH-30, A-52]
Given a user with User / Staff users / View but without User / Login accounts / Delete
When deleting another user's login account
Then "permission denied"; the account is not deleted

AC-AUTH-24 [AUTH-27, AUTH-28, AUTH-30, GEN-06]
Given a soft deleted user, or a non-existent user identifier
When an admin deactivates or reactivates that user
Then "not found"

AC-AUTH-25 [AUTH-27, AUTH-28, AUTH-29, GEN-01]
Given an admin deactivates, reactivates a user and deletes a login account
When the tester views the audit data
Then each action has the actor, time and target
```

### 6.3 Test data
- Users, roles, grants and Microsoft accounts needed by ACs (e.g. AC-AUTH-02, 05, 06, 09, 10, 20; AC-UM-22, 36, 40, 51) are prepared **only in the test environment**, never in the production seed (A-214).
- S7 triggers (remove role, delete role, remove permission) are tested by changing data directly in the test environment, with T = when the test data change completes; AC-UM-18, AC-UM-22, AC-AUTH-10 are fully rerun in the CRUD slice.

## 7. Non-functional requirements
| ID | Requirement | Source |
|---|---|---|
| NFR-01 | Passwords stored non-recoverably. Never present in responses, logs, audit, error messages | NF-01, BR-1 |
| NFR-02 | Session authentication data cannot be guessed/forged; every service can verify it | NF-01 |
| NFR-03 | Email existence not revealed: same message (UM-03.2), timing per A-209 | UM-03.2 |
| NFR-04 | Session revocation and permission changes: immediate at identity-service, at most T + X at other services; identity-service down does not affect unexpired tokens; expiry without refresh returns a distinct result | XF-02.1, XF-02.7, A-205, A-212 |
| NFR-05 | Audit of successful/failed login, logout (valid session), session revocation, S11 actions | A-201, GEN-01 |
| NFR-06 | Login data and session authentication data are only transmitted over encrypted channels between users and the system. Traffic between services on the internal network: pending Q89 | NF-01 |
| NFR-07 | Bootstrap credential and Microsoft integration secrets configured at deployment, never in source code | A-211, NF-05 |

## 8. Dependencies and proposed implementation order
| Step | Content | Depends on | Main ACs |
|---|---|---|---|
| 1 | Base data (user, login account, role, permission) + seed + bootstrap Admin | – | AC-AUTH-16, 17 |
| 2 | Local login + generic error message + login audit | 1 | AC-UM-07, 08, 40, 41; AC-AUTH-01, 03, 04, 18, 19, 22 |
| 3 | Session: issue, expiry, logout | 2 | AC-AUTH-07, 08, 14 |
| 4 | "Me" + own profile | 3 | AC-AUTH-02, 09; AC-UM-42 (first half) |
| 5 | Authentication at every service + SVC-07 test functions + fail closed | 3, 4 | AC-AUTH-13, 15 |
| 6 | S11 (deactivate, reactivate, delete login account, XF-02.6) + session revocation + immediate permission changes | 5 | AC-UM-05, 10, 11, 16, 22, 23, 24, 26, 31..34, 49, 51; AC-AUTH-10, 11, 12, 20, 21, 23, 24, 25 |
| 7 | Microsoft login | 3; tenant configuration (Q82, Q84) | AC-UM-09, 36; AC-AUTH-05, 06 |

Step 7 may run in parallel after step 3. In step 6, BR-2 (AC-UM-51, AC-AUTH-20) is tested with 2 Local login accounts with different login emails for the same user; the Microsoft account part is rerun after step 7. The 03 CRUD slice reuses the revocation behaviour (AUTH-20) and the XF-02.6 check of step 6.

## 9. Edge cases
- A user with Local and Microsoft accounts with the same login email: independent (A-20).
- Login concurrent with deactivation: never yields a session still usable after T + X (AC-AUTH-21).
- Delayed/lost revocation notification: other services may accept requests until T + X (§13).
- A permission removal notification arrives while an old token is still valid: the service applies the latest known state, never reverting to an older one.
- Inactive user with login accounts: cannot log in (AC-UM-50).
- Login account of a deleted user: generic message (A-68).
- A deleted role with remaining assignments: not counted in effective permissions.
- Admin deleting their own account in use: the current session is revoked (BR-3.1).
- Password with leading/trailing spaces: not trimmed (A-208).
- User typing a password into the email field: the audit does not store the value (A-213).

## 10. Assumptions
Root references: A-19, A-20, A-21, A-40, A-41, A-48, A-51, A-52, A-53, A-54, A-56, A-68, A-369. Proposed in this plan and registered in root §7: A-200..A-206, A-208..A-218 (A-207 merged into A-211, number not reused).

## 11. Open questions
Proposed in this plan and registered in root §8: Q80 (Decided, user), Q81, Q82, Q83, Q84, Q85 (Decided-interim), Q86, Q87, Q88, Q89, Q90, Q91.

## 12. Self-decided points (agreed in review R1)
1. "Unauthenticated" is a distinct result kind; "temporarily unavailable" added for fail closed (A-212).
2. ~~Fail closed (A-205, A-212)~~ replaced by Q80 Decided (user, R3).
3. Audit both successful and failed logins (A-201).
4. Default session lifetime 8 hours, absolute (A-206).
5. Password not trimmed (A-208); Microsoft matched by External ID (A-203, A-210).
6. Idempotent seed per A-211.

## 13. Accepted risks
- An account disabled on the Microsoft side after login can still use its OutingCo session until it expires (at most 8 hours). To block immediately, an admin deactivates the user or deletes the login account in OutingCo.
- Token window after revocation (Q80, A-215): when notifications are delayed/lost, a deactivated session, deleted account or removed permission may still be accepted by other services until T + X (default 10 minutes). For faster emergency blocking: reduce X.
- identity-service down: other services keep working for unexpired tokens; after at most X users get "temporarily unavailable" until identity-service is back.
- No rate limit/lockout (Q24, Q81): Local passwords can be guessed; failed-login audit is not rate-limited.
- XF-02.3 has no warning until 04 exists.
