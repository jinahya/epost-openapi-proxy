package com.mycompany;

import com.github.jinahya.epost.openapi.proxy.web.bind.ApiCacheNames;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.CacheManager;
import org.springframework.cache.annotation.CachingConfigurer;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.hateoas.config.EnableHypermediaSupport;
import org.springframework.hateoas.support.WebStack;

@EnableHypermediaSupport(
        type = {
                EnableHypermediaSupport.HypermediaType.HAL
        },
        stacks = {
                WebStack.WEBFLUX
        }
)
@ComponentScan(
        basePackageClasses = {
                com.mycompany.Application.class,
                com.github.jinahya.epost.openapi.proxy.NoOp.class
        }
)
@EnableCaching // opt-in caching; configured with spring.cache.*
@SpringBootApplication
public class Application {

    public static void main(final String... args) {
        SpringApplication.run(Application.class, args);
    }

    /**
     * Declares the default {@code CacheManager}; required with {@code @EnableCaching} when more than one exists, e.g.
     * along with Spring Cloud Gateway's {@code gatewayCacheManager} (local response cache).
     *
     * @param cacheManager the {@code CacheManager} Spring Boot auto-configures.
     * @return a caching configurer.
     */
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
