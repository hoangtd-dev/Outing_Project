#!/bin/bash
# Database-per-schema: one schema and one MySQL user per service; each user is GRANTed on its own schema only.
# Runs once, on the first start of an empty MySQL volume (docker-entrypoint-initdb.d). Passwords come from env.
set -euo pipefail

create_schema() {
  local schema="$1" user="$2" password="$3"
  if [ -z "${password}" ]; then
    echo "Missing password for ${user}" >&2
    exit 1
  fi
  # The password is embedded in a SQL string literal: refuse characters that could break out of it.
  case "${password}" in
    *"'"*|*'\'*)
      echo "Password for ${user} must not contain a single quote (') or backslash (\\)" >&2
      exit 1
      ;;
  esac
  mysql -uroot -p"${MYSQL_ROOT_PASSWORD}" <<SQL
CREATE DATABASE IF NOT EXISTS \`${schema}\` CHARACTER SET utf8mb4 COLLATE utf8mb4_0900_ai_ci;
CREATE USER IF NOT EXISTS '${user}'@'%' IDENTIFIED BY '${password}';
GRANT ALL PRIVILEGES ON \`${schema}\`.* TO '${user}'@'%';
SQL
}

create_schema identity_service_db     identity_svc     "${IDENTITY_DB_PASSWORD:-}"
create_schema client_service_db       client_svc       "${CLIENT_DB_PASSWORD:-}"
create_schema venue_service_db        venue_svc        "${VENUE_DB_PASSWORD:-}"
create_schema outing_service_db       outing_svc       "${OUTING_DB_PASSWORD:-}"
create_schema transport_service_db    transport_svc    "${TRANSPORT_DB_PASSWORD:-}"
create_schema notification_service_db notification_svc "${NOTIFICATION_DB_PASSWORD:-}"
mysql -uroot -p"${MYSQL_ROOT_PASSWORD}" -e "FLUSH PRIVILEGES;"
