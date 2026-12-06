-- LEC (LOGIN_EMAIL_CONFIRM_PLAN): login challenges confirmed by an emailed one-time code. identity_service_db only.
-- The code is NEVER stored readable: only HMAC-SHA256(secret outside the database, challenge id, generation, code),
-- so a full database dump does not reveal a live code even by trying all 10^6 values (LEC-NFR-01, A-237).
-- The public challenge identifier is stored only as SHA-256.
CREATE TABLE login_challenge (
    id                BIGINT      NOT NULL AUTO_INCREMENT,
    public_id_hash    VARCHAR(64) NOT NULL,
    user_id           BIGINT      NOT NULL,
    login_account_id  BIGINT      NOT NULL,
    status            VARCHAR(16) NOT NULL,
    created_at        DATETIME(6) NOT NULL,
    expires_at        DATETIME(6) NOT NULL,
    code_hash         VARCHAR(64) NOT NULL,
    code_generation   INT         NOT NULL,
    code_expires_at   DATETIME(6) NOT NULL,
    failed_attempts   INT         NOT NULL DEFAULT 0,
    resends_used      INT         NOT NULL DEFAULT 0,
    last_sent_at      DATETIME(6) NOT NULL,
    ended_at          DATETIME(6) NULL,
    end_reason        VARCHAR(32) NULL,
    PRIMARY KEY (id),
    CONSTRAINT uk_login_challenge_public_id UNIQUE (public_id_hash),
    CONSTRAINT fk_login_challenge_user FOREIGN KEY (user_id) REFERENCES staff_user (id),
    CONSTRAINT fk_login_challenge_account FOREIGN KEY (login_account_id) REFERENCES login_account (id),
    CONSTRAINT ck_login_challenge_status CHECK (status IN ('PENDING', 'CONFIRMED', 'CANCELLED', 'EXPIRED'))
);
CREATE INDEX ix_login_challenge_user_status ON login_challenge (user_id, status);
CREATE INDEX ix_login_challenge_account_status ON login_challenge (login_account_id, status);

-- Per login account sliding-window counters (LEC-16): code emails actually sent, wrong codes counted while not locked.
CREATE TABLE login_code_counter (
    id               BIGINT      NOT NULL AUTO_INCREMENT,
    login_account_id BIGINT      NOT NULL,
    kind             VARCHAR(16) NOT NULL,
    occurred_at      DATETIME(6) NOT NULL,
    PRIMARY KEY (id),
    CONSTRAINT ck_login_code_counter_kind CHECK (kind IN ('EMAIL_SENT', 'FAILED_CODE'))
);
CREATE INDEX ix_login_code_counter_window ON login_code_counter (login_account_id, kind, occurred_at);
