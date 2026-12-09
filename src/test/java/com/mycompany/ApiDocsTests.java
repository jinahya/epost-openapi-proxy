package com.mycompany;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.test.web.reactive.server.WebTestClient;
import tools.jackson.databind.JsonNode;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies the OpenAPI document generated, by springdoc, for the {@code /api} endpoints.
 */
@AutoConfigureWebTestClient
@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = {
                "epost.openapi.proxy.service-key=dummy"
        }
)
class ApiDocsTests {

    @Autowired
    private WebTestClient webTestClient;

    private JsonNode apiDocs() throws IOException {
        final var body = webTestClient.get().uri("/v3/api-docs")
                .exchange()
                .expectStatus().isOk()
                .expectBody(String.class)
                .returnResult()
                .getResponseBody();
        assertThat(body).isNotNull();
        final var target = Path.of("target", "api-docs.json");
        Files.createDirectories(target.getParent());
        Files.writeString(target, body);
        return new tools.jackson.databind.json.JsonMapper().readTree(body);
    }

    @Test
    void info() throws IOException {
        final var info = apiDocs().path("info");
        assertThat(info.path("title").asString()).isNotBlank();
        assertThat(info.path("description").asString()).isNotBlank();
    }

    @Test
    void everyApiOperationIsDocumented() throws IOException {
        final var paths = apiDocs().path("paths");
        final var apiPaths = new ArrayList<String>();
        paths.propertyNames().forEach(p -> {
            if (p.startsWith("/api/")) {
                apiPaths.add(p);
            }
        });
        assertThat(apiPaths).isNotEmpty();
        final List<String> problems = new ArrayList<>();
        for (final var path : apiPaths) {
            paths.path(path).properties().forEach(e -> {
                final var method = e.getKey();
                final var operation = e.getValue();
                final var id = method + ' ' + path;
                if (operation.path("summary").asString().isBlank()) {
                    problems.add(id + ": no summary");
                }
                if (operation.path("description").asString().isBlank()) {
                    problems.add(id + ": no description");
                }
                if (operation.path("tags").isEmpty()) {
                    problems.add(id + ": no tags");
                }
                operation.path("parameters").forEach(p -> {
                    if (p.path("description").asString().isBlank()) {
                        problems.add(id + ": no description for parameter " + p.path("name").asString());
                    }
                });
                final var responses = operation.path("responses");
                if (!responses.has("200")) {
                    problems.add(id + ": no 200 response");
                }
                if (!responses.has("502")) {
                    problems.add(id + ": no 502 response");
                }
            });
        }
        assertThat(problems).isEmpty();
    }
}
