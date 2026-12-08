package com.github.jinahya.epost.openapi.proxy.context;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Configuration;

/**
 * Registers {@link EpostOpenapiProxyProperties}; picked up by the downstream application's component scan.
 */
@EnableConfigurationProperties(EpostOpenapiProxyProperties.class)
@Configuration(proxyBeanMethods = false)
class PropertiesConfiguration {

}
