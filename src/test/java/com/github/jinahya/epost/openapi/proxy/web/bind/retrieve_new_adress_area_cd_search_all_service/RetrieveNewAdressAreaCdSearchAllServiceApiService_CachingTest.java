package com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_search_all_service;

import com.github.benmanes.caffeine.cache.Caffeine;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedRequestType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedResponseType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_search_all_service.NewAddressListAreaCdSearchAllRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_search_all_service.NewAddressListAreaCdSearchAllResponse;
import com.github.jinahya.epost.openapi.proxy.web.bind.ApiCacheNames;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.autoconfigure.AutoConfigurations;
import org.springframework.boot.autoconfigure.AutoConfigureAfter;
import org.springframework.boot.cache.autoconfigure.CacheAutoConfiguration;
import org.springframework.boot.cache.autoconfigure.CacheManagerCustomizer;
import org.springframework.boot.test.context.runner.ApplicationContextRunner;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cache.caffeine.CaffeineCache;
import org.springframework.cache.caffeine.CaffeineCacheManager;
import org.springframework.context.annotation.Bean;
import reactor.core.publisher.Mono;

import java.time.Duration;
import java.util.concurrent.atomic.AtomicInteger;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies the opt-in caching of {@link RetrieveNewAdressAreaCdSearchAllServiceApiService}, with standard
 * {@code spring.cache.*} properties and Caffeine.
 */
class RetrieveNewAdressAreaCdSearchAllServiceApiService_CachingTest {

    /**
     * A service whose upstream exchange is replaced with a counter.
     */
    static class CountingService
            extends RetrieveNewAdressAreaCdSearchAllServiceApiService {

        private final AtomicInteger upstreamCalls = new AtomicInteger();

        /**
         * Returns the counter; accessed via a method since the bean may be a (CGLIB) proxy.
         */
        AtomicInteger upstreamCalls() {
            return upstreamCalls;
        }

        @Override
        @SuppressWarnings({"unchecked", "java:S119"})
        protected <REQUEST extends AbstractPairedRequestType<REQUEST, RESPONSE>,
                RESPONSE extends AbstractPairedResponseType<RESPONSE, REQUEST>>
        Mono<RESPONSE> exchangeResponse(final REQUEST requestInstance) {
            return Mono.defer(() -> {
                upstreamCalls.incrementAndGet();
                if ("error".equals(((NewAddressListAreaCdSearchAllRequest) requestInstance).getSrchwrd())) {
                    return Mono.error(new IllegalStateException("upstream failure"));
                }
                return Mono.just((RESPONSE) new NewAddressListAreaCdSearchAllResponse());
            });
        }
    }

    // the configuration classes below are intentionally not @Configuration, so that the sample application's component
    // scan (com.github.jinahya.epost.openapi.proxy) doesn't pick them up

    static class ServiceConfiguration {

        @Bean
        CountingService service() {
            return new CountingService();
        }
    }

    @EnableCaching
    static class CachingEnabled {

    }

    private static NewAddressListAreaCdSearchAllRequest request(final String srchwrd) {
        return NewAddressListAreaCdSearchAllRequest.of(null, srchwrd, 10, 1);
    }

    private final ApplicationContextRunner runner = new ApplicationContextRunner()
            .withConfiguration(AutoConfigurations.of(CacheAutoConfiguration.class))
            .withUserConfiguration(ServiceConfiguration.class)
            .withPropertyValues(
                    "spring.cache.type=caffeine",
                    "spring.cache.caffeine.cache-mode=async"
            );

    @Test
    void cached_whenCachingEnabled() {
        runner.withUserConfiguration(CachingEnabled.class).run(context -> {
            final var service = context.getBean(RetrieveNewAdressAreaCdSearchAllServiceApiService.class);
            final var counter = context.getBean(CountingService.class).upstreamCalls();
            final var first = service.exchange(request("세종로 17")).block();
            final var second = service.exchange(request("세종로 17")).block();
            assertThat(second).isSameAs(first);
            assertThat(counter).hasValue(1);
            service.exchange(request("other")).block();
            assertThat(counter).hasValue(2);
            final var cacheManager = context.getBean(ApiCacheNames.CACHE_MANAGER, CacheManager.class);
            assertThat(cacheManager).isInstanceOf(CaffeineCacheManager.class);
            assertThat(cacheManager.getCacheNames()).contains(
                    ApiCacheNames.RETRIEVE_NEW_ADRESS_AREA_CD_SEARCH_ALL_SERVICE);
        });
    }

    /**
     * Another {@code CacheManager}, like Spring Cloud Gateway's {@code gatewayCacheManager}, registered after Spring
     * Boot's (which backs off when a {@code CacheManager} already exists).
     */
    @AutoConfigureAfter(CacheAutoConfiguration.class)
    static class AnotherCacheManager {

        @Bean
        CacheManager anotherCacheManager() {
            return new CaffeineCacheManager();
        }
    }

    /**
     * Declares the default {@code CacheManager}, as the downstream application should when multiple exist.
     */
    static class DefaultCacheManagerDeclared {

        @Bean
        CachingConfigurer cachingConfigurer(
                @Qualifier(ApiCacheNames.CACHE_MANAGER) final ObjectProvider<CacheManager> cacheManager) {
            return new CachingConfigurer() {
                @Override
                public CacheManager cacheManager() {
                    return cacheManager.getObject();
                }
            };
        }
    }

    @Test
    void fails_whenAnotherCacheManagerExists_withoutDefaultDeclared() {
        runner.withConfiguration(AutoConfigurations.of(AnotherCacheManager.class))
                .withUserConfiguration(CachingEnabled.class)
                .run(context -> assertThat(context).hasFailed());
    }

    @Test
    void cached_whenAnotherCacheManagerExists_withDefaultDeclared() {
        runner.withConfiguration(AutoConfigurations.of(AnotherCacheManager.class))
                .withUserConfiguration(CachingEnabled.class, DefaultCacheManagerDeclared.class).run(context -> {
                    assertThat(context).hasNotFailed();
                    final var service = context.getBean(RetrieveNewAdressAreaCdSearchAllServiceApiService.class);
                    final var counter = context.getBean(CountingService.class).upstreamCalls();
                    service.exchange(request("세종로 17")).block();
                    service.exchange(request("세종로 17")).block();
                    assertThat(counter).hasValue(1);
                    assertThat(context.getBean(ApiCacheNames.CACHE_MANAGER, CacheManager.class).getCacheNames())
                            .contains(ApiCacheNames.RETRIEVE_NEW_ADRESS_AREA_CD_SEARCH_ALL_SERVICE);
                    assertThat(context.getBean("anotherCacheManager", CacheManager.class).getCacheNames()).isEmpty();
                });
    }

    /**
     * Per-cache configuration, as in the README.
     */
    static class PerCacheConfigured {

        @Bean
        CacheManagerCustomizer<CaffeineCacheManager> epostOpenapiProxyCaches() {
            return m -> m.registerCustomCache(
                    ApiCacheNames.RETRIEVE_NEW_ADRESS_AREA_CD_SEARCH_ALL_SERVICE,
                    Caffeine.newBuilder().maximumSize(1).expireAfterWrite(Duration.ofHours(24)).buildAsync()
            );
        }
    }

    @Test
    void cached_withPerCacheConfiguration() {
        runner.withUserConfiguration(CachingEnabled.class, PerCacheConfigured.class).run(context -> {
            final var service = context.getBean(RetrieveNewAdressAreaCdSearchAllServiceApiService.class);
            final var counter = context.getBean(CountingService.class).upstreamCalls();
            service.exchange(request("세종로 17")).block();
            service.exchange(request("세종로 17")).block();
            assertThat(counter).hasValue(1);
            final var cache = (CaffeineCache) context.getBean(ApiCacheNames.CACHE_MANAGER, CacheManager.class)
                    .getCache(ApiCacheNames.RETRIEVE_NEW_ADRESS_AREA_CD_SEARCH_ALL_SERVICE);
            assertThat(cache).isNotNull();
            assertThat(cache.getAsyncCache().synchronous().policy().eviction()).hasValueSatisfying(
                    e -> assertThat(e.getMaximum()).isEqualTo(1L));
        });
    }

    @Test
    void errorsNotCached_whenCachingEnabled() {
        runner.withUserConfiguration(CachingEnabled.class).run(context -> {
            final var service = context.getBean(RetrieveNewAdressAreaCdSearchAllServiceApiService.class);
            final var counter = context.getBean(CountingService.class).upstreamCalls();
            for (int i = 0; i < 2; i++) {
                assertThat(service.exchange(request("error")).onErrorComplete().block()).isNull();
            }
            assertThat(counter).hasValue(2);
        });
    }

    @Test
    void notCached_whenCachingNotEnabled() {
        runner.run(context -> {
            assertThat(context).doesNotHaveBean(CacheManager.class);
            final var service = context.getBean(RetrieveNewAdressAreaCdSearchAllServiceApiService.class);
            final var counter = context.getBean(CountingService.class).upstreamCalls();
            service.exchange(request("세종로 17")).block();
            service.exchange(request("세종로 17")).block();
            assertThat(counter).hasValue(2);
        });
    }

    @Test
    void notCached_whenCacheTypeNone() {
        runner.withUserConfiguration(CachingEnabled.class)
                .withPropertyValues("spring.cache.type=none")
                .run(context -> {
                    final var service = context.getBean(RetrieveNewAdressAreaCdSearchAllServiceApiService.class);
                    final var counter = context.getBean(CountingService.class).upstreamCalls();
                    service.exchange(request("세종로 17")).block();
                    service.exchange(request("세종로 17")).block();
                    assertThat(counter).hasValue(2);
                });
    }
}
