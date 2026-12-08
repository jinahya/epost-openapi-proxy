package com.github.jinahya.epost.openapi.proxy.web.bind;

/**
 * Names of caches used by the {@code /api} services; one cache per service.
 * <p>
 * Caching is opt-in: it is active only when the downstream application enables Spring's caching (e.g.
 * {@code @EnableCaching} on its application class) and is configured with standard {@code spring.cache.*} properties.
 * Downstream may refer to these names, e.g. in {@code spring.cache.cache-names} or a {@code CacheManagerCustomizer}.
 */
public final class ApiCacheNames {

    /**
     * The name of the {@code CacheManager} bean the {@code /api} services use; {@value}, which is the name of the one
     * Spring Boot auto-configures. Named explicitly since other {@code CacheManager}s may exist, e.g. the
     * {@code gatewayCacheManager} of Spring Cloud Gateway's local response cache. A downstream-defined
     * {@code CacheManager} should use this name.
     */
    public static final String CACHE_MANAGER = "cacheManager";

    /**
     * The common prefix of all cache names; {@value}.
     */
    public static final String PREFIX = "epost-openapi-proxy.";

    /**
     * The cache name for {@code download_area_code_service}; {@value}.
     */
    public static final String DOWNLOAD_AREA_CODE_SERVICE = PREFIX + "download_area_code_service";

    /**
     * The cache name for {@code retrieve_eng_address_service}; {@value}.
     */
    public static final String RETRIEVE_ENG_ADDRESS_SERVICE = PREFIX + "retrieve_eng_address_service";

    /**
     * The cache name for {@code retrieve_new_adress_area_cd_search_all_service}; {@value}.
     */
    public static final String RETRIEVE_NEW_ADRESS_AREA_CD_SEARCH_ALL_SERVICE =
            PREFIX + "retrieve_new_adress_area_cd_search_all_service";

    /**
     * The cache name for {@code retrieve_new_adress_area_cd_service}; {@value}.
     */
    public static final String RETRIEVE_NEW_ADRESS_AREA_CD_SERVICE = PREFIX + "retrieve_new_adress_area_cd_service";

    private ApiCacheNames() {
        throw new AssertionError("instantiation is not allowed");
    }
}
