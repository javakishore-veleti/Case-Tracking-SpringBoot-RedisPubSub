#!/usr/bin/env bash
# Creates the local Postgres databases used by the local-postgres profile.
set -euo pipefail

PSQL="${PSQL:-psql}"
PGUSER_NAME="${POSTGRES_USER:-postgres}"
PGHOST_NAME="${POSTGRES_HOST:-localhost}"
PGPORT_NAME="${POSTGRES_PORT:-5432}"

databases=(
  case_qual_db
  case_orders_db
  case_orders_fulfill_db
)

for db in "${databases[@]}"; do
  exists="$("$PSQL" -h "$PGHOST_NAME" -p "$PGPORT_NAME" -U "$PGUSER_NAME" -d postgres -tAc \
    "SELECT 1 FROM pg_database WHERE datname='${db}'" || true)"
  if [[ "$exists" == "1" ]]; then
    echo "database ${db} already exists"
  else
    "$PSQL" -h "$PGHOST_NAME" -p "$PGPORT_NAME" -U "$PGUSER_NAME" -d postgres -c "CREATE DATABASE ${db}"
    echo "created ${db}"
  fi
done
