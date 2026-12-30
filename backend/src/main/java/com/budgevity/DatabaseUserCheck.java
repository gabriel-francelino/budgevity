package com.budgevity;

import javax.sql.DataSource;
import org.springframework.beans.factory.SmartInitializingSingleton;
import org.springframework.jdbc.core.simple.JdbcClient;
import org.springframework.stereotype.Component;

/**
 * Stops the startup when Row Level Security would not apply to the user of the application's
 * DataSource (AD-014). It runs once every bean exists, so after the migrations, and before the web
 * server starts. A SmartInitializingSingleton is created even with lazy initialization.
 */
@Component
class DatabaseUserCheck implements SmartInitializingSingleton {

    // A member of a role can act as that role (SET ROLE), so what the role has or owns counts too.
    private static final String QUERY = """
            SELECT current_user AS name, rolsuper AS superuser, rolbypassrls AS bypasses_rls,
                   EXISTS (SELECT 1 FROM pg_roles other
                           WHERE (other.rolsuper OR other.rolbypassrls)
                             AND pg_has_role(other.oid, 'MEMBER')) AS member_of_privileged_role,
                   EXISTS (SELECT 1 FROM pg_class
                           WHERE relkind IN ('r', 'p') AND pg_has_role(relowner, 'MEMBER')) AS owns_a_table
            FROM pg_roles WHERE rolname = current_user
            """;

    private final DataSource dataSource;

    DatabaseUserCheck(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public void afterSingletonsInstantiated() {
        User user = JdbcClient.create(dataSource).sql(QUERY).query(User.class).single();
        // In this order: a superuser is also a member of every role.
        if (user.superuser()) {
            refuse(user, "is a superuser");
        }
        if (user.bypassesRls()) {
            refuse(user, "has BYPASSRLS");
        }
        if (user.memberOfPrivilegedRole()) {
            refuse(user, "is a member of a role that is a superuser or has BYPASSRLS");
        }
        if (user.ownsATable()) {
            refuse(user, "owns a table");
        }
    }

    private static void refuse(User user, String reason) {
        throw new IllegalStateException("The application does not start: the database user \"" + user.name() + "\" "
                + reason + ", so Row Level Security would not protect the data from it.");
    }

    private record User(
            String name, boolean superuser, boolean bypassesRls, boolean memberOfPrivilegedRole, boolean ownsATable) {}
}
