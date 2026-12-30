package com.budgevity;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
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
        for (String removed : new String[] {"src", "build.gradle", "settings.gradle", "gradlew"}) {
            assertThat(root.resolve(removed)).doesNotExist();
        }
        // The compose.yml of today is not the bootcamp one, which ran MySQL.
        assertThat(root.resolve("compose.yml")).content().doesNotContainIgnoringCase("mysql");
    }

    @Test
    @DisplayName("SKEL-03 SKEL-16 the Gradle wrapper is executable on Linux and macOS")
    void gradleWrapperIsExecutable() throws Exception {
        // The mode Git records, since a Windows checkout has no executable bit to look at.
        Process git = new ProcessBuilder("git", "ls-files", "--stage", "gradlew").start();
        String entry = new String(git.getInputStream().readAllBytes(), StandardCharsets.UTF_8);

        assertThat(git.waitFor()).isZero();
        assertThat(entry).startsWith("100755 ");
    }

    @Test
    @DisplayName("SKEL-12 Gradle prints the name and result of each test")
    void gradlePrintsEveryTestResult() {
        assertThat(System.getProperty("budgevity.build.loggedTestEvents").split(","))
                .contains("PASSED", "FAILED", "SKIPPED");
    }
}
