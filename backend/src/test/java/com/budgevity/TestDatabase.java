package com.budgevity;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Stream;
import org.testcontainers.postgresql.PostgreSQLContainer;
import org.testcontainers.utility.MountableFile;
import org.yaml.snakeyaml.Yaml;

/**
 * The one PostgreSQL shared by the integration tests, prepared by the same init script as
 * development. Testcontainers removes it when the test JVM ends.
 */
final class TestDatabase {

    static final String ADMIN_USER = "budgevity_admin";
    static final String MIGRATION_USER = "budgevity_migration";
    static final String APP_USER = "budgevity_app";

    // Random, with characters that break the init script or a property if they are not quoted.
    private static final String ADMIN_PASSWORD = randomPassword();
    private static final String MIGRATION_PASSWORD = randomPassword();
    private static final String APP_PASSWORD = randomPassword();

    private static final PostgreSQLContainer CONTAINER = start();

    private TestDatabase() {}

    /**
     * What the application needs on top of its own application.properties: where the database is and
     * the two password variables. Not {@code @ServiceConnection}, which would connect the
     * application as the container's superuser and hide the two users that it must use.
     */
    static Map<String, String> applicationProperties() {
        return Map.of(
                "spring.datasource.url", CONTAINER.getJdbcUrl(),
                "DB_MIGRATION_PASSWORD", MIGRATION_PASSWORD,
                "DB_APP_PASSWORD", APP_PASSWORD);
    }

    /** The same properties as command line arguments, followed by the extra ones. */
    static String[] applicationArguments(String... extra) {
        return arguments(applicationProperties(), extra);
    }

    /** As {@link #applicationArguments}, with the application on another database of the server. */
    static String[] applicationArgumentsFor(String database, String... extra) {
        // Replaced in the map: a repeated argument would give the property both values, joined.
        Map<String, String> properties = new HashMap<>(applicationProperties());
        properties.put("spring.datasource.url", urlOf(database));
        return arguments(properties, extra);
    }

    private static String[] arguments(Map<String, String> properties, String... extra) {
        return Stream.concat(
                        properties.entrySet().stream()
                                .map(property -> "--" + property.getKey() + "=" + property.getValue()),
                        Arrays.stream(extra))
                .toArray(String[]::new);
    }

    /** The JDBC URL of another database in the same server. */
    static String urlOf(String database) {
        return CONTAINER.getJdbcUrl().replace("/" + CONTAINER.getDatabaseName(), "/" + database);
    }

    /** Every password of the shared database, by the name of its variable. */
    static Map<String, String> passwords() {
        return Map.of(
                "DB_ADMIN_PASSWORD", ADMIN_PASSWORD,
                "DB_MIGRATION_PASSWORD", MIGRATION_PASSWORD,
                "DB_APP_PASSWORD", APP_PASSWORD);
    }

    /** An empty database of its own for a test, owned by the migration user like the real one. */
    static void createDatabase(String name) throws SQLException {
        try (Connection admin = asAdmin();
                Statement statement = admin.createStatement()) {
            statement.execute("CREATE DATABASE " + name + " OWNER " + MIGRATION_USER);
        }
    }

    static Connection asAdmin(String database) throws SQLException {
        return DriverManager.getConnection(urlOf(database), ADMIN_USER, ADMIN_PASSWORD);
    }

    static Connection asAdmin() throws SQLException {
        return DriverManager.getConnection(CONTAINER.getJdbcUrl(), ADMIN_USER, ADMIN_PASSWORD);
    }

    static Connection asMigrationUser() throws SQLException {
        return asMigrationUser(CONTAINER.getJdbcUrl());
    }

    static Connection asMigrationUser(String url) throws SQLException {
        return DriverManager.getConnection(url, MIGRATION_USER, MIGRATION_PASSWORD);
    }

    static Connection asAppUser() throws SQLException {
        return DriverManager.getConnection(CONTAINER.getJdbcUrl(), APP_USER, APP_PASSWORD);
    }

    /** The image of development, so that compose.yml is the one place that names it. */
    private static String imageOfCompose() {
        Path compose = Path.of("").toAbsolutePath().resolveSibling("compose.yml");
        try {
            Map<?, ?> content = new Yaml().load(Files.readString(compose));
            Map<?, ?> services = (Map<?, ?>) content.get("services");
            Map<?, ?> database = (Map<?, ?>) services.get("database");
            return database.get("image").toString();
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }

    private static String randomPassword() {
        return "p'\"$ " + UUID.randomUUID();
    }

    private static PostgreSQLContainer start() {
        // Gradle runs the tests with backend/ as the working directory.
        Path initScript = Path.of("").toAbsolutePath().resolveSibling("database/init/01-create-users.sh");
        PostgreSQLContainer container = new PostgreSQLContainer(imageOfCompose())
                .withDatabaseName("budgevity")
                .withUsername(ADMIN_USER)
                .withPassword(ADMIN_PASSWORD)
                .withEnv("DB_MIGRATION_PASSWORD", MIGRATION_PASSWORD)
                .withEnv("DB_APP_PASSWORD", APP_PASSWORD)
                .withCopyFileToContainer(
                        MountableFile.forHostPath(initScript), "/docker-entrypoint-initdb.d/01-create-users.sh");
        container.start();
        return container;
    }
}
