-- Refresh-token reuse detection: remember the previous (rotated-out) refresh token hash and when it was rotated.
-- Presenting it again after the grace window means the token was copied: the whole session is revoked.
ALTER TABLE auth_session
    ADD COLUMN previous_refresh_token_hash VARCHAR(64) NULL,
    ADD COLUMN refresh_rotated_at DATETIME(6) NULL;
CREATE INDEX ix_auth_session_previous_refresh ON auth_session (previous_refresh_token_hash);
