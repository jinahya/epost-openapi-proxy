package com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_search_all_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_search_all_service.NewAddressListAreaCdSearchAllResponse;
import com.github.jinahya.epost.openapi.proxy.web.bind._Pagination;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_search_all_service.NewAddressListAreaCdSearchAllRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_search_all_service.NewAddressListAreaCdSearchAllResponse.NewAddressListAreaCdSearchAll;
import com.github.jinahya.epost.openapi.proxy.web.bind._ApiController;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.hateoas.EntityModel;
import org.springframework.hateoas.Link;
import org.springframework.hateoas.MediaTypes;
import org.springframework.http.MediaType;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Objects;
import java.util.List;

import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_search_all_service._RetrieveNewAdressAreCdSearchAllServiceApiConstants.REQUEST_PARAM_SRCHWRD;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_search_all_service._RetrieveNewAdressAreCdSearchAllServiceApiConstants.REQUEST_URI_SEARCH;

@Tag(name = _RetrieveNewAdressAreCdSearchAllServiceApiConstants.TAG)
@Validated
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

    @GetMapping(
            path = REQUEST_URI_SEARCH,
            produces = {
                    MediaType.APPLICATION_NDJSON_VALUE,
                    MediaTypes.HAL_JSON_VALUE
            }
    )
    Flux<EntityModel<NewAddressListAreaCdSearchAll>> search(
            final ServerWebExchange exchange,
            @RequestParam(REQUEST_PARAM_SRCHWRD) final String srchwrd) {
        return _Pagination.paginate(
                        p -> NewAddressListAreaCdSearchAllRequest.of(null, srchwrd, _Pagination.COUNT_PER_PAGE, p),
                        r -> service().exchange(r),
                        NewAddressListAreaCdSearchAllResponse::getNewAddressListAreaCdSearchAll
                )
                .map(this::model);
    }
}
