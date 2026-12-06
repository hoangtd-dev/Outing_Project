-- Login Email Confirmation (LEC, V5/V6) has been removed: Local login issues a session directly again.
-- V5/V6 stay untouched (Flyway checksums). Dropping the tables also drops every V5/V6 index, all of which are on
-- these two tables only (ix_login_challenge_*, ix_login_code_counter_*). V5/V6 added no columns to other tables.
DROP TABLE IF EXISTS login_code_counter;
DROP TABLE IF EXISTS login_challenge;
