# 03 User & Access Management

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-03 | First version, written from original spec §3 (now in the `SYSTEM_REQUIREMENTS.md` appendix) (UM-01..UM-10), following root template §10 and XF-02 (owner). |
| R0.1 | 2026-12-03 | Aligned with root R1: renumbered A-43..A-46 → A-53..A-56. BR-3/BR-4 per XF-02.6 R1. A-51, A-52. AC-UM-28..30. |
| R1 | 2026-12-03 | Fixes from review round 1, referencing root R3: Admin = Active user + ≥1 non-deleted login account + minimum permission set; XF-02.6 adds delete login account, atomic. **#1** BR-3 references XF-02.6 R3, adds delete login account; admin deleting their own login account (BR-3.1); AC-UM-31..35 (last account, scenarios A/B, concurrent account deletion / role removal). **#2** No local Admin definition, only references Glossary/A-48 R3. **#3** UM-03.2: every failure case uses the same generic message; AC-UM-36..41. **#4** Split A-54 into A-54 (user without role) and A-68 (no undelete, deleting a user does not delete login accounts); defined "own profile" (UM-11, A-53), AC-UM-42. **#5** Dropped the Sensitive flag for staff DOB/Phone (A-53, pending Q38); Unique column states trim + case-insensitive; role name unique case-insensitively (A-145). **#6** Actor by permission; Reactivate uses Deactivate; Active not editable via Edit; login accounts can be created/roles assigned for Inactive users. **#7** v1 does not edit login accounts; delete user does not cascade. **#8** §7 extended. **#9** BR-6, BR-5.1 reference only. **#10** AC-UM-43..50. **#11** Out of scope clarified; A-22 added to §10; the first bootstrap admin is an operational constraint. No disagreements. |
| R2 (final) | 2026-12-03 | APPROVED round 2, final recommendations applied: (1) BR-2: deleting any login account refuses every session opened with it from the next request; AC-UM-51 added. (2) Dropped the "number pending" label on A-145; A-68 states Q16 applies only to the login email occupancy part. (3) §12 proposes root clarify A-21/XF-02.3 counts non-deleted clients incl. inactive. (4) AC-UM-31 says "user with User / Login accounts / Delete who is not an Admin"; AC-UM-43 Then = "permission denied". |
| R3 | 2026-12-05 | Translated to English. No business rule changes. |

## 1. Purpose & Scope
**Purpose:** manage staff users, login accounts (Local/Microsoft), roles and permissions. Ensure only active users with the right permissions can log in and act.

**In scope:** UM-01..UM-10, UM-11; XF-02 (owner); role/permission seed (root §3).

**Out of scope:**
- Password policy, reset/forgot password, self password change, lockout after repeated failed logins, MFA (Q24).
- SSO auto-provisioning (A-40).
- Editing login accounts (A-68): delete and recreate instead.
- Client login (clients are not users).
- Self sign-up; users editing their own profile.
- Admin-defined permissions (UM-07).
- Physical deletion/anonymisation (Q17).
- **First bootstrap admin** at system initialisation: an operational constraint (the seed creates at least 1 Admin per the root Glossary), not an in-app feature. Operational recommendation: always keep ≥2 Admins and a break-glass procedure outside the app (related to Q24).

## 2. Actors & Permissions
| Resource / Feature / Action | Description | Seed |
|---|---|---|
| User / Staff users / Create, View, Edit, Delete | UM-01 | Admin all; Case mgr, Coordinator: View |
| User / Staff users / Deactivate | UM-01; used for both Deactivate and Reactivate | Admin |
| User / Login accounts / Create, View, Delete | UM-04 | Admin |
| Role / Roles & permissions / Create, View, Edit, Delete | UM-06, UM-07 | Admin |
| Role / Roles & permissions / Grant | UM-08 | Admin |
| Role / Roles & permissions / Assign | UM-09 | Admin |

- Scope: All (no Own).
- The Active field is not editable via Edit; only via Deactivate/Reactivate.
- Password: never shown (NF-01). Staff DOB and Phone are **not** marked sensitive; anyone with `User / Staff users / View` sees them (A-53, pending Q38).
- **Own profile** (UM-11, A-53): exception to GEN-06/GEN-08.
- Login accounts may be created and roles assigned for an Inactive user (this is not "assigned new work" per the Glossary); the user still cannot log in until reactivated.

## 3. Data fields

### 3.1 Staff user
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| First name | Yes | Text ≤50 | – | GEN-07 | – | No |
| Last name | Yes | Text ≤100 | – | GEN-07 | – | No |
| Date of birth | No | Date | – | Not in the future (A-55) | – | No (A-53, pending Q38) |
| Email | Yes | Email ≤254 | – | Email format | Global incl. deleted; trimmed, case-insensitive (A-19) | No |
| Phone | No | Text ≤15 | – | GEN-07 | – | No (A-53, pending Q38) |
| Active | Yes | Yes/No | Yes | Only via Deactivate/Reactivate | – | No |

### 3.2 Login account
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| User | Yes | Staff user | – | User not deleted | – | No |
| Login email | Yes | Email ≤254 | – | Email format | Per login method, among non-deleted accounts; trimmed, case-insensitive (A-20, A-19) | No |
| Login method | Yes | Local / Microsoft (SSO) | Local | – | – | No |
| Password | Yes if Local; forbidden if Microsoft | Secret | – | Policy: Q24 | – | Yes, never shown |
| External ID | Yes if Microsoft (A-56); forbidden if Local | Text | – | – | Global incl. deleted (A-19) | No |

Login accounts are not editable in v1 (A-68).

### 3.3 Role
| Field | Required | Type/Length | Default | Validation | Unique scope | Sensitive? |
|---|---|---|---|---|---|---|
| Name | Yes | Text ≤64 | – | GEN-07 | Among non-deleted roles; trimmed, case-insensitive (A-145) | No |
| Description | No | Text ≤255 | – | GEN-07 | – | No |

### 3.4 Permission (system-defined, read-only)
| Field | Required | Type/Length |
|---|---|---|
| Resource | Yes | Text ≤64 |
| Feature | Yes | Text ≤100 |
| Action | Yes | Text ≤50 |
| Description | No | Text ≤255 |

Relations: Role–Permission (grant) and User–Role (assign) are many-to-many, without duplicates.

## 4. Status lifecycle (Staff user)
| From → To | Trigger | Actor | Preconditions | Side effects |
|---|---|---|---|---|
| Active → Inactive | Deactivate | `User / Staff users / Deactivate` (seed: Admin) | Not self; does not violate XF-02.6 | Sessions revoked immediately: the next request of every session is refused (XF-02.1); every login account blocked (UM-05); cannot be assigned new work (XF-02.2); warning if a case manager (XF-02.3); audit |
| Inactive → Active | Reactivate (A-51) | `User / Staff users / Deactivate` | User not deleted | Can log in again with non-deleted accounts; audit |
| Active/Inactive → Deleted (soft) | Delete | `User / Staff users / Delete` (seed: Admin) | Not self; does not violate XF-02.6; no longer case manager of any non-deleted client, incl. inactive ones (A-21) | As deactivate; hidden from lists (GEN-02); email stays taken (A-19); login accounts are **not** deleted, stay blocked, login email stays taken (A-68); audit |

Forbidden: Deleted → any status (no undelete, A-68).

## 5. Functional requirements
- **UM-01** Admin creates/views/lists/edits/deactivates/deletes staff users.
- **UM-02** Refuse creating (and editing) a user with an email already used by another user, incl. deleted users (A-19). Editing a user while keeping their own email is not a duplicate.
- **UM-03** Log in with login email + password (Local) or Microsoft account (SSO).
  - UM-03.1 Microsoft login must match the External ID of a non-deleted Microsoft login account; no auto-provisioning (A-40).
  - UM-03.2 **Every** login failure (unknown email, wrong password, deleted account, Inactive or Deleted user, unmatched External ID) uses the same generic message, never revealing the reason or whether the email exists.
- **UM-04** Admin creates/views/lists/deletes login accounts for a user. A user may have several accounts. Accounts are not edited (A-68).
- **UM-05** Inactive or deleted user: no login account can log in, existing sessions are revoked (XF-02.1).
- **UM-06** Admin creates/views/lists/renames/edits/deletes roles.
- **UM-07** Admin views the permission list (system-defined, no create/edit/delete).
- **UM-08** Grant/remove permissions on a role; no duplicate grants.
- **UM-09** Assign/remove roles on a user; several roles; no duplicate assignment.
- **UM-10** Effective permissions = union of the permissions of all assigned roles. Role/grant changes take effect from the next request (XF-02.7, read under the T + X bound of A-205).
- **UM-11** `[NEW: from A-53]` Every logged-in user can view their own profile: First/Last name, Email, DOB, Phone, their roles, their login accounts (login method, login email; no password). View only, no edit. Without `User / Staff users / View`, other users still return "not found".

## 6. Business rules
- BR-1 Passwords are never shown, even to admins (NF-01).
- BR-2 A deleted login account cannot log in. Deleting any login account (own or another user's): every session opened with that account is refused from the next request; sessions opened with the user's other accounts are unaffected.
- BR-3 Lockout: per XF-02.6 and the "Admin" definition in root Glossary/A-48 (R3). This file does not redefine it. Actions blocked when they bring the Admin count to 0: deactivate/delete user, remove a role from a user, delete role, remove a minimum-set permission from a role, **delete login account**. The check is atomic: two concurrent actions cannot both succeed if their combined result brings the Admin count to 0.
  - BR-3.1 An admin may delete their own login account if ≥1 non-deleted account remains afterwards. Deleting their own last account is blocked (self-removal of Admin status, XF-02.6). Deleting the account used by the current session is allowed; that session is revoked.
- BR-4 Users cannot remove their own admin rights, nor deactivate/delete themselves (XF-02.6).
- BR-5 Deleting an assigned role: warn with the number of affected users, delete after confirmation; blocked if it violates BR-3 (XF-02.7).
- BR-6 "Not found" / "permission denied" messages: per GEN-06 (A-41, A-52). Audit: per GEN-01.

## 7. Cross-feature impacts
- **Upstream:** none (root).
- **Downstream (XF-02 owner):**
  - 04: inactive/deleted users cannot be chosen as case manager when creating or reassigning a client (XF-02.2). Inactive case manager → client shows a flag. Delete user is blocked while they are case manager of any non-deleted client, incl. inactive clients; the client count in the deactivate warning is computed the same way (XF-02.3, A-21).
  - 09: an inactive **or deleted** driver cannot Start a route; the driver must be changed (XF-02.4).
  - 11: inactive/deleted members are skipped when sending (XF-02.5, A-22); inactive users cannot be added to a group (XF-02.2).
  - All: permission checks GEN-08 use effective permissions (UM-10).

## 8. Edge cases & error conditions
- Duplicate email differing in case or with leading/trailing spaces → refused.
- Email of a deleted user → cannot be reused (A-19, Q16).
- Login email of an account belonging to a deleted user → stays taken (A-68).
- Local without password / with External ID; Microsoft without External ID / with password → validation error.
- Creating a login account for a deleted user → "not found".
- Active user without login account → cannot log in; not counted as Admin.
- User without any role → can log in, can do nothing except UM-11 (A-54).
- Two admins concurrently deactivating, deleting accounts of or removing roles from each other → only one action succeeds.
- Local login email equal to a Microsoft login email → allowed (A-20).
- Renaming a role to the name of a deleted role → allowed.

## 9. Acceptance criteria
```
AC-UM-01 [UM-01]
Given an admin is logged in
When creating a user First name "An", Last name "Nguyen", Email "an@x.com"
Then the user is created, Active = Yes, created by/at recorded

AC-UM-02 [UM-01, GEN-07]
Given an admin creates a user
When First name has 51 characters, Last name 101 or Email 255
Then not saved, per-field errors; 50/100/254 characters save

AC-UM-03 [UM-02, A-19]
Given a user with email "an@x.com" exists
When creating or editing another user with email " AN@x.com "
Then refused, email already used

AC-UM-04 [UM-02, A-19]
Given user email "b@x.com" was soft deleted
When creating a new user with "b@x.com"
Then refused

AC-UM-05 [UM-01, GEN-08, A-52]
Given a user with only the Case manager role (has User / Staff users / View)
When trying to create, edit or deactivate a staff user
Then refused "permission denied"

AC-UM-06 [UM-01, GEN-06]
Given a soft deleted user
When accessing that record directly
Then "not found", the user is not in the list

AC-UM-07 [UM-03]
Given an Active user with a Local login account and the correct password
When logging in with login email + password
Then login succeeds

AC-UM-08 [UM-03.2]
Given an unknown login email, or a wrong password
When logging in
Then it fails with the same generic message

AC-UM-09 [UM-03.1, A-40]
Given a Microsoft account whose External ID matches no login account
When logging in with Microsoft
Then it fails with the generic message, no new user is created

AC-UM-10 [UM-05, XF-02.1, GEN-03]
Given a user with 2 login accounts (Local + Microsoft) and an open session
When an admin deactivates the user
Then the next request of that session is refused; neither account can log in

AC-UM-11 [UM-05, A-51]
Given an Inactive user is reactivated
When logging in with a non-deleted account
Then it succeeds

AC-UM-12 [XF-02.2, GEN-03]
Given an Inactive user
When a coordinator picks a driver for a new route or an admin adds members to an email group
Then the user is not in the selection list; a direct submission is refused

AC-UM-13 [UM-04, NF-01]
Given an admin views a user's Local login account
When opening the detail
Then the password is not shown in any form

AC-UM-14 [UM-04, A-20]
Given a user already has a Local login account "a@x.com"
When creating another Local account "A@x.com" for any user
Then refused; creating a Microsoft account "a@x.com" (new External ID) is allowed

AC-UM-15 [UM-04]
Given an admin creates a Local login account
When there is no password
Then error: Password required

AC-UM-16 [UM-04, UM-05]
Given a login account is deleted
When logging in with that account
Then it fails with the generic message; the user's other accounts still work

AC-UM-17 [UM-06, GEN-07, A-145]
Given a role "Driver" exists
When creating/renaming another role to "driver", or a 65-character name
Then refused; a 64-character name is allowed

AC-UM-18 [UM-06, XF-02.7]
Given role "Driver" is assigned to 3 users
When the admin deletes the role
Then a warning shows 3 affected users; after confirmation the 3 users lose the role's permissions from the next request

AC-UM-19 [UM-07]
Given an admin views the permission list
When trying to create/edit/delete a permission
Then those actions do not exist; the list is paginated and sortable

AC-UM-20 [UM-08]
Given a role already has permission "Booking / Bookings / Cancel"
When granting the same permission again
Then refused (no duplicates)

AC-UM-21 [UM-09]
Given a user already has the Coordinator role
When assigning Coordinator again
Then refused; assigning Driver as well is allowed

AC-UM-22 [UM-10]
Given a user has role A (Booking View) and role B (Booking Cancel)
When the user cancels a booking
Then allowed; after role B is removed the next request is refused

AC-UM-23 [XF-02.6]
Given only one Admin remains
When that admin or someone else deactivates/deletes this Admin, or removes their admin role
Then blocked

AC-UM-24 [XF-02.6]
Given any admin
When deactivating or deleting themselves
Then blocked

AC-UM-25 [XF-02.3, A-21]
Given a user is case manager of 5 non-deleted clients (1 of them inactive)
When an admin deactivates the user
Then a warning shows 5 clients, allowed; delete is blocked until all 5 are reassigned

AC-UM-26 [XF-02.6, concurrency]
Given 2 Admins remain
When each concurrently deactivates the other
Then only one action succeeds, at least 1 Admin always remains

AC-UM-27 [GEN-01]
Given an admin assigns a role to a user
When viewing the audit
Then the actor and time are visible

AC-UM-28 [UM-08, XF-02.6]
Given only role "Administrator" carries Role / Roles & permissions / Assign and there is only 1 Admin
When removing that permission from the role, or deleting role "Administrator"
Then blocked

AC-UM-29 [UM-09, XF-02.6]
Given 2 Admins A and B remain
When A removes the admin role from B
Then allowed; A then removing their own admin role is blocked

AC-UM-30 [GEN-06, A-41]
Given a user without User / Staff users / View
When directly accessing another staff user
Then "not found"

AC-UM-31 [XF-02.6, BR-3]
Given the only Admin has exactly 1 non-deleted login account
When a user with User / Login accounts / Delete who is not an Admin, or that admin, deletes this account
Then blocked

AC-UM-32 [XF-02.6, BR-3]
Given user A has the full Admin permissions and a login account; user B has the permissions but no login account (B is not an Admin)
When a user with Deactivate deactivates A
Then blocked, because A is the only Admin

AC-UM-33 [BR-3.1]
Given Admin A has 2 login accounts and another Admin exists
When A deletes the account used by the current session
Then it succeeds, the current session is revoked; A can log in again with the remaining account

AC-UM-34 [XF-02.6, concurrency]
Given 2 Admins A, B remain, each with exactly 1 login account
When A deletes B's account and B deletes A's account concurrently
Then only one action succeeds; at least 1 Admin always remains

AC-UM-35 [XF-02.6, concurrency]
Given 2 Admins A, B remain
When A removes the admin role from B and B removes it from A concurrently
Then only one action succeeds

AC-UM-36 [UM-03, UM-03.1]
Given an Active user with a Microsoft login account whose External ID matches
When logging in with Microsoft
Then it succeeds

AC-UM-37 [UM-04, A-19]
Given External ID "X1" belongs to a deleted login account
When creating a new Microsoft login account with External ID "X1"
Then refused

AC-UM-38 [UM-04, A-56]
Given an admin creates a Microsoft login account
When External ID is missing, or a password is entered
Then per-field errors

AC-UM-39 [UM-05]
Given a user with a Local login account and an open session
When an admin deletes the user
Then the next request of the session is refused; login fails with the generic message

AC-UM-40 [UM-03.2, UM-05]
Given an Inactive user with a Local account and correct password and a Microsoft account with matching External ID
When logging in with each account
Then both fail with the same generic message as AC-UM-08

AC-UM-41 [UM-03.2]
Given a deleted login account
When logging in with the correct old email/password
Then the message is identical to AC-UM-08

AC-UM-42 [UM-11, A-53]
Given a user with only the Driver role (no User / Staff users / View)
When viewing their own profile, then opening another user's profile directly
Then they see their name, email, DOB, phone, roles and login accounts (no password), with no edit action; the other user returns "not found"

AC-UM-43 [UM-04, A-52]
Given a coordinator with User / Staff users / View but without User / Login accounts / Create
When creating a login account for a viewable user
Then "permission denied"

AC-UM-44 [UM-06, UM-08, UM-09, A-52]
Given a user with Role / Roles & permissions / View but without Create, Grant, Assign
When creating a role, granting a permission, assigning a role
Then each action is refused "permission denied"

AC-UM-45 [UM-04, GEN-07]
Given creating a login account
When the login email has 255 characters
Then error; 254 characters is allowed

AC-UM-46 [UM-06, GEN-07]
Given creating a role
When the description has 256 characters
Then error; 255 characters is allowed

AC-UM-47 [UM-06, A-19]
Given role "Temp" was deleted
When renaming another role to "Temp"
Then allowed

AC-UM-48 [UM-02]
Given a user with email "an@x.com"
When editing that user's Phone, keeping the email
Then saved, no duplicate error

AC-UM-49 [§2, A-51]
Given a user with Staff users / Edit but without Deactivate
When changing Active via Edit, or reactivating
Then Active cannot be changed via Edit; reactivate is refused "permission denied"

AC-UM-50 [§2]
Given an Inactive user
When an admin creates a login account or assigns a role for the user
Then it succeeds; the user still cannot log in until reactivated

AC-UM-51 [UM-04, BR-2]
Given user U is logged in with Local login account L1 and has another session with Microsoft account M1
When an admin deletes L1
Then the next request of the L1 session is refused; the M1 session keeps working; logging in again with L1 fails with the generic message
```

## 10. Assumptions
A-19, A-20, A-21, A-22, A-25 (scope), A-36, A-40, A-41, A-48 (R3), A-51, A-52, A-53, A-54, A-55, A-56, A-68, A-145 (all registered in root §7).

## 11. Open questions
- Q15 (scope), Q16 (email reuse), Q17 (erasure, blocks go-live), Q24 (password policy, reset, MFA, provisioning; raise the risk of the only admin forgetting their password, a break-glass procedure is needed), Q38 (separate view permission for staff DOB/Phone).
