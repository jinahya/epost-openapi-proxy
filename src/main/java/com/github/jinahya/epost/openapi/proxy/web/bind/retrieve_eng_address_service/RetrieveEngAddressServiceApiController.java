package com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_eng_address_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.PageInfo;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.CityEngListRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.CityEngListResponse;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.DistrictEngFirstNameListRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.DistrictEngFirstNameListResponse;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.DistrictEngListRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.DistrictEngListResponse;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.LandAddressEngSearchListRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.LandAddressEngSearchListResponse;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.LandAddressEngSearchListResponse.LandAddressEngSearchList;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.RoadAddressEngSearchListRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.RoadAddressEngSearchListResponse;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.RoadEngFirstNameListRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.RoadEngFirstNameListResponse;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.RoadEngListRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.RoadEngListResponse;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.StateEngListRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.StateEngListResponse;
import com.github.jinahya.epost.openapi.proxy.web.bind._ApiController;
import com.github.jinahya.epost.openapi.proxy.web.bind._Pagination;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Locale;
import java.util.Objects;
import java.util.function.Predicate;

import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_eng_address_service._RetrieveEngAddressServiceApiConstants.PATH_NAME_CITY_NAME;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_eng_address_service._RetrieveEngAddressServiceApiConstants.PATH_NAME_DISTRICT_NAME;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_eng_address_service._RetrieveEngAddressServiceApiConstants.PATH_NAME_ROAD_NAME;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_eng_address_service._RetrieveEngAddressServiceApiConstants.PATH_NAME_STATE_NAME;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_eng_address_service._RetrieveEngAddressServiceApiConstants.REQUEST_URI_CITIES;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_eng_address_service._RetrieveEngAddressServiceApiConstants.REQUEST_URI_CITY;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_eng_address_service._RetrieveEngAddressServiceApiConstants.REQUEST_URI_DISTRICT_ADDRESSES;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_eng_address_service._RetrieveEngAddressServiceApiConstants.REQUEST_URI_ROAD;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_eng_address_service._RetrieveEngAddressServiceApiConstants.REQUEST_URI_ROADS;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_eng_address_service._RetrieveEngAddressServiceApiConstants.REQUEST_URI_ROAD_ADDRESSES;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_eng_address_service._RetrieveEngAddressServiceApiConstants.REQUEST_URI_STATE;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_eng_address_service._RetrieveEngAddressServiceApiConstants.REQUEST_URI_STATES;

@Tag(
        name = _RetrieveEngAddressServiceApiConstants.TAG,
        description = """
                Korean addresses in English; states, cities, districts, roads, and their addresses.
                Backed by the `retrieveEngAddressService` upstream service."""
)
@Validated
@RestController
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Slf4j
@SuppressWarnings({
        "java:S101" // class _Retrieve...
})
class RetrieveEngAddressServiceApiController
        extends _ApiController<RetrieveEngAddressServiceApiService> {

    // -------------------------------------------------------------------------------------------------------- OPENAPI
    private static final String DESCRIPTION_STATE_NAME = "The English name of the state (시/도).";

    private static final String EXAMPLE_STATE_NAME = "Jeonnam-Gwangju";

    private static final String DESCRIPTION_CITY_NAME = "The English name of the city (시/군/구).";

    private static final String EXAMPLE_CITY_NAME = "Naju-si";

    private static final String DESCRIPTION_DISTRICT_NAME = "The English name of the district (읍/면/동).";

    private static final String EXAMPLE_DISTRICT_NAME = "Daeho-dong";

    private static final String DESCRIPTION_ROAD_NAME = "The English name of the road (도로명).";

    private static final String EXAMPLE_ROAD_NAME = "Daeho-gil";

    private static final String DESCRIPTION_OK_MULTIPLE = """
            Matching items; as a JSON array with `application/json`, or streamed, one per line, with \
            `application/x-ndjson`.""";

    private static final String DESCRIPTION_OK_MULTIPLE_UNDER_PARENT = DESCRIPTION_OK_MULTIPLE + """
             An empty result (`[]`), not `404`, when the parent (state, city, district or road) in the path doesn't \
            exist; parents are not looked up.""";

    private static final String DESCRIPTION_OK_SINGLE = "The matching item.";

    private static final String DESCRIPTION_NOT_FOUND = "No matching item.";

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Returns the first of specified matches, or an error of {@link HttpStatus#NOT_FOUND}, which is rendered as an
     * error response (e.g. an RFC 9457 problem detail), when there is none.
     */
    private static <T> Mono<T> firstOrNotFound(final ServerWebExchange exchange, final Flux<T> matches) {
        return matches.next().switchIfEmpty(Mono.error(() -> new ResponseStatusException(
                HttpStatus.NOT_FOUND, "no match for " + exchange.getRequest().getPath().value())));
    }

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS

    // ----------------------------------------------------------------------------------------------------- /.../states
    private Flux<StateEngListResponse.StateEngList> statePublisher(
            final Predicate<? super StateEngListResponse.StateEngList> filter) {
        return service().exchange(new StateEngListRequest())
                .flatMapMany(r -> Flux.fromIterable(Objects.requireNonNullElse(r.getStateEngList(), List.of())))
                .filter(filter)
                ;
    }

    @Operation(
            operationId = "readEngStates",
            summary = "Reads all states.",
            description = "Reads all states (시/도)."
    )
    @ApiResponse(responseCode = "200", description = DESCRIPTION_OK_MULTIPLE)
    @GetMapping(
            path = REQUEST_URI_STATES,
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_NDJSON_VALUE
            }
    )
    Flux<StateEngListResponse.StateEngList> readStates(final ServerWebExchange exchange) {
        return statePublisher(v -> true);
    }

    @Operation(
            operationId = "readEngState",
            summary = "Reads a state.",
            description = "Reads the state of specified name."
    )
    @ApiResponse(responseCode = "200", description = DESCRIPTION_OK_SINGLE)
    @ApiResponse(responseCode = "404", description = DESCRIPTION_NOT_FOUND, content = @Content)
    @GetMapping(
            path = REQUEST_URI_STATE,
            produces = {
                    MediaType.APPLICATION_JSON_VALUE
            }
    )
    Mono<StateEngListResponse.StateEngList> readState(
            final ServerWebExchange exchange,
            @Parameter(description = DESCRIPTION_STATE_NAME, example = EXAMPLE_STATE_NAME)
            @PathVariable(PATH_NAME_STATE_NAME) final String stateName) {
        return firstOrNotFound(exchange, statePublisher(s -> stateName.equals(s.getStateEngName())));
    }

    // ---------------------------------------------------------------------------------- /.../states/{stateName}/cities

    private Flux<CityEngListResponse.CityEngList> cityPublisher(
            final String statEngName, final Predicate<? super CityEngListResponse.CityEngList> filter) {
        return service().exchange(CityEngListRequest.of(null, statEngName))
                .flatMapMany(r -> Flux.fromIterable(Objects.requireNonNullElse(r.getCityEngList(), List.of())))
                .filter(filter)
                ;
    }

    @Operation(
            operationId = "readEngCities",
            summary = "Reads all cities.",
            description = "Reads all cities (시/군/구) in specified state."
    )
    @ApiResponse(responseCode = "200", description = DESCRIPTION_OK_MULTIPLE_UNDER_PARENT)
    @GetMapping(
            path = REQUEST_URI_CITIES,
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_NDJSON_VALUE
            }
    )
    Flux<CityEngListResponse.CityEngList> readCities(
            final ServerWebExchange exchange,
            @Parameter(description = DESCRIPTION_STATE_NAME, example = EXAMPLE_STATE_NAME)
            @PathVariable(name = PATH_NAME_STATE_NAME) final String stateName) {
        return cityPublisher(stateName, c -> true);
    }

    @Operation(
            operationId = "readEngCity",
            summary = "Reads a city.",
            description = "Reads the city of specified name in specified state."
    )
    @ApiResponse(responseCode = "200", description = DESCRIPTION_OK_SINGLE)
    @ApiResponse(responseCode = "404", description = DESCRIPTION_NOT_FOUND, content = @Content)
    @GetMapping(
            path = REQUEST_URI_CITY,
            produces = {
                    MediaType.APPLICATION_JSON_VALUE
            }
    )
    Mono<CityEngListResponse.CityEngList> readCity(
            final ServerWebExchange exchange,
            @Parameter(description = DESCRIPTION_STATE_NAME, example = EXAMPLE_STATE_NAME)
            @PathVariable(name = PATH_NAME_STATE_NAME) final String stateName,
            @Parameter(description = DESCRIPTION_CITY_NAME, example = EXAMPLE_CITY_NAME)
            @PathVariable(name = PATH_NAME_CITY_NAME) final String cityName) {
        return firstOrNotFound(exchange, cityPublisher(stateName, c -> cityName.equals(c.getCityEngName())));
    }

    // ------------------------------------------------------------- /.../states/{stateName}/cities/{cityName}/districts
    private Flux<DistrictEngListResponse.DistrictEngList> districtPublisher(
            final String stateName, final String cityName,
            final Predicate<? super DistrictEngFirstNameListResponse.DistrictEngFirstNameList> filter1,
            final Predicate<? super DistrictEngListResponse.DistrictEngList> filter2) {
        return service().exchange(DistrictEngFirstNameListRequest.of(null, stateName, cityName))
                .flatMapMany(
                        r -> Flux.fromIterable(Objects.requireNonNullElse(r.getDistrictEngFirstNameList(), List.of())))
                .filter(filter1)
                .map(e -> DistrictEngListRequest.of(null, stateName, cityName, e.getDistrictEngFirstName()))
                .flatMapSequential(r -> service().exchange(r), 5)
                .flatMap(r -> Flux.fromIterable(Objects.requireNonNullElse(r.getDistrictEngList(), List.of())))
                .filter(filter2);
    }

    @Operation(
            operationId = "readEngDistricts",
            summary = "Reads all districts.",
            description = "Reads all districts (읍/면/동) in specified city."
    )
    @ApiResponse(responseCode = "200", description = DESCRIPTION_OK_MULTIPLE_UNDER_PARENT)
    @GetMapping(
            path = _RetrieveEngAddressServiceApiConstants.REQUEST_URI_DISTRICTS,
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_NDJSON_VALUE
            }
    )
    Flux<DistrictEngListResponse.DistrictEngList> readDistricts(
            final ServerWebExchange exchange,
            @Parameter(description = DESCRIPTION_STATE_NAME, example = EXAMPLE_STATE_NAME)
            @PathVariable(PATH_NAME_STATE_NAME) final String stateName,
            @Parameter(description = DESCRIPTION_CITY_NAME, example = EXAMPLE_CITY_NAME)
            @PathVariable(PATH_NAME_CITY_NAME) final String cityName) {
        return districtPublisher(stateName, cityName, v -> true, c -> true);
    }

    @Operation(
            operationId = "readEngDistrict",
            summary = "Reads a district.",
            description = "Reads the district of specified name in specified city."
    )
    @ApiResponse(responseCode = "200", description = DESCRIPTION_OK_SINGLE)
    @ApiResponse(responseCode = "404", description = DESCRIPTION_NOT_FOUND, content = @Content)
    @GetMapping(
            path = _RetrieveEngAddressServiceApiConstants.REQUEST_URI_DISTRICT,
            produces = {
                    MediaType.APPLICATION_JSON_VALUE
            }
    )
    Mono<DistrictEngListResponse.DistrictEngList> readDistrict(
            final ServerWebExchange exchange,
            @Parameter(description = DESCRIPTION_STATE_NAME, example = EXAMPLE_STATE_NAME)
            @PathVariable(PATH_NAME_STATE_NAME) final String stateName,
            @Parameter(description = DESCRIPTION_CITY_NAME, example = EXAMPLE_CITY_NAME)
            @PathVariable(name = PATH_NAME_CITY_NAME) final String cityName,
            @Parameter(description = DESCRIPTION_DISTRICT_NAME, example = EXAMPLE_DISTRICT_NAME)
            @PathVariable(name = PATH_NAME_DISTRICT_NAME) final String districtName) {
        final var upperName = districtName.toUpperCase(Locale.ROOT);
        final var matches = districtPublisher(
                stateName,
                cityName,
                v -> v.getDistrictEngFirstName() != null && upperName.startsWith(v.getDistrictEngFirstName()),
                v -> districtName.equals(v.getDistrictEngName())
        );
        return firstOrNotFound(exchange, matches);
    }

    // ------------------------------------ /.../states/{stateName}/cities/{cityName}/districts/{districtName}/addresses
    private Flux<LandAddressEngSearchList> districtAddressPublisher(
            final String stateName, final String cityName, final String districtName,
            final Predicate<? super LandAddressEngSearchList> filter) {
        return _Pagination.paginate(
                        p -> LandAddressEngSearchListRequest.of(
                                null, stateName, cityName, null, districtName, null, _Pagination.COUNT_PER_PAGE, p),
                        r -> service().exchange(r),
                        LandAddressEngSearchListResponse::getLandAddressEngSearchList
                )
                .filter(filter);
    }

    @Operation(
            operationId = "readEngDistrictAddresses",
            summary = "Reads all addresses in a district.",
            description = "Reads all (land-lot based) addresses in specified district."
    )
    @ApiResponse(responseCode = "200", description = DESCRIPTION_OK_MULTIPLE_UNDER_PARENT)
    @GetMapping(
            path = REQUEST_URI_DISTRICT_ADDRESSES,
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_NDJSON_VALUE
            }
    )
    Flux<LandAddressEngSearchList> readDistrictAddresses(
            final ServerWebExchange exchange,
            @Parameter(description = DESCRIPTION_STATE_NAME, example = EXAMPLE_STATE_NAME)
            @PathVariable(PATH_NAME_STATE_NAME) final String stateName,
            @Parameter(description = DESCRIPTION_CITY_NAME, example = EXAMPLE_CITY_NAME)
            @PathVariable(PATH_NAME_CITY_NAME) final String cityName,
            @Parameter(description = DESCRIPTION_DISTRICT_NAME, example = EXAMPLE_DISTRICT_NAME)
            @PathVariable(PATH_NAME_DISTRICT_NAME) final String districtName) {
        return districtAddressPublisher(
                stateName,
                cityName,
                districtName,
                v -> true
        );
    }

    // ----------------------------------------------------------------- /.../states/{stateName}/cities/{cityName}/roads
    private Flux<RoadEngListResponse.RoadEngList> roadPublisher(
            final String stateName, final String cityName,
            final Predicate<? super RoadEngFirstNameListResponse.RoadEngFirstNameList> filter1,
            final Predicate<? super RoadEngListResponse.RoadEngList> filter2) {
        return service().exchange(RoadEngFirstNameListRequest.of(null, stateName, cityName))
                .flatMapMany(r -> Flux.fromIterable(Objects.requireNonNullElse(r.getRoadEngFirstNameList(), List.of())))
                .filter(filter1)
                .map(e -> RoadEngListRequest.of(null, stateName, cityName, e.getRoadEngFirstName()))
                .flatMapSequential(r -> service().exchange(r), 5)
                .flatMap(r -> Flux.fromIterable(Objects.requireNonNullElse(r.getRoadEngList(), List.of())))
                .filter(filter2)
                ;
    }

    @Operation(
            operationId = "readEngRoads",
            summary = "Reads all roads.",
            description = "Reads all roads (도로명) in specified city."
    )
    @ApiResponse(responseCode = "200", description = DESCRIPTION_OK_MULTIPLE_UNDER_PARENT)
    @GetMapping(
            path = REQUEST_URI_ROADS,
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_NDJSON_VALUE
            }
    )
    Flux<RoadEngListResponse.RoadEngList> readRoads(
            final ServerWebExchange exchange,
            @Parameter(description = DESCRIPTION_STATE_NAME, example = EXAMPLE_STATE_NAME)
            @PathVariable(PATH_NAME_STATE_NAME) final String stateName,
            @Parameter(description = DESCRIPTION_CITY_NAME, example = EXAMPLE_CITY_NAME)
            @PathVariable(PATH_NAME_CITY_NAME) final String cityName) {
        return roadPublisher(stateName, cityName, v -> true, c -> true)
                ;
    }

    @Operation(
            operationId = "readEngRoad",
            summary = "Reads a road.",
            description = "Reads the road of specified name in specified city."
    )
    @ApiResponse(responseCode = "200", description = DESCRIPTION_OK_SINGLE)
    @ApiResponse(responseCode = "404", description = DESCRIPTION_NOT_FOUND, content = @Content)
    @GetMapping(
            path = REQUEST_URI_ROAD,
            produces = {
                    MediaType.APPLICATION_JSON_VALUE
            }
    )
    Mono<RoadEngListResponse.RoadEngList> readRoad(
            final ServerWebExchange exchange,
            @Parameter(description = DESCRIPTION_STATE_NAME, example = EXAMPLE_STATE_NAME)
            @PathVariable(PATH_NAME_STATE_NAME) final String stateName,
            @Parameter(description = DESCRIPTION_CITY_NAME, example = EXAMPLE_CITY_NAME)
            @PathVariable(name = PATH_NAME_CITY_NAME) final String cityName,
            @Parameter(description = DESCRIPTION_ROAD_NAME, example = EXAMPLE_ROAD_NAME)
            @PathVariable(name = PATH_NAME_ROAD_NAME) final String roadName) {
        final var upperName = roadName.toUpperCase(Locale.ROOT);
        final var matches = roadPublisher(
                stateName,
                cityName,
                v -> v.getRoadEngFirstName() != null && upperName.startsWith(v.getRoadEngFirstName()),
                c -> roadName.equals(c.getRoadEngName())
        );
        return firstOrNotFound(exchange, matches);
    }

    // -------------------------------------------- /.../states/{stateName}/cities/{cityName}/roads/{roadName}/addresses
    private Flux<RoadAddressEngSearchListResponse.RoadAddressEngSearchList> roadAddressPublisher(
            final String stateName, final String cityName, final String roadName,
            final Predicate<? super RoadAddressEngSearchListResponse.RoadAddressEngSearchList> filter) {
        return _Pagination.paginate(
                        p -> RoadAddressEngSearchListRequest.of(
                                null, stateName, cityName, null, roadName, null,
                                new PageInfo(_Pagination.COUNT_PER_PAGE, p)),
                        r -> service().exchange(r),
                        RoadAddressEngSearchListResponse::getRoadAddressEngSearchList
                )
                .filter(filter);
    }

    @Operation(
            operationId = "readEngRoadAddresses",
            summary = "Reads all addresses on a road.",
            description = "Reads all (road-name based) addresses on specified road."
    )
    @ApiResponse(responseCode = "200", description = DESCRIPTION_OK_MULTIPLE_UNDER_PARENT)
    @GetMapping(
            path = REQUEST_URI_ROAD_ADDRESSES,
            produces = {
                    MediaType.APPLICATION_JSON_VALUE,
                    MediaType.APPLICATION_NDJSON_VALUE
            }
    )
    Flux<RoadAddressEngSearchListResponse.RoadAddressEngSearchList> readRoadAddresses(
            final ServerWebExchange exchange,
            @Parameter(description = DESCRIPTION_STATE_NAME, example = EXAMPLE_STATE_NAME)
            @PathVariable(PATH_NAME_STATE_NAME) final String stateName,
            @Parameter(description = DESCRIPTION_CITY_NAME, example = EXAMPLE_CITY_NAME)
            @PathVariable(PATH_NAME_CITY_NAME) final String cityName,
            @Parameter(description = DESCRIPTION_ROAD_NAME, example = EXAMPLE_ROAD_NAME)
            @PathVariable(PATH_NAME_ROAD_NAME) final String roadName) {
        return roadAddressPublisher(stateName, cityName, roadName, v -> true);
    }
}
