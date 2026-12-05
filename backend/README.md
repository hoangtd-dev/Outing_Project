# OutingCo Backend

Spring Boot 3.3 / Java 21 / Gradle (Kotlin DSL) multi-module. The **Authentication** slice is implemented (03 user-access, `docs/features/03-user-access/AUTH_PLAN.md`). The other services so far only have `GET /api/<service>/ping`, `/actuator/health` and the shared authentication.

## Service split and feature mapping

| Service | Port (local) | MySQL schema | Feature | Reason for the split |
|---|---|---|---|---|
| identity-service | 8081 | `identity_service_db` | 03 user-access | Staff users, login accounts, roles/permissions. Source of effective permissions (GEN-08) and owner of XF-02. Every service needs it. |
| client-service | 8082 | `client_service_db` | 04 client-management (incl. service prices) | Sensitive client data (NF-02) kept in one place. Own lifecycle, independent of the outing schedule. |
| venue-service | 8083 | `venue_service_db` | 05 venue + 06 venue-risk-assessment | Assessments are tightly bound to venues (RA-13 "current assessment", XF-03 template/assessment). Splitting them would make almost every request call REST back and forth. |
| outing-service | 8084 | `outing_service_db` | 07 events-sessions + 08 bookings-attendance + 10 feedback | Sessions and bookings share invariants (capacity, waitlist XF-06, cancel XF-01, complete XF-07, editing after publish XF-05). Feedback depends on Attended bookings (XF-04). In one service these rules run in a local transaction, no saga needed. |
| transport-service | 8085 | `transport_service_db` | 09 transport-routes | Calls external routing/geocoding (TR-03) and serves a separate user group, drivers. Uses a read model of Confirmed bookings received via Kafka. |
| notification-service | 8086 | `notification_service_db` | 11 notifications | Email templates, email groups, session emails (Draft → Approved → Sent/Failed). Sending mail is async, reacting to session events (XF-01). |

Planned communication (details settled per feature, not implemented in the skeleton):
- Synchronous REST when data is needed immediately to build a response. Example: outing → venue to check the current assessment when publishing a session; outing → client to check the client is Active when booking.
- Kafka when something happens and another service reacts or syncs a read model. Example: `session.cancelled` to transport/notification; `booking.confirmed` to transport; `user.deactivated` for XF-02. Topics are named `<domain>.<event-name>`, payloads carry `eventId`, `occurredAt`, consumers must be idempotent.

No API gateway: the `microservice-architecture` skill does not require one and no requirement needs it yet. Once a frontend exists, a reverse proxy (Nginx/Gateway) can route by the `/api/<service>` prefix. To be decided by pm-reviewer/the user.

## Structure

```
backend/
├── settings.gradle.kts, build.gradle.kts, gradle/libs.versions.toml  # Spring Boot 3.3.5, MapStruct, springdoc
├── common/                      # shared foundation only, auto-configured via AutoConfiguration.imports
│   └── com/outingco/common/
│       ├── audit/               # BaseAuditedEntity (GEN-01), SoftDeletableEntity (GEN-02), ActivatableEntity (GEN-03), SecurityAuditorAware
│       ├── domain/Address       # @Embeddable (GEN-09, lengths per A-152)
│       ├── dto/                 # PageResponse (GEN-04), AddressRequest
│       ├── validation/          # @CompleteAddress (A-39)
│       ├── exception/           # ErrorCode, ErrorResponse, NotFound/PermissionDenied/BusinessRule, GlobalExceptionHandler (GEN-06, A-52, GEN-07)
│       ├── security/            # Permission (Resource/Feature/Action), PermissionChecker hook (GEN-08), CommonSecurityConfig
│       └── config/              # CommonAutoConfiguration (JPA auditing, handler, security)
├── services/<name>-service/
│   ├── Dockerfile               # multi-stage, runs as a non-root user, with HEALTHCHECK
│   └── src/main/java/com/outingco/<name>/
│       ├── controller/ service/(impl) repository/ entity/ dto/(request,response) mapper/
│       ├── exception/ config/ client/ messaging/
│       └── <Name>ServiceApplication.java
│   └── src/main/resources/application.yml, application-docker.yml, db/migration/V1__init.sql
├── docker/mysql/init/01-schemas.sh   # one schema and one user per service, each user GRANTed only on its own schema
├── docker-compose.yml
└── .env.example
```

## Authentication (AUTH_PLAN slice)

### Mechanism (self-contained JWT + denylist via Kafka; replaces the former synchronous introspection)
- Login/refresh at identity-service return:
  - an **access token**: JWT signed **RS256** (`typ=at+jwt`, header `kid`), short-lived (`ACCESS_TOKEN_TTL`, default `PT10M`). Claims: `iss`, `aud=outingco`, `sub`=userId, `sid`=sessionId, `lac`=loginAccountId, `perms`=effective permissions (`Resource/Feature/Action`), `ver`=the user's access version, `iat`, `exp`, `jti`. `exp` never exceeds the session's absolute limit.
  - an opaque **refresh token** (256 bit); the DB stores only its SHA-256, and it is **rotated** on every refresh (the old token dies immediately).
  - **Refresh token reuse detection**: identity remembers the hash of the token just rotated. Reusing the old token within 10 s (`refresh-reuse-grace`, usually 2 tabs refreshing at once) → 401, the session stays. After 10 s → treated as leaked: **the whole session is revoked** (`REFRESH_REUSE`, audited, `identity.session.revoked` published), 401 returned.
- Sessions still expire **absolutely** `SESSION_DURATION` (default `PT8H`) after login (A-206): refresh after that point → 401; access tokens issued near the end get `exp` = the session limit.
- Send the access token to every service: `Authorization: Bearer <accessToken>`. On 401 (expired or permissions changed) the client refreshes once; if refresh also returns 401, log in again.
- **The other 5 services never call identity-service while handling a request** (`TokenVerificationConfig` in `common`):
  1. Signature checked with the public keys of identity's public JWKS `GET /.well-known/jwks.json`: loaded at startup, refreshed every `JWKS_REFRESH_INTERVAL` (5 minutes), background refresh (rate-limited to 30 s) on an unknown `kid`; `JWT_FALLBACK_PUBLIC_KEYS` is the fallback when the JWKS cannot be loaded. Bad signature/unknown `kid`/expired/wrong `iss`/`aud` → 401.
  2. A local (in-memory) denylist fed by 2 Kafka topics published by identity: `identity.session.revoked` (revoked sessionId: logout, deactivate, login account deleted) and `identity.user.access-changed` (the user's new access version: permissions changed, user deactivated). A token whose `sid` is denylisted or whose `ver` is below the known version → 401. Denylist entries expire after `JWT_MAX_TOKEN_LIFETIME` + 2×clock skew (no valid token can match after that). On restart the topics are replayed from `now - (max lifetime + skew)` to rebuild the denylist.
  3. **No more 503 because of Kafka** (coordinator decision, A-218): when Kafka is slow/down, services still accept unexpired tokens; tokens known to be revoked still get 401. Bound X = `JWT_MAX_TOKEN_LIFETIME` (default `PT10M`): tokens with `exp - iat` > X are refused, so a misconfigured `ACCESS_TOKEN_TTL` cannot break the bound (identity refuses to start if TTL > X). 503 `SERVICE_UNAVAILABLE` only remains when a service has **no public key at all** to verify with (JWKS not loaded and no `JWT_FALLBACK_PUBLIC_KEYS`).
- **identity-service** still checks locally as before: access token signature + expiry, then session/user/login account in the DB and permissions read directly from the DB on every request → revocation and permission changes take effect immediately at identity.
- Event publishing: identity writes events to the `outbox_event` table **in the same transaction** as the change (session revocation, access version bump); `OutboxRelay` pushes them to Kafka every `OUTBOX_POLL_INTERVAL_MS` (200 ms), at-least-once; consumers are idempotent (add to a set / take the max version). Topics are declared at startup (`IdentityTopicsConfig`, broker auto-create disabled), key = userId, 3 partitions, 1-day retention.
- CRUD slice: every action changing a user's effective permissions (assign/remove role, add/remove a role grant, delete role) must call `UserAccessVersionService.permissionsChanged(userIds)` in the same transaction; delete user calls `SessionRevocationService.revokeAllForUser(..., USER_DELETED, ...)` and `UserAccessVersionService.raise(userId, USER_DELETED)`.

#### Revocation delay (change from the "immediate" A-205/Q80)
- identity-service: immediate (DB check).
- Other services, normal case: outbox relay time (≤ ~0.2 s + Kafka send time) + consumer poll loop (≤ ~0.5 s) → usually under 1 s.
- Hard guarantee: every token revoked at T is refused by every service at the latest at T + X (X = `JWT_MAX_TOKEN_LIFETIME`, default 10 minutes), even when events are delayed/lost or Kafka is down. Refresh after T is refused by identity immediately.
- Worst case (Kafka down/slow on either side): events wait in the outbox (not lost); issued tokens are still accepted by other services until **their `exp`, at most X**; refresh is refused by identity immediately so they cannot be extended.
- identity-service/JWKS unavailable: other services keep verifying with the loaded/fallback keys, unexpired tokens still get 200; refresh returns 503 until identity is back, then the same session continues (A-212).

#### Signing keys and rotation
- `JWT_SIGNING_KEYS=kid:base64-PKCS8[,kid:...]` (RSA ≥ 2048 bit); `JWT_ACTIVE_KEY_ID` is required with several keys. No key → identity does not start (profile `test` allows a temporary key generated at runtime).
- Generate a key: `echo "k1:$(openssl genpkey -algorithm RSA -pkeyopt rsa_keygen_bits:2048 | openssl pkcs8 -topk8 -nocrypt -outform DER | base64 | tr -d '\n')"`.
- Rotation: (1) add the new key to `JWT_SIGNING_KEYS`, keep the old one active, deploy, wait ≥ `JWKS_REFRESH_INTERVAL`; (2) switch `JWT_ACTIVE_KEY_ID` to the new key; (3) after ≥ `ACCESS_TOKEN_TTL` remove the old key. Every listed key is published in the JWKS and accepted for verification.

| Result | HTTP | `code` in body |
|---|---|---|
| Unauthenticated (missing/forged/expired/revoked) | 401 | `UNAUTHENTICATED` |
| Login failed (any reason, same message) | 401 | `LOGIN_FAILED` |
| Permission denied | 403 | `PERMISSION_DENIED` |
| Not found | 404 | `NOT_FOUND` |
| Blocked by a rule (BR-4, XF-02.6, invalid transition) | 409 | `BUSINESS_RULE_VIOLATION` (message states the reason) |
| Temporarily unavailable | 503 | `SERVICE_UNAVAILABLE` |

### Endpoints (identity-service)
| Method | Path | Auth | Notes |
|---|---|---|---|
| POST | `/api/identity/auth/login` | public | `{"loginEmail","password"}` → 200 `{"accessToken","tokenType":"Bearer","expiresAt"` (session absolute limit)`,"accessTokenExpiresAt","refreshToken"}`; failure → 401 `LOGIN_FAILED` (one generic message) |
| POST | `/api/identity/auth/login/microsoft` | public | `{"idToken"}`: Entra ID ID token obtained by the frontend; matched by External ID = claim `oid` |
| POST | `/api/identity/auth/refresh` | public | `{"refreshToken"}` → same format as login; the refresh token rotates. 401 `UNAUTHENTICATED` when the session is revoked/past 8 h, the user inactive, the login account deleted, the token unknown/already used; 503 when the DB does not respond |
| POST | `/api/identity/auth/logout` | public (reads Bearer, accepting an expired token with a valid signature; or body `{"refreshToken"}`) | Always 204. Revokes the session (and its refresh token) and publishes `identity.session.revoked` |
| GET | `/.well-known/jwks.json` | public | Public keys for services to verify access tokens |
| GET | `/api/identity/me` | session | Profile, roles, login accounts, effective permissions (UM-10/11) |
| POST | `/api/identity/users/{userId}/deactivate` | `User / Staff users / Deactivate` | Revokes every session |
| POST | `/api/identity/users/{userId}/reactivate` | `User / Staff users / Deactivate` | Does not restore old sessions |
| DELETE | `/api/identity/users/{userId}/login-accounts/{id}` | `User / Login accounts / Delete` | Revokes that account's sessions |

The internal endpoint `POST /internal/identity/sessions/introspect` and the `X-Internal-Api-Key` header (`INTERNAL_API_KEY`) **were removed** because no service uses them any more.

SVC-07 test functions (only with the Spring profile `test`, never in production): `GET /api/<service>/auth-probe/authenticated` and `GET /api/<service>/auth-probe/permission` (permission: identity `User/Staff users/View`, client `Client/Profiles/View`, venue `Venue/Venues/View`, outing `Session/Sessions/View`, transport `Route/Routes & stops/View`, notification `Notification/Email templates/View`).

### Environment variables
| Variable | Service | Required | Meaning |
|---|---|---|---|
| `JWT_SIGNING_KEYS` | identity | Yes | `kid:base64-PKCS8` RSA ≥ 2048 bit, comma separated |
| `JWT_ACTIVE_KEY_ID` | identity | With > 1 key | `kid` that signs new tokens |
| `ACCESS_TOKEN_TTL` | identity | No | Default `PT10M`; must be ≤ the other services' `JWT_MAX_TOKEN_LIFETIME` |
| `JWT_ISSUER` | all 6 | No | Default `outingco-identity`, must match everywhere |
| `IDENTITY_JWKS_URI` | other 5 services | Yes (set by compose) | identity's JWKS |
| `JWKS_REFRESH_INTERVAL` | other 5 services | No | Default `PT5M` |
| `JWT_FALLBACK_PUBLIC_KEYS` | other 5 services | No | Fallback `kid:base64-X509` when the JWKS cannot be loaded |
| `JWT_MAX_TOKEN_LIFETIME` | all 6 | No | X (A-218), default `PT10M`; tokens with a larger `exp - iat` are refused; also the denylist TTL. identity does not start if `ACCESS_TOKEN_TTL` is larger |
| `REVOCATION_TOPIC_PARTITIONS`, `REVOCATION_TOPIC_REPLICATION_FACTOR` | all 6 | No | Default 3 / 1 (production should use ≥ 3 replicas) |
| `OUTBOX_POLL_INTERVAL_MS` | identity | No | Default 200 |
| `BOOTSTRAP_ADMIN_EMAIL`, `BOOTSTRAP_ADMIN_PASSWORD` | identity | First initialisation | Bootstrap Admin (Local). Missing on the first start → identity-service does not start, with a clear error. Ignored on later starts, never recreated/reset |
| `BOOTSTRAP_ADMIN_FIRST_NAME`, `BOOTSTRAP_ADMIN_LAST_NAME` | identity | No | Default `System` / `Administrator` |
| `SESSION_DURATION` | identity | No | ISO-8601, default `PT8H` (profile `test`: `PT2M`) |
| `BCRYPT_STRENGTH` | identity | No | Default 12 |
| `MICROSOFT_TENANT_ID`, `MICROSOFT_CLIENT_ID` | identity | No | Empty → Microsoft login always fails (pending Q82/Q84) |

### First login
```bash
cp .env.example .env    # fill in DB passwords, JWT_SIGNING_KEYS, BOOTSTRAP_ADMIN_EMAIL/PASSWORD
docker compose up --build
LOGIN=$(curl -s -X POST localhost:8081/api/identity/auth/login -H 'Content-Type: application/json' \
  -d '{"loginEmail":"<BOOTSTRAP_ADMIN_EMAIL>","password":"<BOOTSTRAP_ADMIN_PASSWORD>"}')
TOKEN=$(echo "$LOGIN" | jq -r .accessToken); REFRESH=$(echo "$LOGIN" | jq -r .refreshToken)
curl -s localhost:8081/api/identity/me -H "Authorization: Bearer $TOKEN"
curl -s -X POST localhost:8081/api/identity/auth/refresh -H 'Content-Type: application/json' -d "{\"refreshToken\":\"$REFRESH\"}"
curl -s -X POST localhost:8081/api/identity/auth/logout -H "Authorization: Bearer $TOKEN"
```

### Seed (A-211)
First start: every system-defined permission (root §3.2), the default roles with their default grants, 1 bootstrap Admin. The `seed_marker` table records what was seeded, so re-runs never recreate renamed/deleted roles, never touch grants an admin changed, and never recreate/reset the bootstrap Admin. New permissions in later releases are added to the catalogue but not auto-granted (Q87). Test data lives only in test code (A-214).

## How to run

```bash
# build (skip tests)
./gradlew build -x test

# tests: unit + integration (Testcontainers MySQL/Kafka); integration tests are skipped automatically without Docker
# Docker Engine 29+: build.gradle.kts sets api.version=1.44 for Testcontainers
./gradlew test

# run the whole stack
cp .env.example .env   # set passwords
docker compose up --build
curl localhost:8081/api/identity/ping
```

Running one service from the IDE needs a local MySQL/Kafka and the variables `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`, `KAFKA_BOOTSTRAP_SERVERS` (identity also `JWT_SIGNING_KEYS`, and on first start `BOOTSTRAP_ADMIN_EMAIL`, `BOOTSTRAP_ADMIN_PASSWORD`; other services also `IDENTITY_JWKS_URI`).

## Conventions for feature implementers

- Entities extend `ActivatableEntity`, `SoftDeletableEntity` or `BaseAuditedEntity`, and add `@SQLRestriction("deleted = false")` when they use soft delete.
- Missing, deleted or not viewable → throw `NotFoundException`. Viewable but the action is not permitted → throw `PermissionDeniedException`.
- Check permissions with `@PreAuthorize("@permissionChecker.has('Venue','Venues','Create')")` or `permissionChecker.require(...)`. Own/All scope is handled by the service owning the data.
- Current caller: `CurrentUser.require()` (userId, loginAccountId, permissions). Never read/parse the token yourself, never cache session check results beyond the shared denylist (SVC-06).
- CRUD slice: actions that may reduce the Admin count must call `AdminLockoutPolicy.lock()` first; delete user uses `SessionRevocationService.revokeAllForUser(..., USER_DELETED, ...)` (AUTH-20).
- Migrations only touch the service's own schema (`V2__...`). Never query another service's schema.
