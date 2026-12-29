package com.budgevity;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import javax.sql.DataSource;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

@SpringBootTest
class DatabaseUsersTests {

    // SQLSTATE insufficient_privilege.
    private static final String REFUSED = "42501";
    private static final String TABLE = "probe";

    @Autowired
    private DataSource dataSource;

    @DynamicPropertySource
    static void database(DynamicPropertyRegistry registry) {
        TestDatabase.applicationProperties().forEach((name, value) -> registry.add(name, () -> value));
    }

    @AfterEach
    void dropTheProbeTable() throws SQLException {
        try (Connection migration = TestDatabase.asMigrationUser()) {
            execute(migration, "DROP TABLE IF EXISTS " + TABLE);
        }
    }

    @Test
    @DisplayName("DB-06 migrations run as the migration user and the application queries as the application user")
    void migrationsAndQueriesUseDifferentUsers() throws SQLException {
        try (Connection application = dataSource.getConnection()) {
            assertThat(column(application, "SELECT current_user")).containsExactly(TestDatabase.APP_USER);
            assertThat(column(application, "SELECT session_user")).containsExactly(TestDatabase.APP_USER);
        }
        try (Connection migration = TestDatabase.asMigrationUser()) {
            assertThat(column(migration, "SELECT DISTINCT installed_by FROM flyway_schema_history"))
                    .containsExactly(TestDatabase.MIGRATION_USER);
        }
    }

    @Test
    @DisplayName("DB-07 the application user is no superuser, cannot bypass RLS and owns no table")
    void applicationUserHasNoSpecialPrivileges() throws SQLException {
        try (Connection application = dataSource.getConnection()) {
            assertThat(column(
                            application,
                            "SELECT concat_ws(',', rolsuper, rolbypassrls, rolcreaterole) FROM pg_roles"
                                    + " WHERE rolname = current_user"))
                    .containsExactly("f,f,f");
            assertThat(column(application, "SELECT tablename FROM pg_tables WHERE tableowner = current_user"))
                    .isEmpty();
            // Nor can it become another user that has those privileges.
            assertThat(column(
                            application,
                            "SELECT rolname FROM pg_roles WHERE rolname <> current_user"
                                    + " AND pg_has_role(current_user, oid, 'MEMBER')"))
                    .isEmpty();
        }
    }

    @Test
    @DisplayName("DB-09 the database refuses to let the application user create, alter or drop a table")
    void applicationUserCannotChangeTheSchema() throws SQLException {
        try (Connection migration = TestDatabase.asMigrationUser();
                Connection application = TestDatabase.asAppUser()) {
            execute(migration, "CREATE TABLE " + TABLE + " (id int)");

            assertRefused(() -> execute(application, "CREATE TABLE intruder (id int)"));
            assertRefused(() -> execute(application, "CREATE TEMPORARY TABLE intruder (id int)"));
            assertRefused(() -> execute(application, "CREATE SCHEMA intruder"));
            assertRefused(() -> execute(application, "ALTER TABLE " + TABLE + " ADD COLUMN extra int"));
            assertRefused(() -> execute(application, "DROP TABLE " + TABLE));
        }
    }

    @Test
    @DisplayName("DB-10 the application user can use the rows of a new table with no extra grant")
    void applicationUserCanUseTheRowsOfANewTable() throws SQLException {
        try (Connection migration = TestDatabase.asMigrationUser();
                Connection application = dataSource.getConnection()) {
            // bigserial, so that an insert also needs the sequence behind the column.
            execute(migration, "CREATE TABLE " + TABLE + " (id bigserial PRIMARY KEY, name text)");

            execute(application, "INSERT INTO " + TABLE + " (name) VALUES ('first')");
            assertThat(column(application, "SELECT name FROM " + TABLE)).containsExactly("first");
            execute(application, "UPDATE " + TABLE + " SET name = 'second'");
            assertThat(column(application, "SELECT name FROM " + TABLE)).containsExactly("second");
            execute(application, "DELETE FROM " + TABLE);
            assertThat(column(application, "SELECT name FROM " + TABLE)).isEmpty();
        }
    }

    @Test
    @DisplayName("DB-11 a table with Row Level Security and no policy returns no row to the application user")
    void rowLevelSecurityAppliesToTheApplicationUser() throws SQLException {
        try (Connection migration = TestDatabase.asMigrationUser();
                Connection application = dataSource.getConnection()) {
            execute(migration, "CREATE TABLE " + TABLE + " (name text)");
            execute(migration, "ALTER TABLE " + TABLE + " ENABLE ROW LEVEL SECURITY");
            execute(migration, "INSERT INTO " + TABLE + " VALUES ('hidden')");

            assertThat(column(migration, "SELECT name FROM " + TABLE)).containsExactly("hidden");
            assertThat(column(application, "SELECT name FROM " + TABLE)).isEmpty();
        }
    }

    @Test
    @DisplayName("DB-12 the database refuses to let the application user read or change the migration history")
    void applicationUserCannotTouchTheMigrationHistory() throws SQLException {
        try (Connection application = dataSource.getConnection()) {
            assertRefused(() -> column(application, "SELECT version FROM flyway_schema_history"));
            assertRefused(() -> execute(application, "UPDATE flyway_schema_history SET success = false"));
            assertRefused(() -> execute(application, "DELETE FROM flyway_schema_history"));
            assertRefused(() -> execute(
                    application,
                    "INSERT INTO flyway_schema_history (installed_rank, description, type, script,"
                            + " installed_by, execution_time, success)"
                            + " VALUES (99, 'x', 'SQL', 'x', 'x', 0, true)"));
            assertRefused(() -> execute(application, "TRUNCATE flyway_schema_history"));
        }
    }

    private static void assertRefused(ThrowingCallable statement) {
        assertThatThrownBy(statement)
                .isInstanceOfSatisfying(
                        SQLException.class, e -> assertThat(e.getSQLState()).isEqualTo(REFUSED));
    }

    private static void execute(Connection connection, String sql) throws SQLException {
        try (Statement statement = connection.createStatement()) {
            statement.execute(sql);
        }
    }

    private static List<String> column(Connection connection, String query) throws SQLException {
        try (Statement statement = connection.createStatement();
                ResultSet rows = statement.executeQuery(query)) {
            List<String> values = new ArrayList<>();
            while (rows.next()) {
                values.add(rows.getString(1));
            }
            return values;
        }
    }
}
