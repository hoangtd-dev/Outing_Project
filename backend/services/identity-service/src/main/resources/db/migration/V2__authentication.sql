-- 03 user-access, Authentication slice (AUTH_PLAN). Only touches schema identity_service_db.
-- Uniqueness "among non-deleted rows" is enforced with STORED generated keys that are NULL once deleted
-- (MySQL unique indexes allow many NULLs). Global uniqueness (user email, External ID) uses plain unique keys (A-19).

CREATE TABLE staff_user (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    first_name       VARCHAR(50)  NOT NULL,
    last_name        VARCHAR(100) NOT NULL,
    email            VARCHAR(254) NOT NULL,
    email_normalized VARCHAR(254) NOT NULL,
    date_of_birth    DATE         NULL,
    phone            VARCHAR(15)  NULL,
    active           BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted          BOOLEAN      NOT NULL DEFAULT FALSE,
    deleted_at       DATETIME(6)  NULL,
    deleted_by       VARCHAR(64)  NULL,
    created_at       DATETIME(6)  NOT NULL,
    created_by       VARCHAR(64)  NULL,
    updated_at       DATETIME(6)  NOT NULL,
    updated_by       VARCHAR(64)  NULL,
    version          BIGINT       NOT NULL DEFAULT 0,
    PRIMARY KEY (id),
    CONSTRAINT uk_staff_user_email UNIQUE (email_normalized)
);

CREATE TABLE login_account (
    id                     BIGINT       NOT NULL AUTO_INCREMENT,
    user_id                BIGINT       NOT NULL,
    login_method           VARCHAR(16)  NOT NULL,
    login_email            VARCHAR(254) NOT NULL,
    login_email_normalized VARCHAR(254) NOT NULL,
    password_hash          VARCHAR(255) NULL,
    external_id            VARCHAR(255) NULL,
    deleted                BOOLEAN      NOT NULL DEFAULT FALSE,
    deleted_at             DATETIME(6)  NULL,
    deleted_by             VARCHAR(64)  NULL,
    created_at             DATETIME(6)  NOT NULL,
    created_by             VARCHAR(64)  NULL,
    updated_at             DATETIME(6)  NOT NULL,
    updated_by             VARCHAR(64)  NULL,
    version                BIGINT       NOT NULL DEFAULT 0,
    active_login_key       VARCHAR(272) GENERATED ALWAYS AS
        (IF(deleted, NULL, CONCAT(login_method, ':', login_email_normalized))) STORED,
    PRIMARY KEY (id),
    CONSTRAINT fk_login_account_user FOREIGN KEY (user_id) REFERENCES staff_user (id),
    CONSTRAINT uk_login_account_active_login UNIQUE (active_login_key),       -- A-20
    CONSTRAINT uk_login_account_external_id UNIQUE (external_id),             -- A-19 global, incl. deleted
    CONSTRAINT ck_login_account_method CHECK (login_method IN ('LOCAL', 'MICROSOFT')),
    CONSTRAINT ck_login_account_credentials CHECK (
        (login_method = 'LOCAL' AND password_hash IS NOT NULL AND external_id IS NULL)
        OR (login_method = 'MICROSOFT' AND password_hash IS NULL AND external_id IS NOT NULL))
);
CREATE INDEX ix_login_account_user ON login_account (user_id, deleted);

CREATE TABLE app_role (
    id              BIGINT       NOT NULL AUTO_INCREMENT,
    name            VARCHAR(64)  NOT NULL,
    name_normalized VARCHAR(64)  NOT NULL,
    description     VARCHAR(255) NULL,
    deleted         BOOLEAN      NOT NULL DEFAULT FALSE,
    deleted_at      DATETIME(6)  NULL,
    deleted_by      VARCHAR(64)  NULL,
    created_at      DATETIME(6)  NOT NULL,
    created_by      VARCHAR(64)  NULL,
    updated_at      DATETIME(6)  NOT NULL,
    updated_by      VARCHAR(64)  NULL,
    version         BIGINT       NOT NULL DEFAULT 0,
    active_name_key VARCHAR(64) GENERATED ALWAYS AS (IF(deleted, NULL, name_normalized)) STORED,
    PRIMARY KEY (id),
    CONSTRAINT uk_app_role_active_name UNIQUE (active_name_key)                -- A-145
);

-- System-defined, read-only catalogue (UM-07, root §3.2).
CREATE TABLE app_permission (
    id          BIGINT       NOT NULL AUTO_INCREMENT,
    resource    VARCHAR(64)  NOT NULL,
    feature     VARCHAR(100) NOT NULL,
    action      VARCHAR(50)  NOT NULL,
    description VARCHAR(255) NULL,
    created_at  DATETIME(6)  NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_app_permission_triple UNIQUE (resource, feature, action)
);

CREATE TABLE role_permission (
    role_id       BIGINT NOT NULL,
    permission_id BIGINT NOT NULL,
    PRIMARY KEY (role_id, permission_id),
    CONSTRAINT fk_role_permission_role FOREIGN KEY (role_id) REFERENCES app_role (id),
    CONSTRAINT fk_role_permission_permission FOREIGN KEY (permission_id) REFERENCES app_permission (id)
);

CREATE TABLE user_role (
    user_id BIGINT NOT NULL,
    role_id BIGINT NOT NULL,
    PRIMARY KEY (user_id, role_id),
    CONSTRAINT fk_user_role_user FOREIGN KEY (user_id) REFERENCES staff_user (id),
    CONSTRAINT fk_user_role_role FOREIGN KEY (role_id) REFERENCES app_role (id)
);
CREATE INDEX ix_user_role_role ON user_role (role_id);

-- Sessions: the token itself is never stored, only its SHA-256 (NFR-02).
CREATE TABLE auth_session (
    id               VARCHAR(36)    NOT NULL,
    token_hash       VARCHAR(64)    NOT NULL,
    user_id          BIGINT      NOT NULL,
    login_account_id BIGINT      NOT NULL,
    login_method     VARCHAR(16) NOT NULL,
    created_at       DATETIME(6) NOT NULL,
    expires_at       DATETIME(6) NOT NULL,
    revoked_at       DATETIME(6) NULL,
    revoke_reason    VARCHAR(32) NULL,
    revoked_by       VARCHAR(64) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_auth_session_token UNIQUE (token_hash),
    CONSTRAINT fk_auth_session_user FOREIGN KEY (user_id) REFERENCES staff_user (id),
    CONSTRAINT fk_auth_session_login_account FOREIGN KEY (login_account_id) REFERENCES login_account (id)
);
CREATE INDEX ix_auth_session_user ON auth_session (user_id, revoked_at);
CREATE INDEX ix_auth_session_login_account ON auth_session (login_account_id, revoked_at);

-- Security audit (A-201, GEN-01). Never contains passwords (NFR-01). No FKs: audit must outlive any row.
CREATE TABLE audit_log (
    id               BIGINT       NOT NULL AUTO_INCREMENT,
    occurred_at      DATETIME(6)  NOT NULL,
    action           VARCHAR(40)  NOT NULL,
    outcome          VARCHAR(16)  NOT NULL,
    actor_user_id    VARCHAR(64)  NULL,
    target_type      VARCHAR(32)  NULL,
    target_id        VARCHAR(64)  NULL,
    user_id          BIGINT       NULL,
    login_account_id BIGINT       NULL,
    session_id       VARCHAR(36)     NULL,
    login_method     VARCHAR(16)  NULL,
    login_email      VARCHAR(254) NULL,
    reason           VARCHAR(64)  NULL,
    PRIMARY KEY (id)
);
CREATE INDEX ix_audit_log_occurred ON audit_log (occurred_at);
CREATE INDEX ix_audit_log_target ON audit_log (target_type, target_id);

-- Single row locked FOR UPDATE by every operation that can reduce the Admin count (XF-02.6 atomicity).
CREATE TABLE lockout_guard (
    id TINYINT NOT NULL,
    PRIMARY KEY (id)
);
INSERT INTO lockout_guard (id) VALUES (1);

-- Remembers which seed items were already applied, so a re-run never recreates renamed/deleted defaults (A-211).
CREATE TABLE seed_marker (
    item_key   VARCHAR(191) NOT NULL,
    ref_id     BIGINT       NULL,
    applied_at DATETIME(6)  NOT NULL,
    PRIMARY KEY (item_key)
);
