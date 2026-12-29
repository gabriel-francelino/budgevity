package com.budgevity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicReference;
import org.flywaydb.core.Flyway;
import org.flywaydb.core.api.MigrationState;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.web.server.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Configuration;
import schemafixtures.UnmigratedEntity;

class SchemaMigrationTests {

    @Test
    @DisplayName("DB-13 the application applies every pending migration before it accepts requests")
    void appliesPendingMigrationsBeforeAcceptingRequests() throws SQLException {
        // An empty database of its own, so that every migration is pending at startup.
        try (Connection admin = TestDatabase.asAdmin();
                Statement statement = admin.createStatement()) {
            statement.execute("CREATE DATABASE pending_migrations OWNER " + TestDatabase.MIGRATION_USER);
        }
        String url = TestDatabase.urlOf("pending_migrations");
        AtomicReference<List<String>> appliedWhenServing = new AtomicReference<>();
        SpringApplication application = new SpringApplication(BudgevityApplication.class);
        application.addListeners(
                (ApplicationListener<WebServerInitializedEvent>) event -> appliedWhenServing.set(appliedVersions(url)));

        try (ConfigurableApplicationContext context =
                application.run(TestDatabase.applicationArgumentsFor("pending_migrations", "--server.port=0"))) {
            Flyway flyway = context.getBean(Flyway.class);

            assertThat(flyway.info().all())
                    .isNotEmpty()
                    .allMatch(migration -> migration.getState() == MigrationState.SUCCESS);
            assertThat(appliedWhenServing.get())
                    .startsWith("1")
                    .hasSize(flyway.info().applied().length);
        }
    }

    @Test
    @DisplayName("DB-16 Hibernate only validates the schema: it creates no table for an entity without one")
    void hibernateNeverCreatesTables() throws SQLException {
        SpringApplication application = new SpringApplication(BudgevityApplication.class, UnmigratedEntityScan.class);

        assertThatThrownBy(() -> application.run(TestDatabase.applicationArguments("--server.port=0")))
                .hasStackTraceContaining("Schema validation: missing table [unmigrated_entity]");

        try (Connection admin = TestDatabase.asAdmin();
                Statement statement = admin.createStatement();
                ResultSet rows = statement.executeQuery("SELECT to_regclass('public.unmigrated_entity')")) {
            assertThat(rows.next()).isTrue();
            assertThat(rows.getString(1)).isNull();
        }
    }

    private static List<String> appliedVersions(String url) {
        try (Connection migration = TestDatabase.asMigrationUser(url);
                Statement statement = migration.createStatement();
                ResultSet rows = statement.executeQuery(
                        "SELECT version FROM flyway_schema_history WHERE success ORDER BY installed_rank")) {
            List<String> versions = new ArrayList<>();
            while (rows.next()) {
                versions.add(rows.getString(1));
            }
            return versions;
        } catch (SQLException e) {
            throw new IllegalStateException(e);
        }
    }

    // Not a @Component, so that only the test that names it scans the fixture.
    @Configuration(proxyBeanMethods = false)
    @EntityScan(basePackageClasses = UnmigratedEntity.class)
    static class UnmigratedEntityScan {}
}
