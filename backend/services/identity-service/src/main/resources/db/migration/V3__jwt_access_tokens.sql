-- Self-contained access tokens (JWT RS256) + opaque refresh tokens + revocation events. Only touches identity_service_db.

-- The opaque session token becomes the refresh token: only its SHA-256 is stored, rotated on every refresh.
-- Sessions opened before this migration keep working for refresh; their old bearer token is no longer an access token.
ALTER TABLE auth_session RENAME COLUMN token_hash TO refresh_token_hash;
ALTER TABLE auth_session RENAME INDEX uk_auth_session_token TO uk_auth_session_refresh_token;

-- Per-user access version, embedded in access tokens (claim "ver"). Raised when the user's effective permissions or
-- status change; services refuse tokens with a lower version once they receive the event. Missing row = version 0.
-- Kept out of staff_user so a permission change does not touch the user's own audit columns.
CREATE TABLE user_access_version (
    user_id BIGINT NOT NULL,
    version BIGINT NOT NULL,
    PRIMARY KEY (user_id),
    CONSTRAINT fk_user_access_version_user FOREIGN KEY (user_id) REFERENCES staff_user (id)
);

-- Transactional outbox: events are written in the same transaction as the state change and relayed to Kafka
-- afterwards, so an event can never be lost (DB committed) nor be a "ghost" (DB rolled back).
CREATE TABLE outbox_event (
    id           BIGINT       NOT NULL AUTO_INCREMENT,
    event_id     VARCHAR(36)  NOT NULL,
    topic        VARCHAR(100) NOT NULL,
    message_key  VARCHAR(64)  NOT NULL,
    payload      TEXT         NOT NULL,
    created_at   DATETIME(6)  NOT NULL,
    published_at DATETIME(6)  NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_outbox_event_event_id UNIQUE (event_id)
);
CREATE INDEX ix_outbox_event_pending ON outbox_event (published_at, id);
