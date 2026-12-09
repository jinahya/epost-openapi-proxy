package com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_service.NewAddressListAreaCdRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_service.NewAddressListAreaCdResponse;
import com.github.jinahya.epost.openapi.proxy.web.bind._ApiController;
import com.github.jinahya.epost.openapi.proxy.web.bind._Pagination;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.constraints.NotBlank;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;

import java.util.List;

import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service._RetrieveNewAdressAreaCdServiceApiConstants.REQUEST_PARAM_SEARCH_SE;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service._RetrieveNewAdressAreaCdServiceApiConstants.REQUEST_PARAM_SRCHWRD;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service._RetrieveNewAdressAreaCdServiceApiConstants.REQUEST_URI_SEARCH;

@Tag(
        name = _RetrieveNewAdressAreaCdServiceApiConstants.TAG,
        description = """
                Searches for (Korean) addresses, with postal codes, by a keyword of a kind.
                Backed by the `retrieveNewAdressAreaCdService` upstream service."""
)
@RestController
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Slf4j
class RetrieveNewAdressAreaCdServiceApiController
        extends _ApiController<RetrieveNewAdressAreaCdServiceApiService> {

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS

    // -----------------------------------------------------------------------------------------------------------------
    private Iterable<Link> links(final NewAddressListAreaCdResponse.NewAddressListAreaCd content) {
        return List.of(
        );
    }

    private EntityModel<NewAddressListAreaCdResponse.NewAddressListAreaCd> model(
            final NewAddressListAreaCdResponse.NewAddressListAreaCd content) {
        return EntityModel.of(content, links(content));
    }

    // -----------------------------------------------------------------------------------------------------------------
    @Operation(
            operationId = "searchNewAddressListAreaCd",
            summary = "Searches addresses by a kind of keyword.",
            description = """
                    Searches addresses, with postal codes, by a keyword of specified kind (`road` by default). All \
                    pages of the upstream are followed."""
    )
    @ApiResponse(
            responseCode = "200",
            description = """
                    Matching addresses, of all pages; streamed, one per line, with `application/x-ndjson`, or as a \
                    JSON array with `application/hal+json` (or `application/json`)."""
    )
    @ApiResponse(
            responseCode = "400",
            description = "Unknown `searchSe`, or missing (or blank) `srchwrd`.",
            content = @Content
    )
    @GetMapping(
            path = REQUEST_URI_SEARCH,
            produces = {
                    MediaType.APPLICATION_NDJSON_VALUE,
                    MediaTypes.HAL_JSON_VALUE,
                    MediaType.APPLICATION_JSON_VALUE
            }
    )
    Flux<EntityModel<NewAddressListAreaCdResponse.NewAddressListAreaCd>> search(
            final ServerWebExchange exchange,
            @Parameter(
                    description = """
                            The kind of the keyword; `road` for 도로명 (default), `dong` for 동(읍/면)명, \
                            `post` for 우편번호."""
            )
            @RequestParam(
                    value = REQUEST_PARAM_SEARCH_SE,
                    defaultValue = NewAddressListAreaCdRequest.SEARCH_SE_ROAD
            )
            final NewAddressListAreaCdRequest.SearchSe searchSe,
            @Parameter(
                    description = """
                            The keyword to search; must not be blank. With `road`, a road name and a building number \
                            (e.g. `세종로 17`); with `dong`, a 동 name and a lot number (e.g. `세종로 81-3`); with \
                            `post`, a postal code (e.g. `12621`).""",
                    example = "세종로 17"
            )
            @RequestParam(REQUEST_PARAM_SRCHWRD) @NotBlank final String srchwrd) {
        return _Pagination.paginate(
                        p -> NewAddressListAreaCdRequest.of(null, searchSe, srchwrd, _Pagination.COUNT_PER_PAGE, p),
                        r -> service().exchange(r),
                        NewAddressListAreaCdResponse::getNewAddressListAreaCdList
                )
                .map(this::model);
    }
}
