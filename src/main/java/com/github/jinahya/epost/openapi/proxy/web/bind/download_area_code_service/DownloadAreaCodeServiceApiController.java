package com.github.jinahya.epost.openapi.proxy.web.bind.download_area_code_service;

import com.github.jinahya.epost.openapi.proxy._hidden._com.springframework.web.util._UriComponents_Utils;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.download_area_code_service.AreaCodeInfoRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.download_area_code_service.AreaCodeInfoRequest.DwldSe;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.download_area_code_service.AreaCodeInfoResponse;
import com.github.jinahya.epost.openapi.proxy.web.bind._ApiController;
import com.github.jinahya.epost.openapi.proxy.web.reactive.function.client.WebClientUtils;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.headers.Header;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.reactivestreams.Publisher;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.ContentDisposition;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.util.UriComponentsBuilder;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Optional;
import java.util.function.Consumer;

@Tag(
        name = _DownloadAreaCodeServiceApiConstants.TAG,
        description = """
                Downloadable files of postal (area) codes.
                Backed by the `downloadAreaCodeService` upstream service."""
)
@RestController
@RequiredArgsConstructor(access = AccessLevel.PACKAGE)
@Slf4j
class DownloadAreaCodeServiceApiController
        extends _ApiController<DownloadAreaCodeServiceApiService> {

    // -------------------------------------------------------------------------------------------------------- OPENAPI
    private static final String DESCRIPTION_BAD_REQUEST = "Unknown `dwldSe`.";

    private static final String DESCRIPTION_DWLD_SE = """
            The kind of the file to download; \
            `1` for 우편번호 전체 (all), \
            `2` for 우편번호 변경분 (changes), \
            `3` for 범위 주소 (ranged addresses), \
            `4` for 사서함 주소 (P.O. box addresses).""";

    private static Iterable<Link> links(final AreaCodeInfoResponse response) {
        final var request = response.getRequestInstance();
        return List.of(
                Link.of(UriComponentsBuilder.fromPath(_DownloadAreaCodeServiceApiConstants.REQUEST_URI_DWLD_SE)
                                .build(request.getDwldSe().text())
                                .toString())
                        .withSelfRel(),
                Link.of(UriComponentsBuilder.fromPath(_DownloadAreaCodeServiceApiConstants.REQUEST_URI_FILE)
                                .build(request.getDwldSe().text())
                                .toString())
                        .withRel(_DownloadAreaCodeServiceApiConstants.REL_FILE)
                        .withTitle("The URL of the file"),
                Link.of(UriComponentsBuilder.fromPath(_DownloadAreaCodeServiceApiConstants.REQUEST_URI_FILE_CONTENT)
                                .build(request.getDwldSe().text())
                                .toString())
                        .withRel(_DownloadAreaCodeServiceApiConstants.REL_FILE_CONTENT)
                        .withTitle("The content of the file")
        );
    }

    private EntityModel<AreaCodeInfoResponse> model(final AreaCodeInfoResponse response) {
        response.setCmmMsgHeader(null);
        return EntityModel.of(response, links(response));
    }

    private Publisher<DataBuffer> getFileContentPublisher(final DwldSe dwldSe,
                                                          final Consumer<? super String> filenameConsumer) {
        return service().exchange(AreaCodeInfoRequest.of(dwldSe))
                .map(AreaCodeInfoResponse::getFile)
                .flatMapMany(f -> {
                    final String filename = _UriComponents_Utils.getFile(f, true).orElse(null);
                    filenameConsumer.accept(filename);
                    return WebClientUtils.retrieveBodyToFlux(f, DataBuffer.class);
                });
    }

    // ------------------------------------------------------------------------------------------ STATIC_FACTORY_METHODS

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS

    // --------------------------------------------------------------------------------------------------------------- /

    /**
     * Reads all responses for all values {@link DwldSe} enum.
     *
     * @param exchange a server web exchange.
     * @return a flux of all responses for all values of {@link DwldSe} enum.
     */
    @Operation(
            operationId = "readAreaCodeInfos",
            summary = "Reads area code infos of all kinds.",
            description = "Reads the area code info for each kind (`dwldSe`) of the files."
    )
    @ApiResponse(
            responseCode = "200",
            description = """
                    Area code infos; streamed, one per line, with `application/x-ndjson`, or as a JSON array with \
                    `application/hal+json` (or `application/json`)."""
    )
    @GetMapping(
            path = {
                    _DownloadAreaCodeServiceApiConstants.REQUEST_URI_AREA_CODE_INFO
            },
            produces = {
                    MediaType.APPLICATION_NDJSON_VALUE,
                    MediaTypes.HAL_JSON_VALUE,
                    MediaType.APPLICATION_JSON_VALUE
            }
    )
    Flux<EntityModel<AreaCodeInfoResponse>> readAreaCodeInfo(final ServerWebExchange exchange) {
        return Flux.fromArray(DwldSe.values())
                .flatMapSequential(v -> service().exchange(AreaCodeInfoRequest.of(v)))
                .map(this::model);
    }

    // ------------------------------------------------------------------------------------------------------- /{dwldSe}

    /**
     * Reads a response for specified value of {@link DwldSe} enum.
     *
     * @param exchange a server web exchange.
     * @param dwldSe   the value of {@link DwldSe} enum for the response.
     * @return a mono of the responses for the {@code dwldSe}.
     */
    @Operation(
            operationId = "readAreaCodeInfo",
            summary = "Reads an area code info.",
            description = "Reads the area code info, which contains the URL of the file, of specified kind."
    )
    @ApiResponse(responseCode = "200", description = "The area code info.")
    @ApiResponse(responseCode = "400", description = DESCRIPTION_BAD_REQUEST, content = @Content)
    @GetMapping(
            path = {
                    _DownloadAreaCodeServiceApiConstants.REQUEST_URI_DWLD_SE
            },
            produces = {
                    MediaTypes.HAL_JSON_VALUE,
                    MediaType.APPLICATION_JSON_VALUE
            }
    )
    Mono<EntityModel<AreaCodeInfoResponse>> readAreaCodeInfo(
            final ServerWebExchange exchange,
            @Parameter(description = DESCRIPTION_DWLD_SE)
            @PathVariable(_DownloadAreaCodeServiceApiConstants.PATH_NAME_DWLD_SE) final DwldSe dwldSe) {
        return service()
                .exchange(AreaCodeInfoRequest.of(dwldSe))
                .map(r -> r.cmmMsgHeader(null))
                .map(this::model);
    }

    // -------------------------------------------------------------------------------------------------- /{dwldSe}/file

    /**
     * Reads the {@code $.file} value of the {@link AreaCodeInfoResponse} retrieved for specified {@link DwldSe}.
     *
     * @param exchange a server web exchange.
     * @param dwldSe   the value of {@link DwldSe} to download.
     * @return a mono of {@code $.file} value of the {@link AreaCodeInfoResponse} for {@code dwldSe}.
     */
    @Operation(
            operationId = "readAreaCodeInfoFile",
            summary = "Reads the URL of a file.",
            description = "Reads the URL (`$.file`) of the file of specified kind."
    )
    @ApiResponse(
            responseCode = "200",
            description = "The URL of the file.",
            content = @Content(
                    mediaType = MediaType.TEXT_PLAIN_VALUE,
                    schema = @Schema(type = "string", format = "uri")
            )
    )
    @ApiResponse(responseCode = "400", description = DESCRIPTION_BAD_REQUEST, content = @Content)
    @GetMapping(
            path = {
                    _DownloadAreaCodeServiceApiConstants.REQUEST_URI_FILE
            },
            produces = {
                    MediaType.TEXT_PLAIN_VALUE
            }
    )
    Mono<String> readAreaCodeInfoFile(
            final ServerWebExchange exchange,
            @Parameter(description = DESCRIPTION_DWLD_SE)
            @PathVariable(_DownloadAreaCodeServiceApiConstants.PATH_NAME_DWLD_SE) final DwldSe dwldSe) {
        return service()
                .exchange(AreaCodeInfoRequest.of(dwldSe))
                .map(v -> v.cmmMsgHeader(null))
                .map(AreaCodeInfoResponse::getFile);
    }

    // ------------------------------------------------------------------------------------------ /{dwldSe}/file/content

    /**
     * Reads(downloads) the {@link AreaCodeInfoResponse#getFile() file} content of the response for specified value of
     * {@link DwldSe}.
     *
     * @param exchange a server web exchange.
     * @param dwldSe   the value of {@link DwldSe} to download.
     * @param attach   a flag for using {@value HttpHeaders#CONTENT_DISPOSITION} header with {@code attachment}.
     * @param filename a value for the {@code filename} element of the {@value HttpHeaders#CONTENT_DISPOSITION} header.
     * @return a flux of data buffers.
     */
    @Operation(
            operationId = "readAreaCodeInfoFileContent",
            summary = "Downloads a file.",
            description = "Downloads (relays) the content of the file of specified kind."
    )
    @ApiResponse(
            responseCode = "200",
            description = "The content of the file.",
            headers = @Header(
                    name = HttpHeaders.CONTENT_DISPOSITION,
                    description = "Present, as `attachment`, only when `attach` is `true`.",
                    schema = @Schema(type = "string")
            ),
            content = {
                    @Content(
                            mediaType = "application/zip",
                            schema = @Schema(type = "string", format = "binary")
                    ),
                    @Content(
                            mediaType = MediaType.APPLICATION_OCTET_STREAM_VALUE,
                            schema = @Schema(type = "string", format = "binary")
                    )
            }
    )
    @ApiResponse(responseCode = "400", description = DESCRIPTION_BAD_REQUEST, content = @Content)
    @GetMapping(
            path = {
                    _DownloadAreaCodeServiceApiConstants.REQUEST_URI_FILE_CONTENT
            },
            produces = {
                    // the first one is used unless the client asks for the other; all files are zip archives
                    "application/zip",
                    MediaType.APPLICATION_OCTET_STREAM_VALUE
            }
    )
    Publisher<DataBuffer> readAreaCodeInfoFileContent(
            final ServerWebExchange exchange,
            @Parameter(description = DESCRIPTION_DWLD_SE)
            @PathVariable(_DownloadAreaCodeServiceApiConstants.PATH_NAME_DWLD_SE) final DwldSe dwldSe,
            @Parameter(description = "Whether to respond with a `Content-Disposition: attachment` header.")
            @RequestParam(value = _DownloadAreaCodeServiceApiConstants.PARAM_ATTACH, required = false)
            final Boolean attach,
            @Parameter(description = """
                    The `filename` of the `Content-Disposition` header, when `attach` is `true`; defaults to the \
                    name of the upstream file.""")
            @RequestParam(value = _DownloadAreaCodeServiceApiConstants.PARAM_FILENAME, required = false)
            final String filename) {
        return getFileContentPublisher(
                dwldSe,
                f -> {
                    // attach 가 true 이고 filename 혹은 f 가 present 할 경우,
                    // Content-Disposition: attachment; filename="v" 헤더를 붙인다.
                    if (attach == null || !attach) {
                        return;
                    }
                    Optional.ofNullable(filename)
                            .map(String::strip)
                            .filter(v -> !v.isBlank())
                            .or(() -> Optional.ofNullable(f).map(String::strip).filter(v -> !v.isBlank()))
                            .ifPresent(v -> {
                                beforeCommit(exchange.getResponse(), r -> {
                                    // https://stackoverflow.com/a/20933751/330457
                                    // https://stackoverflow.com/q/93551/330457
                                    final var encoded = URLEncoder.encode(v, StandardCharsets.UTF_8)
                                            .replace("+", "%20"); // RFC 5987
                                    if (encoded.equals(v)) {
                                        r.getHeaders().setContentDisposition(
                                                ContentDisposition.attachment().filename(encoded).build()
                                        );
                                    } else {
                                        final var filename1 = "filename=\"" + dwldSe.text() + ".zip\"";
                                        // uppercase 'UTF-8' doesn't work, at least, with Postman
                                        final var filename2 = "filename*=utf-8''" + encoded;
                                        final var headerVal = "attachment; " + filename1 + "; " + filename2;
                                        r.getHeaders().set(HttpHeaders.CONTENT_DISPOSITION, headerVal);
                                    }
                                });
                            });
                }
        );
    }
}
