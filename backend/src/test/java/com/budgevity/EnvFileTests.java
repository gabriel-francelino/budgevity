package com.budgevity;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.WebApplicationType;
import org.springframework.context.ConfigurableApplicationContext;
import org.springframework.context.annotation.Configuration;

class EnvFileTests {

    @Test
    @DisplayName("DB-01 the application reads the .env file, and environment variables win over it")
    void readsTheEnvFileBelowTheEnvironment(@TempDir Path directory) throws IOException {
        Map.Entry<String, String> variable = System.getenv().entrySet().stream()
                .filter(entry -> entry.getKey().equalsIgnoreCase("PATH"))
                .findFirst()
                .orElseThrow();
        Path envFile = Files.writeString(
                directory.resolve("env"), "ONLY_IN_THE_FILE=abc123\n" + variable.getKey() + "=from-the-file\n");

        // Loads application.properties, which imports the file, and starts nothing else.
        SpringApplication application = new SpringApplication(Nothing.class);
        application.setWebApplicationType(WebApplicationType.NONE);
        // The passwords are checked on every start, even of this bare application.
        try (ConfigurableApplicationContext context =
                application.run(TestDatabase.applicationArguments("--budgevity.env-file=" + envFile))) {
            assertThat(context.getEnvironment().getProperty("ONLY_IN_THE_FILE")).isEqualTo("abc123");
            assertThat(context.getEnvironment().getProperty(variable.getKey())).isEqualTo(variable.getValue());
        }
    }

    @Configuration(proxyBeanMethods = false)
    static class Nothing {}
}
