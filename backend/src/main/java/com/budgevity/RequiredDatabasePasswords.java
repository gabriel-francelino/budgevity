package com.budgevity;

import org.springframework.context.ApplicationContextInitializer;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.core.env.Environment;

/**
 * Stops the startup, naming the variable, when a database password is missing, empty, unreadable or
 * still the dummy value of .env.example.
 *
 * <p>Registered in META-INF/spring.factories as an initializer, so that every start runs it once .env
 * is loaded and before spring-boot-docker-compose starts the database (on ApplicationPreparedEvent).
 * A database created with a refused password would keep it.
 */
class RequiredDatabasePasswords implements ApplicationContextInitializer<ConfigurableApplicationContext> {

    private static final String DUMMY = "change-me";

    @Override
    public void initialize(ConfigurableApplicationContext context) {
        Environment environment = context.getEnvironment();
        // Only Compose uses the admin password, so the packaged application starts without it.
        String admin = "DB_ADMIN_PASSWORD";
        check(admin, read(environment, admin));
        for (String variable : new String[] {"DB_MIGRATION_PASSWORD", "DB_APP_PASSWORD"}) {
            String password = read(environment, variable);
            if (password == null || password.isEmpty()) {
                throw new IllegalStateException(
                        "Set the " + variable + " variable: it is missing or empty. See .env.example.");
            }
            check(variable, password);
        }
    }

    private static void check(String variable, String password) {
        if (DUMMY.equals(password)) {
            throw new IllegalStateException("Set the " + variable + " variable: it still has the dummy value " + DUMMY
                    + " of .env.example. Choose your own password.");
        }
    }

    private static String read(Environment environment, String variable) {
        try {
            return environment.getProperty(variable);
        } catch (IllegalArgumentException e) {
            // A value with "${" is resolved as a placeholder, and the failure quotes the value. So it is
            // not passed on, neither as the cause nor as a suppressed exception (DB-19).
            throw new IllegalStateException(
                    "The " + variable + " variable cannot be read. Use only letters and digits, see .env.example.");
        }
    }
}
