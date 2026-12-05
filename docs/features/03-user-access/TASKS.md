# 03 User & Access Management: Task breakdown

## Revision log
| Round | Date | Content |
|---|---|---|
| R0 | 2026-12-05 | First version, per feature 03 `CLAUDE.md` R2 (final). Lists only the remaining work; implemented identity-service parts are under "Implemented". |
| R1 | 2026-12-05 | Tasks-review R1. #1 user events via the existing Kafka transactional outbox: T03-1 (created, updated), T03-3 (deleted), T03-6/T03-7 (effective permission changed, incl. Route permissions for A-110), T03-8 (deactivated, reactivated, shared event contract). #7 AC-UM-23 split: deactivate (implemented), delete (T03-3), remove role (T03-7). #11 "Implemented" lists real functions; revocation via the outbox; AC-AUTH-01..26 are regression; T03-2 keeps only "other user → not found" and depends on T03-1. #12 A-55 in T03-1; delete role (incl. lockout, AC-UM-18, AC-UM-28) in T03-6; client count per case manager API is in T04-2. |
| R2 | 2026-12-05 | Root R8.2: **translated to English**. R8 notes: the R8 role/permission rollout is T12-0 (12 TASKS.md, A-367); staff DOB (for A-327) and payroll employee ID (T15-7, A-336) are read through T03-8's lookup; A-110 amended (driver compliance via 12). No change to 03 tasks' scope. |
| R3 | 2026-12-05 | Added T03-10 for root A-369 (no Risk assessor/Approver default roles; Outing coordinator takes their permissions). |

## Implemented (identity-service, no task)
Existing functions: Local login (tokens returned directly, no email confirmation code step), Microsoft login, token refresh with rotation and reuse detection, logout, `/me` (name, email, DOB, phone, roles, login accounts without password, effective permissions per AUTH-13), JWKS, session revocation propagated to other services via the Kafka transactional outbox, deactivate/reactivate user, delete login account, Admin lockout guard (deactivate, delete login account), seed (93 permissions, 6 roles, bootstrap Admin).

- Requirements covered: UM-03, UM-03.1, UM-03.2, UM-05 (deactivate, revocation), BR-1 (login), BR-2, BR-3 (deactivate user and delete login account), BR-3.1, BR-4 (self deactivate), Reactivate (A-51), XF-02.1, XF-02.6 (deactivate, delete login account), root seed §3.2, UM-04 (delete), UM-11 (own profile).
- ACs covered: AC-UM-07, 08, 09, 10, 11, 16, 26, 31, 32, 33, 34, 36, 40, 41, 51.
- Parts of ACs owned elsewhere (regression only): AC-UM-05 (deactivate part), AC-UM-22 (via test data change), AC-UM-23 (deactivate part), AC-UM-24 (self-deactivate part), AC-UM-49 (reactivate part), AC-UM-42 (first half).
- Regression: AC-AUTH-01..26 of `AUTH_PLAN.md` rerun on every merge below.

## Tasks
| ID | Name | Scope | Difficulty | Estimated files | Depends on |
|---|---|---|---|---|---|
| T03-1 | staff-user-crud | UM-01 (create, view, list, edit), UM-02, §2 (Active not editable via Edit), A-55, GEN-04, GEN-06. Publishes user created/updated via outbox. AC-UM-01, 02, 03, 04, 05 (create/edit part), 06, 30, 48, 49 (Edit part) | 3 | 10 non-test (controller, 3 DTO, mapper, service, repo/query, migration if needed, event payload, outbox publisher); tests: 7 incl. event contract | – (uses existing auth/seed) |
| T03-2 | my-profile-other-user | UM-11 remainder: opening another user's profile without User / Staff users / View returns "not found" (second half of AC-UM-42). AC-UM-42 | 1 | 0 non-test; tests: 2 (uses T03-1's guard) | T03-1 |
| T03-3 | staff-user-delete | UM-01 (delete), UM-05 (delete), BR-3 (delete user), BR-4 (self delete), A-68, XF-02.6 (delete user). Publishes user deleted. AC-UM-23 (delete part), 24 (self-delete part), 39 | 3 | 5 non-test (service, controller, extended lockout guard, revocation event, deleted payload); tests: 5 | T03-1 |
| T03-4 | login-account-create-view | UM-04 (create, view, list), BR-1, A-19, A-20, A-56. AC-UM-13, 14, 15, 37, 38, 43, 45 | 2 | 7 non-test (controller, 2 DTO, mapper, service, validator, repo query); tests: 5 | – |
| T03-5 | role-crud-permission-list | UM-06 (create, view, list, rename, edit; not delete), UM-07, A-145. AC-UM-17, 19, 46, 47 | 2 | 10 non-test (2 controllers, 4 DTO, 2 mappers, service, repo); tests: 3 | – |
| T03-6 | role-grant-and-delete | UM-08, UM-10 (grant side), UM-06 (delete role), BR-5, XF-02.7, XF-02.6 (remove minimum-set permission and delete role, atomic). Publishes effective-permission changes (incl. Route, A-110) and revocation per XF-02.7. AC-UM-18, 20, 28, 44 | 4 | 7 non-test (2 controllers, 2 DTO, grant service, delete-role service, extended lockout guard, event payload); tests: 7 | T03-5 |
| T03-7 | role-assign-user | UM-09, UM-10 (assign side), XF-02.6 (remove role, atomic), GEN-01 audit, assigning to Inactive users. Publishes effective-permission changes. AC-UM-21, 22, 23 (remove admin role part), 27, 29, 35, 50 | 4 | 5 non-test (controller, DTO, service, extended lockout guard, event); tests: 7 | T03-4, T03-5, T03-6 |
| T03-8 | active-user-eligibility-events | XF-02.2: API listing/checking Active, non-deleted staff users (incl. effective permissions for A-110 warnings, DOB for A-327) for 04, 09, 11, 12, 15. Shared user event contract (created, updated, deactivated, reactivated, deleted, permission changed) and publishing deactivated/reactivated for the existing flow. AC-UM-12 (03 part; pickers tested by 09/11) | 3 | 5 non-test (lookup endpoint, DTO, service, shared event schema, publisher); tests: 5 incl. contract | T03-1 |
| T03-9 | case-manager-guard | XF-02.3, A-21: warn with client count on deactivate, block delete while non-deleted clients (incl. inactive) remain; uses T04-2's count API. AC-UM-25 | 4 | 4 non-test (client query port, extended deactivate/delete service, warning DTO, config); tests: 4 | T03-3, T04-2 |
| T03-10 | seed-role-merge | Root A-369: new installations seed 4 default roles (Administrator, Case manager, Outing coordinator, Driver; Support worker via T12-0); Outing coordinator additionally granted all RiskTemplate / RiskAssessment actions and `Notification / Session emails / Approve`. Existing installations: one-off grant of those permissions to Outing coordinator; existing Risk assessor/Approver roles and their assignments are left untouched (A-211). AC-AUTH-16 regression | 2 | 3 non-test (seed data, one-off migration, seed config); tests: 2 | – |

Event note: all events go through the identity-service Kafka transactional outbox. Consumers (04, 09, 11, 12, 15) apply the latest received state (A-218).

## Coverage
- Every remaining 03 requirement is in exactly one task above or under "Implemented".
- AC-UM-01..51: each in exactly one task or "Implemented". Split ACs (05, 23, 24, 49): each part in exactly one place, stated in Scope.
