package com.mycompany;

import org.junit.jupiter.api.DynamicTest;
import org.junit.jupiter.api.TestFactory;
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webtestclient.autoconfigure.AutoConfigureWebTestClient;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.util.UriComponentsBuilder;
import tools.jackson.databind.JsonNode;
import tools.jackson.databind.json.JsonMapper;

import java.time.Duration;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Calls, against the live upstream, every documented {@code GET /api/...} operation with the {@code example} values
 * springdoc publishes for its parameters, and expects a non-empty result.
 * <p>
 * Catches documentation examples gone stale, e.g. when the upstream renames a state; such a request would otherwise
 * quietly answer {@code 404}, or {@code 200 []}. Requires a real {@code SERVICE_KEY}.
 */
@EnabledIfEnvironmentVariable(named = "SERVICE_KEY", matches = ".+")
@AutoConfigureWebTestClient
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ApiDocsExamples_SpringBootIT {

    private static final JsonMapper JSON_MAPPER = JsonMapper.builder().build();

    @Autowired
    private WebTestClient webTestClient;

    private WebTestClient client() {
        return webTestClient.mutate().responseTimeout(Duration.ofSeconds(30)).build();
    }

    private static Optional<String> example(final JsonNode parameter) {
        for (final var node : List.of(parameter.path("example"), parameter.path("schema").path("example"),
                                      parameter.path("schema").path("default"))) {
            if (!node.isMissingNode() && !node.isNull()) {
                return Optional.of(node.asString());
            }
        }
        return Optional.empty();
    }

    @TestFactory
    List<DynamicTest> everyDocumentedExampleReturnsData() {
        final var body = client().get().uri("/v3/api-docs").exchange()
                .expectStatus().isOk()
                .expectBody(String.class).returnResult().getResponseBody();
        final var paths = JSON_MAPPER.readTree(body).path("paths");
        final var tests = new ArrayList<DynamicTest>();
        paths.properties().forEach(path -> {
            if (!path.getKey().startsWith("/api/")) {
                return;
            }
            final var operation = path.getValue().path("get");
            if (operation.isMissingNode()) {
                return;
            }
            // only JSON results; e.g. not the (large) area code DB downloads
            if (operation.path("responses").path("200").path("content").path(MediaType.APPLICATION_JSON_VALUE)
                    .isMissingNode()) {
                return;
            }
            final var pathValues = new HashMap<String, String>();
            final var queryValues = new java.util.LinkedHashMap<String, String>();
            var complete = true;
            for (final var parameter : operation.path("parameters")) {
                final var value = example(parameter);
                if (value.isEmpty()) {
                    if (parameter.path("required").asBoolean(false)) {
                        complete = false; // e.g. dwldSe, which has no example
                    }
                    continue;
                }
                switch (parameter.path("in").asString()) {
                    case "path" -> pathValues.put(parameter.path("name").asString(), value.get());
                    case "query" -> queryValues.put(parameter.path("name").asString(), value.get());
                    default -> {
                    }
                }
            }
            if (!complete) {
                return;
            }
            // relative to the test server; values are encoded by the client's URI builder
            final var uri = UriComponentsBuilder.fromPath(path.getKey()).buildAndExpand(pathValues) + " "
                    + queryValues;
            tests.add(DynamicTest.dynamicTest("GET " + uri, () -> {
                final var result = client().get()
                        .uri(b -> {
                            b.path(path.getKey());
                            queryValues.forEach(b::queryParam);
                            return b.build(pathValues);
                        })
                        .accept(MediaType.APPLICATION_JSON)
                        .exchange()
                        .expectStatus().isOk()
                        .expectBody(String.class).returnResult().getResponseBody();
                final var node = JSON_MAPPER.readTree(result);
                if (node.isArray()) {
                    assertThat(node).as("items of %1$s", uri).isNotEmpty();
                } else {
                    assertThat(node.isObject() && !node.isEmpty()).as("an item from %1$s", uri).isTrue();
                }
            }));
        });
        assertThat(tests).as("operations with complete examples").isNotEmpty();
        return tests;
    }
}
