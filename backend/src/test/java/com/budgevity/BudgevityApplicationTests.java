package com.budgevity;

import static org.assertj.core.api.Assertions.assertThat;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import javax.sql.DataSource;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.SpringApplication;
import org.springframework.context.ConfigurableApplicationContext;

class BudgevityApplicationTests {

    @Test
    @DisplayName("SKEL-03 the application starts with no database and listens on port 8080")
    void startsWithoutDatabaseOnPort8080() throws Exception {
        // Fails rather than skips: a skipped test must never read as a proven requirement.
        assertThat(isFree(8080))
                .as("port 8080 is in use; stop whatever holds it (such as a running bootRun)")
                .isTrue();

        // No port or property override: this is what bootRun starts.
        try (ConfigurableApplicationContext context = SpringApplication.run(BudgevityApplication.class);
                HttpClient client = HttpClient.newHttpClient()) {
            HttpRequest request =
                    HttpRequest.newBuilder(URI.create("http://localhost:8080/")).build();

            HttpResponse<Void> response = client.send(request, HttpResponse.BodyHandlers.discarding());

            assertThat(response.statusCode()).isEqualTo(404);
            assertThat(context.getBeanNamesForType(DataSource.class)).isEmpty();
        }
    }

    private static boolean isFree(int port) {
        try (ServerSocket socket = new ServerSocket(port)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
