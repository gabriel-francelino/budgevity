#!/usr/bin/env bash
# Run by the postgres image, once, on an empty data directory. It creates the two users of the
# application in the "budgevity" database: one that owns the schema and applies the migrations,
# and one that only reads and writes data (AD-014).
# The image runs this file if it is executable and sources it otherwise, so it sets no shell options.

: "${DB_MIGRATION_PASSWORD:?is required}"
: "${DB_APP_PASSWORD:?is required}"

# psql reads the passwords from the environment, so they appear in no command line, and quotes them
# with :'name'. log_min_error_statement keeps a failed statement, password included, out of the log.
psql --no-psqlrc --quiet --set=ON_ERROR_STOP=1 --username "$POSTGRES_USER" --dbname budgevity <<'SQL'
\getenv migration_password DB_MIGRATION_PASSWORD
\getenv app_password DB_APP_PASSWORD
SET log_min_error_statement = panic;

CREATE ROLE budgevity_migration LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOBYPASSRLS PASSWORD :'migration_password';
CREATE ROLE budgevity_app LOGIN NOSUPERUSER NOCREATEDB NOCREATEROLE NOBYPASSRLS PASSWORD :'app_password';

-- The owner of the database also owns the public schema (role pg_database_owner).
ALTER DATABASE budgevity OWNER TO budgevity_migration;
-- Without this every user could create temporary tables.
REVOKE ALL ON DATABASE budgevity FROM PUBLIC;
GRANT CONNECT ON DATABASE budgevity TO budgevity_app;
SQL
