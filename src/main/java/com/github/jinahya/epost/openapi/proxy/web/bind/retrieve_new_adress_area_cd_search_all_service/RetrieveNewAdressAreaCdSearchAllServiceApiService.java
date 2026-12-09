package com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_search_all_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_search_all_service.NewAddressListAreaCdSearchAllRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_search_all_service.NewAddressListAreaCdSearchAllResponse;
import com.github.jinahya.epost.openapi.proxy.web.bind.ApiCacheNames;
import com.github.jinahya.epost.openapi.proxy.web.bind._ApiService;
import jakarta.validation.Valid;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.validation.annotation.Validated;
import reactor.core.publisher.Mono;

@Validated
@CacheConfig(cacheManager = ApiCacheNames.CACHE_MANAGER,
             cacheNames = ApiCacheNames.RETRIEVE_NEW_ADRESS_AREA_CD_SEARCH_ALL_SERVICE)
@Service
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Slf4j
class RetrieveNewAdressAreaCdSearchAllServiceApiService
        extends _ApiService {

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS

    // -----------------------------------------------------------------------------------------------------------------
    @Cacheable
    Mono<NewAddressListAreaCdSearchAllResponse> exchange(@Valid final NewAddressListAreaCdSearchAllRequest request) {
        return exchangeResponse(request);
    }
}
