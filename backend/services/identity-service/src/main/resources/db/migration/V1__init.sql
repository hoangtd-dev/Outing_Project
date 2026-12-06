-- identity-service: initial migration for schema `identity_service_db`.
-- The schema itself and the dedicated user (identity_svc) are created by the MySQL bootstrap script
-- (docker/mysql/init/01-schemas.sql). This service's Flyway only manages tables inside `identity_service_db`.
-- Business tables are added by later migrations (V2__...) when features are implemented.
SELECT 1;
