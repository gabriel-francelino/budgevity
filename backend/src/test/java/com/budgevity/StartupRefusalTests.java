package com.budgevity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.net.ServerSocket;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.stream.Stream;
import org.assertj.core.api.AbstractThrowableAssert;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.api.io.TempDir;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.context.event.ApplicationPreparedEvent;
import org.springframework.boot.test.system.CapturedOutput;
import org.springframework.boot.test.system.OutputCaptureExtension;
import org.springframework.boot.web.server.context.WebServerInitializedEvent;
import org.springframework.context.ApplicationListener;
import org.springframework.context.ConfigurableApplicationContext;

/** The application refuses to start in an unsafe or broken state. */
class StartupRefusalTests {

    private static final String ROLE_PASSWORD = "Aa1rolepassword";

    @ParameterizedTest
    @CsvSource({"DB_MIGRATION_PASSWORD", "DB_APP_PASSWORD"})
    @DisplayName("DB-04 without a password the application does not start, and names the variable")
    void missingPasswordStopsTheStartup(String variable) {
        Map<String, String> properties = properties();
        properties.remove(variable);

        assertRefused(properties).hasStackTraceContaining("Set the " + variable + " variable");
    }

    @ParameterizedTest
    @CsvSource({"DB_MIGRATION_PASSWORD", "DB_APP_PASSWORD"})
    @DisplayName("DB-04 an empty password counts as missing")
    void emptyPasswordStopsTheStartup(String variable) {
        Map<String, String> properties = properties();
        properties.put(variable, "");

        assertRefused(properties).hasStackTraceContaining("Set the " + variable + " variable");
    }

    @ParameterizedTest
    @CsvSource({"DB_ADMIN_PASSWORD", "DB_MIGRATION_PASSWORD", "DB_APP_PASSWORD"})
    @DisplayName("DB-21 a password with the dummy value of .env.example stops the startup, before Compose would start")
    void dummyPasswordStopsTheStartup(String variable) {
        Map<String, String> properties = properties();
        properties.put(variable, "change-me");
        // spring-boot-docker-compose starts the database on this event, so it must never be published.
        AtomicBoolean prepared = new AtomicBoolean();
        ApplicationListener<ApplicationPreparedEvent> listener = event -> prepared.set(true);

        assertThatThrownBy(() -> start(properties, listener).close())
                .hasMessageContaining("Set the " + variable + " variable: it still has the dummy value change-me");

        assertThat(prepared).isFalse();
    }

    @Test
    @DisplayName("DB-05 the application does not start when the database cannot be reached")
    void unreachableDatabaseStopsTheStartup() throws IOException {
        int closedPort;
        try (ServerSocket socket = new ServerSocket(0)) {
            closedPort = socket.getLocalPort();
        }
        Map<String, String> properties = properties();
        properties.put("spring.datasource.url", "jdbc:postgresql://127.0.0.1:" + closedPort + "/budgevity");

        assertRefused(properties).hasStackTraceContaining("Connection to 127.0.0.1:" + closedPort + " refused");
    }

    @Test
    @DisplayName("DB-08 the application does not start as a superuser")
    void superuserStopsTheStartup() {
        Map<String, String> properties = properties();
        properties.put("spring.datasource.username", TestDatabase.ADMIN_USER);
        properties.put("spring.datasource.password", TestDatabase.passwords().get("DB_ADMIN_PASSWORD"));

        assertRefused(properties)
                .hasStackTraceContaining("database user \"" + TestDatabase.ADMIN_USER + "\" is a superuser");
    }

    @Test
    @DisplayName("DB-08 lazy initialization does not skip the check of the user")
    void lazyInitializationDoesNotSkipTheCheck() {
        Map<String, String> properties = properties();
        properties.put("spring.datasource.username", TestDatabase.ADMIN_USER);
        properties.put("spring.datasource.password", TestDatabase.passwords().get("DB_ADMIN_PASSWORD"));
        properties.put("spring.main.lazy-initialization", "true");

        assertRefused(properties).hasStackTraceContaining("is a superuser");
    }

    @Test
    @DisplayName("DB-08 the application user starts")
    void applicationUserStarts() {
        try (ConfigurableApplicationContext context = start(properties())) {
            assertThat(context.isRunning()).isTrue();
        }
    }

    @Test
    @DisplayName("DB-08 the application does not start as a user that bypasses Row Level Security")
    void userThatBypassesRlsStopsTheStartup() throws SQLException {
        TestDatabase.createDatabase("bypass_rls");
        execute("bypass_rls", "CREATE ROLE only_bypass LOGIN BYPASSRLS PASSWORD '" + ROLE_PASSWORD + "'");
        try {
            assertRefused(propertiesFor("bypass_rls", "only_bypass"))
                    .hasStackTraceContaining("database user \"only_bypass\" has BYPASSRLS");
            // The check comes after the migrations.
            assertThat(exists("bypass_rls", "public.flyway_schema_history")).isTrue();
        } finally {
            execute("bypass_rls", "DROP ROLE only_bypass");
        }
    }

    @ParameterizedTest
    @CsvSource({"BYPASSRLS", "SUPERUSER"})
    @DisplayName("DB-08 the application does not start as a member of a role that Row Level Security does not bind")
    void memberOfAPrivilegedRoleStopsTheStartup(String attribute) throws SQLException {
        String suffix = attribute.toLowerCase(Locale.ROOT);
        String database = "member_of_" + suffix;
        String privileged = "privileged_" + suffix;
        String member = "member_" + suffix;
        TestDatabase.createDatabase(database);
        execute(
                database,
                "CREATE ROLE " + privileged + " NOLOGIN " + attribute,
                "CREATE ROLE " + member + " LOGIN PASSWORD '" + ROLE_PASSWORD + "' IN ROLE " + privileged);
        try {
            assertRefused(propertiesFor(database, member))
                    .hasStackTraceContaining("database user \"" + member
                            + "\" is a member of a role that is a superuser or has BYPASSRLS");
        } finally {
            execute(database, "DROP ROLE " + member, "DROP ROLE " + privileged);
        }
    }

    @Test
    @DisplayName("DB-08 the application does not start as a user that owns a table")
    void userThatOwnsATableStopsTheStartup() throws SQLException {
        TestDatabase.createDatabase("table_owner");
        execute("table_owner", "CREATE ROLE only_owner LOGIN PASSWORD '" + ROLE_PASSWORD + "'");
        try {
            execute(
                    "table_owner",
                    "CREATE SCHEMA side",
                    "CREATE TABLE side.owned (id int)",
                    "ALTER TABLE side.owned OWNER TO only_owner");

            assertRefused(propertiesFor("table_owner", "only_owner"))
                    .hasStackTraceContaining("database user \"only_owner\" owns a table");
        } finally {
            execute("table_owner", "DROP TABLE IF EXISTS side.owned", "DROP ROLE only_owner");
        }
    }

    @Test
    @DisplayName("DB-08 the application does not start as a member of the role that owns the tables")
    void memberOfTheTableOwnerStopsTheStartup() throws SQLException {
        TestDatabase.createDatabase("owner_member");
        execute(
                "owner_member",
                "CREATE ROLE only_member LOGIN PASSWORD '" + ROLE_PASSWORD + "' IN ROLE "
                        + TestDatabase.MIGRATION_USER);
        try {
            assertRefused(propertiesFor("owner_member", "only_member"))
                    .hasStackTraceContaining("database user \"only_member\" owns a table");
        } finally {
            execute("owner_member", "DROP ROLE only_member");
        }
    }

    @Test
    @DisplayName("DB-14 the application does not start when a migration fails")
    void failingMigrationStopsTheStartup(@TempDir Path migrations) throws IOException, SQLException {
        TestDatabase.createDatabase("failing_migration");
        Files.writeString(migrations.resolve("V2__broken.sql"), "CREATE TABEL broken (id int);");

        assertRefused(propertiesWithMigrations("failing_migration", migrations))
                .hasStackTraceContaining("Failed to execute script V2__broken.sql")
                .hasStackTraceContaining("syntax error at or near \"TABEL\"");
    }

    @Test
    @DisplayName("DB-15 the application does not start when an applied migration was changed")
    void changedMigrationStopsTheStartup(@TempDir Path migrations) throws IOException, SQLException {
        TestDatabase.createDatabase("changed_migration");
        Path migration = migrations.resolve("V2__probe.sql");
        Files.writeString(migration, "CREATE TABLE probe (id int);");
        Map<String, String> properties = propertiesWithMigrations("changed_migration", migrations);
        start(properties).close();

        Files.writeString(migration, "CREATE TABLE probe (id bigint);");

        assertRefused(properties).hasStackTraceContaining("Migration checksum mismatch for migration version 2");
    }

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("DB-19 the logs of a normal start hold no password")
    void normalStartLogsNoPassword(CapturedOutput output) {
        start(properties()).close();

        assertThat(output.getAll()).contains("Tomcat started on port");
        assertHoldsNoPassword(output.getAll());
    }

    @ParameterizedTest
    @CsvSource({
        "spring.datasource.password, budgevity_app",
        "spring.flyway.password, budgevity_migration",
    })
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("DB-19 a refused password shows in neither the logs nor the exception")
    void wrongPasswordIsNotLogged(String property, String user, CapturedOutput output) {
        Map<String, String> properties = properties();
        properties.put(property, "Aa1wrongpassword");

        String failure = stackTraceOfTheRefusal(properties);
        String captured = output.getAll() + failure;

        assertThat(output.getAll()).contains("password authentication failed for user \"" + user + "\"");
        assertThat(captured).doesNotContain("Aa1wrongpassword");
        assertHoldsNoPassword(captured);
    }

    @Test
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("DB-19 the refusal of an unsafe user shows no password")
    void unsafeUserRefusalLogsNoPassword(CapturedOutput output) {
        Map<String, String> properties = properties();
        properties.put("spring.datasource.username", TestDatabase.ADMIN_USER);
        properties.put("spring.datasource.password", TestDatabase.passwords().get("DB_ADMIN_PASSWORD"));

        String failure = stackTraceOfTheRefusal(properties);

        assertThat(output.getAll()).contains("is a superuser");
        assertHoldsNoPassword(output.getAll() + failure);
    }

    @ParameterizedTest
    @CsvSource({"DB_MIGRATION_PASSWORD", "DB_APP_PASSWORD"})
    @ExtendWith(OutputCaptureExtension.class)
    @DisplayName("DB-19 a password that reads as a placeholder is refused without showing any part of it")
    void passwordWithAPlaceholderIsNotLogged(String variable, CapturedOutput output) {
        Map<String, String> properties = properties();
        properties.put(variable, "Zq7head${nope}Wv9tail");

        String failure = stackTraceOfTheRefusal(properties);

        assertThat(failure).contains("The " + variable + " variable cannot be read");
        assertThat(output.getAll() + failure).doesNotContain("Zq7head", "nope", "Wv9tail");
    }

    private static void assertHoldsNoPassword(String text) {
        // The random part of each password, so that a quoted or escaped copy is found too.
        TestDatabase.passwords()
                .values()
                .forEach(
                        password -> assertThat(text).doesNotContain(password.substring(password.lastIndexOf(' ') + 1)));
    }

    private static Map<String, String> properties() {
        return new LinkedHashMap<>(TestDatabase.applicationProperties());
    }

    private static Map<String, String> propertiesFor(String database, String user) {
        Map<String, String> properties = properties();
        properties.put("spring.datasource.url", TestDatabase.urlOf(database));
        properties.put("spring.datasource.username", user);
        properties.put("spring.datasource.password", ROLE_PASSWORD);
        return properties;
    }

    private static Map<String, String> propertiesWithMigrations(String database, Path directory) {
        Map<String, String> properties = properties();
        properties.put("spring.datasource.url", TestDatabase.urlOf(database));
        properties.put("spring.flyway.locations", "classpath:db/migration,filesystem:" + directory);
        return properties;
    }

    private static ConfigurableApplicationContext start(
            Map<String, String> properties, ApplicationListener<?>... listeners) {
        SpringApplication application = new SpringApplication(BudgevityApplication.class);
        application.addListeners(listeners);
        return application.run(Stream.concat(
                        properties.entrySet().stream()
                                .map(property -> "--" + property.getKey() + "=" + property.getValue()),
                        Stream.of("--server.port=0"))
                .toArray(String[]::new));
    }

    /** Asserts that the application does not start, and that its web server never did. */
    private static AbstractThrowableAssert<?, ? extends Throwable> assertRefused(Map<String, String> properties) {
        AtomicBoolean serving = new AtomicBoolean();
        ApplicationListener<WebServerInitializedEvent> listener = event -> serving.set(true);

        AbstractThrowableAssert<?, ? extends Throwable> refusal =
                assertThatThrownBy(() -> start(properties, listener).close());

        assertThat(serving).isFalse();
        return refusal;
    }

    private static String stackTraceOfTheRefusal(Map<String, String> properties) {
        StringWriter trace = new StringWriter();
        try {
            start(properties).close();
        } catch (RuntimeException e) {
            e.printStackTrace(new PrintWriter(trace));
        }
        assertThat(trace.toString()).isNotEmpty();
        return trace.toString();
    }

    private static void execute(String database, String... statements) throws SQLException {
        try (Connection admin = TestDatabase.asAdmin(database);
                Statement statement = admin.createStatement()) {
            for (String sql : statements) {
                statement.execute(sql);
            }
        }
    }

    private static boolean exists(String database, String table) throws SQLException {
        try (Connection admin = TestDatabase.asAdmin(database);
                Statement statement = admin.createStatement();
                ResultSet rows = statement.executeQuery("SELECT to_regclass('" + table + "') IS NOT NULL")) {
            rows.next();
            return rows.getBoolean(1);
        }
    }
}
