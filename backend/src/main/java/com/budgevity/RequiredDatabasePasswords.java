package com.budgevity;

import org.springframework.beans.factory.config.BeanFactoryPostProcessor;
import org.springframework.beans.factory.config.ConfigurableListableBeanFactory;
import org.springframework.context.EnvironmentAware;
import org.springframework.core.env.Environment;
import org.springframework.stereotype.Component;

/**
 * Stops the startup, naming the variable, when a database password is missing or empty. Without it the
 * placeholder reaches the database as text, and the error names no variable. It runs before any bean
 * connects.
 */
@Component
class RequiredDatabasePasswords implements BeanFactoryPostProcessor, EnvironmentAware {

    private Environment environment;

    @Override
    public void setEnvironment(Environment environment) {
        this.environment = environment;
    }

    @Override
    public void postProcessBeanFactory(ConfigurableListableBeanFactory beanFactory) {
        for (String variable : new String[] {"DB_MIGRATION_PASSWORD", "DB_APP_PASSWORD"}) {
            if (environment.getProperty(variable, "").isEmpty()) {
                throw new IllegalStateException(
                        "Set the " + variable + " variable: it is missing or empty. See .env.example.");
            }
        }
    }
}
