package com.budgevity;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class RepositoryFilesTests {

    // Gradle runs the tests with backend/ as the working directory.
    private static final Path ROOT = Path.of("").toAbsolutePath().getParent();

    @Test
    @DisplayName("SKEL-13 .env.example holds only comments")
    void envExampleHoldsOnlyComments() throws IOException {
        List<String> lines = Files.readAllLines(ROOT.resolve(".env.example"));

        assertThat(lines).isNotEmpty().allMatch(line -> line.isBlank() || line.startsWith("#"));
    }

    @Test
    @DisplayName("SKEL-16 CLAUDE.md lists the build, test, run and format commands")
    void claudeMdListsTheCommands() throws IOException {
        assertThat(Files.readString(ROOT.resolve("CLAUDE.md")))
                .contains("./gradlew build", "./gradlew test", "./gradlew bootRun", "./gradlew spotlessApply");
    }

    @Test
    @DisplayName("SKEL-17 the back-end rules apply only to backend/")
    void backendRulesAreScopedToBackend() throws IOException {
        List<String> lines = Files.readAllLines(ROOT.resolve(".claude/rules/backend.md"));
        List<String> frontMatter =
                lines.subList(1, 1 + lines.subList(1, lines.size()).indexOf("---"));

        assertThat(lines.getFirst()).isEqualTo("---");
        assertThat(frontMatter).containsExactly("paths:", "  - \"backend/**\"");
    }
}
