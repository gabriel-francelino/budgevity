package com.budgevity;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Pattern;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.yaml.snakeyaml.Yaml;

class RepositoryFilesTests {

    // Gradle runs the tests with backend/ as the working directory.
    private static final Path ROOT = Path.of("").toAbsolutePath().getParent();

    private static final String[] PASSWORDS = {"DB_ADMIN_PASSWORD", "DB_MIGRATION_PASSWORD", "DB_APP_PASSWORD"};

    @Test
    @DisplayName("SKEL-13 DB-17 .env.example names the passwords that are required, each with a dummy value")
    void envExampleNamesTheRequiredPasswords() throws IOException {
        List<String> variables = Files.readAllLines(ROOT.resolve(".env.example")).stream()
                .filter(line -> !line.isBlank() && !line.startsWith("#"))
                .toList();
        Set<String> required = Stream.of("compose.yml", "backend/src/main/resources/application.properties")
                .flatMap(file -> Pattern.compile("\\$\\{(DB_\\w+)")
                        .matcher(read(file))
                        .results()
                        .map(match -> match.group(1)))
                .collect(Collectors.toSet());

        assertThat(variables)
                .containsExactlyInAnyOrder(
                        Stream.of(PASSWORDS).map(name -> name + "=change-me").toArray(String[]::new));
        assertThat(required).containsExactlyInAnyOrder(PASSWORDS);
    }

    @Test
    @DisplayName("DB-02 compose.yml publishes the database port only on 127.0.0.1")
    void databasePortIsPublishedOnlyLocally() {
        Map<String, Map<String, Object>> services = services();

        assertThat(services).containsOnlyKeys("database");
        assertThat(services.get("database")).doesNotContainKey("network_mode");
        assertThat(services.get("database").get("ports")).isEqualTo(List.of("127.0.0.1:5432:5432"));
    }

    @Test
    @DisplayName("DB-18 compose.yml, application.properties and the init script hold no password and no default")
    void noPasswordOrDefaultInTheRepository() {
        // compose.yml: every password is a variable that must be set.
        Map<String, String> environment = new HashMap<>();
        ((Map<?, ?>) services().get("database").get("environment"))
                .forEach((name, value) -> environment.put(name.toString(), value.toString()));
        assertThat(environment.entrySet())
                .filteredOn(variable -> variable.getKey().contains("PASSWORD"))
                .hasSize(3)
                .allSatisfy(variable -> assertThat(variable.getValue()).matches("\\$\\{DB_\\w+_PASSWORD:\\?[^}]*}"));

        // application.properties: a placeholder alone, so with no default.
        assertThat(read("backend/src/main/resources/application.properties").lines())
                .filteredOn(line -> !line.startsWith("#") && line.contains("password"))
                .hasSize(2)
                .allSatisfy(line -> assertThat(line).matches("[\\w.]+=\\$\\{DB_\\w+_PASSWORD}"));

        // Init script: passwords only as psql variables read from the environment.
        String script = read("database/init/01-create-users.sh");
        assertThat(Pattern.compile("(?<= )PASSWORD +([^\\s;]+)")
                        .matcher(script)
                        .results()
                        .map(match -> match.group(1)))
                .containsExactly(":'migration_password'", ":'app_password'");
        // No ${NAME-x}, ${NAME:-x}, ${NAME=x} or ${NAME:=x}, and no assignment of a password.
        assertThat(script).doesNotContainPattern("\\$\\{\\w+:?[-=]").doesNotContainPattern("(?i)password=[^\"]");
    }

    @Test
    @DisplayName("DB-20 CLAUDE.md says that Docker must run, where .env comes from and how to recreate the database")
    void claudeMdExplainsTheLocalDatabase() {
        assertThat(read("CLAUDE.md")).contains("Docker", ".env.example", "docker compose down -v");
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

    @Test
    @DisplayName("DB-23 the back-end rules require Row Level Security for new financial tables")
    void backendRulesRequireRowLevelSecurity() {
        assertThat(read(".claude/rules/backend.md"))
                .contains("ENABLE ROW LEVEL SECURITY", "security_invoker", "SECURITY DEFINER");
    }

    private static Map<String, Map<String, Object>> services() {
        Map<String, Map<String, Map<String, Object>>> compose = new Yaml().load(read("compose.yml"));
        return compose.get("services");
    }

    private static String read(String file) {
        try {
            return Files.readString(ROOT.resolve(file));
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
}
