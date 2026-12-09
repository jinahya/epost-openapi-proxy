package com.github.jinahya.epost.openapi.proxy.web.bind.download_area_code_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.download_area_code_service.AreaCodeInfoRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.download_area_code_service.AreaCodeInfoResponse;
import com.github.jinahya.epost.openapi.proxy.web.bind._ApiController_SpringBootIT;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.slf4j.Logger;
import org.springframework.boot.logging.LogLevel;
import org.springframework.boot.logging.LoggingSystem;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.core.io.buffer.DataBufferUtils;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * A class for unit-testing {@link DownloadAreaCodeServiceApiController} class.
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 * @see DownloadAreaCodeServiceApiController_SpringBootTest
 */
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Slf4j
class DownloadAreaCodeServiceApiController_SpringBootIT
        extends _ApiController_SpringBootIT<DownloadAreaCodeServiceApiController, DownloadAreaCodeServiceApiService> {

    // ----------------------------------------------------------------------------------------------- /.../areaCodeInfo
    @DisplayName("GET " + _DownloadAreaCodeServiceApiConstants.REQUEST_URI_AREA_CODE_INFO)
    @NullSource
    @ValueSource(strings = {MediaType.APPLICATION_JSON_VALUE, MediaType.APPLICATION_NDJSON_VALUE})
    @ParameterizedTest
    void readAreaCodeInfo__(final String accept) {
        final var infos = readList(
                AreaCodeInfoResponse.class,
                b -> b.path(_DownloadAreaCodeServiceApiConstants.REQUEST_URI_AREA_CODE_INFO).build(),
                accept
        );
        assertThat(infos)
                .hasSize(AreaCodeInfoRequest.DwldSe.values().length)
                .doesNotContainNull()
                .allSatisfy(c -> {
                    assertValid(c);
                    assertThat(c.getCmmMsgHeader()).isNull();
                });
    }

    @DisplayName(
            "GET " + _DownloadAreaCodeServiceApiConstants.REQUEST_URI_AREA_CODE_INFO + " (default is a JSON array)")
    @Test
    void readAreaCodeInfo__defaultsToJsonArray() {
        webTestClient()
                .get()
                .uri(b -> b.path(_DownloadAreaCodeServiceApiConstants.REQUEST_URI_AREA_CODE_INFO).build())
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$").isArray()
                .jsonPath("$[0].file").isNotEmpty()
                .jsonPath("$[0]._links").doesNotExist();
    }

    // -------------------------------------------------------------------------------------- /.../areaCodeInfo/{dwldSe}
    @DisplayName("GET " + _DownloadAreaCodeServiceApiConstants.REQUEST_URI_DWLD_SE)
    @EnumSource(AreaCodeInfoRequest.DwldSe.class)
    @ParameterizedTest
    void readAreaCodeInfo__(final AreaCodeInfoRequest.DwldSe dwldSe) {
        final var info = readSingle(
                AreaCodeInfoResponse.class,
                b -> b.path(_DownloadAreaCodeServiceApiConstants.REQUEST_URI_DWLD_SE).build(dwldSe.text()),
                null
        );
        assertValid(info);
        assertThat(info.getFile()).isNotBlank();
        assertThat(info.getCmmMsgHeader()).isNull();
    }

    @DisplayName("GET " + _DownloadAreaCodeServiceApiConstants.REQUEST_URI_DWLD_SE + " (application/json, no _links)")
    @Test
    void readAreaCodeInfo__applicationJson() {
        webTestClient()
                .get()
                .uri(b -> b.path(_DownloadAreaCodeServiceApiConstants.REQUEST_URI_DWLD_SE)
                        .build(AreaCodeInfoRequest.DwldSe._1.text()))
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$.file").isNotEmpty()
                .jsonPath("$._links").doesNotExist();
    }

    // ---------------------------------------------------------------------------------------------- /.../{dwldSe}/file
    @DisplayName("GET " + _DownloadAreaCodeServiceApiConstants.REQUEST_URI_FILE)
    @EnumSource(AreaCodeInfoRequest.DwldSe.class)
    @ParameterizedTest
    void readAreaCodeInfoFile__(final AreaCodeInfoRequest.DwldSe dwldSe) {
        final var body = webTestClient()
                .get()
                .uri(b -> b.path(_DownloadAreaCodeServiceApiConstants.REQUEST_URI_FILE).build(dwldSe.text()))
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.TEXT_PLAIN)
                .expectBody(String.class)
                .returnResult()
                .getResponseBody();
        assertThat(body).isNotBlank();
        final var uri = URI.create(body.strip());
        assertThat(uri.getScheme()).isIn("http", "https");
        assertThat(uri.getPath()).endsWith(".zip");
    }

    // --------------------------------------------------------------------------------------- /.../{dwldSe}/fileContent

    /**
     * Checks the headers, and the first chunk only, of the (smallest) file; the full download is covered by the
     * disabled test below.
     */
    @DisplayName("GET " + _DownloadAreaCodeServiceApiConstants.REQUEST_URI_FILE_CONTENT + "?attach=true (headers)")
    @Test
    void readAreaCodeInfoFileContent__headers() {
        final var result = webTestClient()
                .get()
                .uri(b -> b.path(_DownloadAreaCodeServiceApiConstants.REQUEST_URI_FILE_CONTENT)
                        .queryParam(_DownloadAreaCodeServiceApiConstants.PARAM_ATTACH, true)
                        .build(AreaCodeInfoRequest.DwldSe._4.text()))
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentType("application/zip")
                .expectHeader().value(HttpHeaders.CONTENT_DISPOSITION, v -> assertThat(v).startsWith("attachment"))
                .returnResult(DataBuffer.class);
        final var first = result.getResponseBody().blockFirst();
        assertThat(first).isNotNull();
        assertThat(first.readableByteCount()).isPositive();
        DataBufferUtils.release(first);
    }

    @Disabled("takes too long, baby")
    @DisplayName("GET " + _DownloadAreaCodeServiceApiConstants.REQUEST_URI_FILE_CONTENT)
    @EnumSource(AreaCodeInfoRequest.DwldSe.class)
    @ParameterizedTest
    void readAreaCodeInfoFileContent__(final AreaCodeInfoRequest.DwldSe dwldSe) {
        // https://stackoverflow.com/a/41639534/330457
        LoggingSystem.get(ClassLoader.getSystemClassLoader())
                .setLogLevel(Logger.ROOT_LOGGER_NAME, LogLevel.ERROR);
        webTestClient()
                .get()
                .uri(b -> b.path(_DownloadAreaCodeServiceApiConstants.REQUEST_URI_FILE_CONTENT).build(dwldSe.text()))
                .exchange()
                .expectStatus().isOk()
                .returnResult(DataBuffer.class)
                .consumeWith(r -> {
                    r.getResponseBody()
                            .doOnNext(DataBufferUtils::release)
                            .blockLast();
                })
        ;
    }
}