package com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service;

import com.github.jinahya.epost.openapi.proxy.web.bind._Pagination;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_service.NewAddressListAreaCdRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_service.NewAddressListAreaCdResponse;
import com.github.jinahya.epost.openapi.proxy.web.bind._ApiController;
import io.swagger.v3.oas.annotations.Hidden;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.Objects;
import java.util.List;

import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service._RetrieveNewAdressAreaCdServiceApiConstants.PATH_SEGMENT_NAME_SEARCH_SE;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service._RetrieveNewAdressAreaCdServiceApiConstants.PATH_SEGMENT_NAME_SRCHWRD;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service._RetrieveNewAdressAreaCdServiceApiConstants.REQUEST_URI__SEARCH_SE__SRCHWRD;

@Hidden
@Tag(name = _RetrieveNewAdressAreaCdServiceApiConstants.TAG)
@Validated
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
    @GetMapping(
            path = REQUEST_URI__SEARCH_SE__SRCHWRD,
            produces = {
                    MediaType.APPLICATION_NDJSON_VALUE,
                    MediaTypes.HAL_JSON_VALUE
            }
    )
    Flux<EntityModel<NewAddressListAreaCdResponse.NewAddressListAreaCd>> search(
            final ServerWebExchange exchange,
            @PathVariable(PATH_SEGMENT_NAME_SEARCH_SE) final NewAddressListAreaCdRequest.SearchSe searchSe,
            @PathVariable(PATH_SEGMENT_NAME_SRCHWRD) final String srchwrd) {
        return _Pagination.paginate(
                        p -> NewAddressListAreaCdRequest.of(null, searchSe, srchwrd, _Pagination.COUNT_PER_PAGE, p),
                        r -> service().exchange(r),
                        NewAddressListAreaCdResponse::getNewAddressListAreaCdList
                )
                .map(this::model);
    }
}
