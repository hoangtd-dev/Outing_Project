-- T12-1 STUB (tester): credential type table (12 §3.1) so the schema validates. Developer completes it
-- (seed rows per A-320/A-322/A-328 may be added here or in a follow-up migration).
CREATE TABLE credential_type (
    id                          BIGINT       NOT NULL AUTO_INCREMENT,
    name                        VARCHAR(100) NOT NULL,
    name_normalized             VARCHAR(100) NOT NULL,
    has_expiry                  BOOLEAN      NOT NULL DEFAULT TRUE,
    default_validity_months     INT          NULL,
    requires_issuing_state      BOOLEAN      NOT NULL DEFAULT FALSE,
    warning_lead_time_days      INT          NOT NULL DEFAULT 30,
    required_for_driver         BOOLEAN      NOT NULL DEFAULT FALSE,
    required_for_support_worker BOOLEAN      NOT NULL DEFAULT FALSE,
    required_for_team_leader    BOOLEAN      NOT NULL DEFAULT FALSE,
    active                      BOOLEAN      NOT NULL DEFAULT TRUE,
    deleted                     BOOLEAN      NOT NULL DEFAULT FALSE,
    deleted_at                  DATETIME(6)  NULL,
    deleted_by                  VARCHAR(64)  NULL,
    created_at                  DATETIME(6)  NOT NULL,
    created_by                  VARCHAR(64)  NULL,
    updated_at                  DATETIME(6)  NOT NULL,
    updated_by                  VARCHAR(64)  NULL,
    version                     BIGINT       NOT NULL DEFAULT 0,
    active_name_key VARCHAR(100) GENERATED ALWAYS AS (IF(deleted, NULL, name_normalized)) STORED,
    PRIMARY KEY (id),
    CONSTRAINT uk_credential_type_active_name UNIQUE (active_name_key)
);
