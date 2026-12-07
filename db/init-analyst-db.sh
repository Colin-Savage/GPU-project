#!/bin/sh
set -e
export PGPASSWORD="$POSTGRES_PASSWORD"
PSQL="psql -h postgres -U $POSTGRES_USER -d postgres -v ON_ERROR_STOP=1"
if ! $PSQL -tAc "SELECT 1 FROM pg_database WHERE datname = 'goldenGooseAnalystDb'" | grep -q 1; then
  $PSQL -c 'CREATE DATABASE "goldenGooseAnalystDb"'
fi
