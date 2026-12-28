package com.budgevity;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.file.Path;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringBootVersion;

class ProjectSetupTests {

    // Gradle runs the tests with backend/ as the working directory.
    private static final Path BACKEND = Path.of("").toAbsolutePath();

    @Test
    @DisplayName("SKEL-01 the back-end is a Gradle Kotlin DSL project on Java 25")
    void gradleKotlinDslProjectOnJava25() {
        assertThat(BACKEND.getFileName()).hasToString("backend");
        assertThat(BACKEND.resolve("settings.gradle.kts")).isRegularFile();
        assertThat(BACKEND.resolve("build.gradle.kts")).isRegularFile();
        assertThat(System.getProperty("budgevity.build.toolchain")).isEqualTo("25");
        assertThat(Runtime.version().feature()).isEqualTo(25);
        assertThat(SpringBootVersion.getVersion()).startsWith("4.2.");
        assertThat(System.getProperty("budgevity.build.group")).isEqualTo("com.budgevity");
    }

    @Test
    @DisplayName("SKEL-02 the repository root holds no bootcamp code")
    void noBootcampCodeAtTheRoot() {
        Path root = BACKEND.getParent();

        assertThat(root.resolve("CLAUDE.md")).as("repository root").isRegularFile();
        for (String removed : new String[] {"src", "build.gradle", "settings.gradle", "gradlew", "compose.yml"}) {
            assertThat(root.resolve(removed)).doesNotExist();
        }
    }

    @Test
    @DisplayName("SKEL-12 Gradle prints the name and result of each test")
    void gradlePrintsEveryTestResult() {
        assertThat(System.getProperty("budgevity.build.loggedTestEvents").split(","))
                .contains("PASSED", "FAILED", "SKIPPED");
    }
}
