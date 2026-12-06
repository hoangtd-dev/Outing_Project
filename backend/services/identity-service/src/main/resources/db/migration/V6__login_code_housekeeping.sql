-- LEC housekeeping: purge scans counters by age and expires/deletes challenges by time.
CREATE INDEX ix_login_code_counter_occurred ON login_code_counter (occurred_at);
CREATE INDEX ix_login_challenge_status_expires ON login_challenge (status, expires_at);
CREATE INDEX ix_login_challenge_ended ON login_challenge (ended_at);
