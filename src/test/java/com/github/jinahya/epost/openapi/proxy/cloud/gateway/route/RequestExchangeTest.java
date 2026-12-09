package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.RoadEngListRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_search_all_service.NewAddressListAreaCdSearchAllRequest;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.client.ClientResponse;
import org.springframework.web.reactive.function.client.WebClient;
import org.springframework.web.server.ResponseStatusException;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import static org.assertj.core.api.Assertions.assertThat;

class RequestExchangeTest {

    @Test
    void preservesPlusInQueryValues() {
        final var request = NewAddressListAreaCdSearchAllRequest.of("key+/=", "서울 + 2", 32, 1);
        final var client = WebClient.builder().exchangeFunction(outgoing -> {
            assertThat(outgoing.url().getRawQuery()).contains(
                    _RouteConstants.PARAM_SERVICE_KEY + "=key%2B/%3D",
                    "srchwrd=%EC%84%9C%EC%9A%B8%20%2B%202");
            return Mono.just(response("""
                                              {"cmmMsgHeader":{"successYN":"Y","returnCode":"00"}}
                                              """));
        }).build();

        StepVerifier.create(request.exchange(client)).expectNextCount(1).verifyComplete();
        assertThat(request.toString()).doesNotContain("key+/=");
    }

    @Test
    void rejectsAnExplicitErrorCodeEvenWhenSuccessFlagIsSet() {
        final var client = WebClient.builder().exchangeFunction(outgoing -> Mono.just(response("""
                                                                                                       {"cmmMsgHeader":{"successYN":"Y","returnCode":"03","errMsg":"No results"}}
                                                                                                       """))).build();
        final var request = NewAddressListAreaCdSearchAllRequest.of(null, "Seoul", 32, 1);

        StepVerifier.create(request.exchange(client))
                .expectErrorSatisfies(error -> assertThat(error)
                        .isInstanceOfSatisfying(UpstreamResponseException.class, upstream -> {
                            assertThat(upstream.getStatusCode()).isEqualTo(HttpStatus.BAD_GATEWAY);
                            assertThat(upstream.getReturnCode()).isEqualTo("03");
                        }))
                .verify();
    }

    @Test
    void rejectsAnEmptySuccessfulResponse() {
        final var client = WebClient.builder().exchangeFunction(outgoing -> Mono.just(
                ClientResponse.create(HttpStatus.NO_CONTENT).build())).build();
        final var request = NewAddressListAreaCdSearchAllRequest.of(null, "Seoul", 32, 1);

        StepVerifier.create(request.exchange(client))
                .expectErrorSatisfies(error -> assertThat(error)
                        .isInstanceOfSatisfying(ResponseStatusException.class,
                                                status -> assertThat(status.getStatusCode())
                                                        .isEqualTo(HttpStatus.BAD_GATEWAY)))
                .verify();
    }

    /**
     * XML is read with Jackson, with repeated elements as a list, even with a client of default codecs.
     */
    @ParameterizedTest
    @ValueSource(strings = {MediaType.APPLICATION_XML_VALUE, MediaType.TEXT_XML_VALUE, "text/xml;charset=UTF-8"})
    void xml(final String contentType) {
        final var client = WebClient.builder().exchangeFunction(outgoing -> Mono.just(
                ClientResponse.create(HttpStatus.OK)
                        .header(HttpHeaders.CONTENT_TYPE, contentType)
                        .body("""
                                      <?xml version="1.0" encoding="UTF-8"?>
                                      <RoadEngListResponse>
                                        <cmmMsgHeader><successYN>Y</successYN><returnCode>00</returnCode></cmmMsgHeader>
                                        <roadEngList><roadEngName>Dado-ro</roadEngName></roadEngList>
                                        <roadEngList><roadEngName>Daedeok-gil</roadEngName></roadEngList>
                                      </RoadEngListResponse>
                                      """)
                        .build())).build();
        final var request = RoadEngListRequest.of(null, "Seoul", "Jongno-gu", "D");

        StepVerifier.create(request.exchange(client))
                .assertNext(response -> assertThat(response.getRoadEngList())
                        .extracting(e -> e.getRoadEngName())
                        .containsExactly("Dado-ro", "Daedeok-gil"))
                .verifyComplete();
    }

    private static ClientResponse response(final String json) {
        return ClientResponse.create(HttpStatus.OK)
                .header(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .body(json)
                .build();
    }
}
