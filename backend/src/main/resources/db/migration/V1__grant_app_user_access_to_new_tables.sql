-- Applies to what budgevity_migration creates from now on. The Flyway history table already
-- exists at this point, so the application user gets no access to it.
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT SELECT, INSERT, UPDATE, DELETE ON TABLES TO budgevity_app;
ALTER DEFAULT PRIVILEGES IN SCHEMA public GRANT USAGE ON SEQUENCES TO budgevity_app;
