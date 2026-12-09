package com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_service.NewAddressListAreaCdRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_service.NewAddressListAreaCdResponse.NewAddressListAreaCd;
import com.github.jinahya.epost.openapi.proxy.web.bind._ApiController_SpringBootIT;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.server.core.TypeReferences;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;

import java.util.Optional;
import java.util.stream.Stream;

import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service._RetrieveNewAdressAreaCdServiceApiConstants.REQUEST_PARAM_SEARCH_SE;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service._RetrieveNewAdressAreaCdServiceApiConstants.REQUEST_PARAM_SRCHWRD;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service._RetrieveNewAdressAreaCdServiceApiConstants.REQUEST_URI_SEARCH;
import static org.assertj.core.api.Assertions.assertThat;

class RetrieveNewAdressAreaCdServiceApiController_SpringBootIT
        extends _ApiController_SpringBootIT<
        RetrieveNewAdressAreaCdServiceApiController, RetrieveNewAdressAreaCdServiceApiService> {

    // -----------------------------------------------------------------------------------------------------------------
    @SuppressWarnings({
            "java:S1144" // unused
    })
    private static Stream<Arguments> getSearchArgumentsStream() {
        return Stream.of(
                Arguments.of(NewAddressListAreaCdRequest.SEARCH_SE_ROAD, "세종로 17", null),
                Arguments.of(null, "세종로 17", MediaType.APPLICATION_NDJSON_VALUE), // searchSe defaults to road
                Arguments.of(NewAddressListAreaCdRequest.SEARCH_SE_DONG, "세종로 81-3", null),
                Arguments.of(NewAddressListAreaCdRequest.SEARCH_SE_POST, "12621", MediaType.APPLICATION_NDJSON_VALUE)
        );
    }

    // -----------------------------------------------------------------------------------------------------------------
    @DisplayName("GET " + REQUEST_URI_SEARCH)
    @MethodSource({"getSearchArgumentsStream"})
    @ParameterizedTest
    void search__(final String searchSe, final String srchwrd, final String accept) {
        final var result = readList(
                NewAddressListAreaCd.class,
                b -> {
                    Optional.ofNullable(searchSe).ifPresent(v -> b.queryParam(REQUEST_PARAM_SEARCH_SE, v));
                    return b.path(REQUEST_URI_SEARCH).queryParam(REQUEST_PARAM_SRCHWRD, srchwrd).build();
                },
                accept,
                new TypeReferences.EntityModelType<>() {
                }
        );
        assertThat(result)
                .isNotEmpty()
                .map(EntityModel::getContent)
                .doesNotContainNull()
                .allSatisfy(this::assertValid);
    }

    @DisplayName("GET " + REQUEST_URI_SEARCH + " (application/json)")
    @Test
    void search__applicationJson() {
        webTestClient()
                .get()
                .uri(b -> b.path(REQUEST_URI_SEARCH).queryParam(REQUEST_PARAM_SRCHWRD, "세종로 17").build())
                .accept(MediaType.APPLICATION_JSON)
                .exchange()
                .expectStatus().isOk()
                .expectHeader().contentTypeCompatibleWith(MediaType.APPLICATION_JSON)
                .expectBody()
                .jsonPath("$[0].zipNo").isNotEmpty();
    }

    /**
     * A {@code dong} search without a lot number is rejected by the upstream ({@code returnCode=01}).
     */
    @DisplayName("GET " + REQUEST_URI_SEARCH + "?searchSe=dong (without a lot number) -> 502")
    @Test
    void search__badGateway_whenUpstreamRejects() {
        webTestClient()
                .get()
                .uri(b -> b.path(REQUEST_URI_SEARCH)
                        .queryParam(REQUEST_PARAM_SEARCH_SE, NewAddressListAreaCdRequest.SEARCH_SE_DONG)
                        .queryParam(REQUEST_PARAM_SRCHWRD, "홍문동")
                        .build())
                .exchange()
                .expectStatus().isEqualTo(HttpStatus.BAD_GATEWAY);
    }
}
