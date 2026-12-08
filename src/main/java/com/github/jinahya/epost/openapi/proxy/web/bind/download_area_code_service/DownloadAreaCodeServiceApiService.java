package com.github.jinahya.epost.openapi.proxy.web.bind.download_area_code_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.download_area_code_service.AreaCodeInfoRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.download_area_code_service.AreaCodeInfoResponse;
import com.github.jinahya.epost.openapi.proxy.web.bind.ApiCacheNames;
import com.github.jinahya.epost.openapi.proxy.web.bind._ApiService;
import lombok.AccessLevel;
import lombok.NoArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheConfig;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Mono;

import java.util.Objects;

@CacheConfig(cacheManager = ApiCacheNames.CACHE_MANAGER, cacheNames = ApiCacheNames.DOWNLOAD_AREA_CODE_SERVICE)
@Service
@NoArgsConstructor(access = AccessLevel.PACKAGE)
@Slf4j
class DownloadAreaCodeServiceApiService
        extends _ApiService {

    @Cacheable
    Mono<AreaCodeInfoResponse> exchange(final AreaCodeInfoRequest requestInstance) {
        Objects.requireNonNull(requestInstance, "requestInstance is null");
        return exchangeResponse(requestInstance);
    }
}
