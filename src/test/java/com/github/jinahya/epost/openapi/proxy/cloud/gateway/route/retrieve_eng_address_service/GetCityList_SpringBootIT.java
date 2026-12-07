package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractRequestTypeTestUtils;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route._RouteSpringBootIT;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

@DisplayName("/getCityList")
@Slf4j
class GetCityList_SpringBootIT
        extends _RouteSpringBootIT {

    // -----------------------------------------------------------------------------------------------------------------
    static Stream<Arguments> getArgumentsStream() {
        return Stream.of(
                Arguments.of("Jeonnam-Gwangju")
        );
    }

    private static Stream<CityEngListRequest> getRequestStream() {
        return AbstractRequestTypeTestUtils.mapMediaType(
                Stream.of(
                        CityEngListRequest.of(null, "Jeonnam-Gwangju")
                )
        );
    }

    // -----------------------------------------------------------------------------------------------------------------
    @MethodSource({
            "getRequestStream"
    })
    @ParameterizedTest
    void __(final CityEngListRequest request) {
        final var response = exchange(request);
        assertValid(response);
        assertSucceeded(response);
        java.util.Optional.ofNullable(response.getCityEngList()).orElseGet(java.util.List::of).forEach(e -> {
            log.debug("cityEngList: {}", e);
        });
    }
}
