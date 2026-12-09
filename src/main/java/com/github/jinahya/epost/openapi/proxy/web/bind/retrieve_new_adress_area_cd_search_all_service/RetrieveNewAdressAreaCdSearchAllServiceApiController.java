package com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_search_all_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_search_all_service.NewAddressListAreaCdSearchAllRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_search_all_service.NewAddressListAreaCdSearchAllResponse;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_search_all_service.NewAddressListAreaCdSearchAllResponse.NewAddressListAreaCdSearchAll;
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

import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_search_all_service._RetrieveNewAdressAreCdSearchAllServiceApiConstants.REQUEST_PARAM_SRCHWRD;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_search_all_service._RetrieveNewAdressAreCdSearchAllServiceApiConstants.REQUEST_URI_SEARCH;

@Tag(
        name = _RetrieveNewAdressAreCdSearchAllServiceApiConstants.TAG,
        description = """
                Searches for (Korean) addresses, with postal codes, by a keyword.
                Backed by the `retrieveNewAdressAreaCdSearchAllService` upstream service."""
)
@RestController
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Slf4j
class RetrieveNewAdressAreaCdSearchAllServiceApiController
        extends _ApiController<RetrieveNewAdressAreaCdSearchAllServiceApiService> {

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS

    private Iterable<Link> links(final NewAddressListAreaCdSearchAll content) {
        return List.of(
        );
    }

    private EntityModel<NewAddressListAreaCdSearchAll> model(final NewAddressListAreaCdSearchAll content) {
        return EntityModel.of(content, links(content));
    }

    @Operation(
            operationId = "searchNewAddressListAreaCdSearchAll",
            summary = "Searches addresses.",
            description = """
                    Searches addresses, with postal codes, by a keyword; road names, building names, land-lot \
                    addresses, and so on. All pages of the upstream are followed."""
    )
    @ApiResponse(
            responseCode = "200",
            description = """
                    Matching addresses, of all pages; streamed, one per line, with `application/x-ndjson`, or as a \
                    JSON array with `application/hal+json` (or `application/json`)."""
    )
    @ApiResponse(responseCode = "400", description = "Missing, or blank, `srchwrd`.", content = @Content)
    @GetMapping(
            path = REQUEST_URI_SEARCH,
            produces = {
                    MediaType.APPLICATION_NDJSON_VALUE,
                    MediaTypes.HAL_JSON_VALUE,
                    MediaType.APPLICATION_JSON_VALUE
            }
    )
    Flux<EntityModel<NewAddressListAreaCdSearchAll>> search(
            final ServerWebExchange exchange,
            @Parameter(description = "The keyword to search; must not be blank.", example = "세종로 17")
            @RequestParam(REQUEST_PARAM_SRCHWRD) @NotBlank final String srchwrd) {
        return _Pagination.paginate(
                        p -> NewAddressListAreaCdSearchAllRequest.of(null, srchwrd, _Pagination.COUNT_PER_PAGE, p),
                        r -> service().exchange(r),
                        NewAddressListAreaCdSearchAllResponse::getNewAddressListAreaCdSearchAll
                )
                .map(this::model);
    }
}
