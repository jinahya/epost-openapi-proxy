package com.github.jinahya.epost.openapi.proxy.context;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route._RouteConstants;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.boot.context.properties.bind.DefaultValue;

import java.net.URI;
import java.util.Objects;

/**
 * Application properties of this application module, bound from {@value #PREFIX}.
 * <p>
 * The downstream application sets these in its own application properties.
 *
 * @param serviceKey the (URL-decoded) service key issued by the public data portal; required.
 * @param upstream   settings of the upstream.
 */
@ConfigurationProperties(EpostOpenapiProxyProperties.PREFIX)
public record EpostOpenapiProxyProperties(String serviceKey, @DefaultValue Upstream upstream) {

    /**
     * The prefix of properties; {@value}.
     */
    public static final String PREFIX = "epost.openapi.proxy";

    /**
     * Settings of the upstream.
     *
     * @param baseUri the base URI of the upstream. Note that the upstream serves plain HTTP only.
     */
    public record Upstream(@DefaultValue(_RouteConstants.BASE_URL_PRODUCTION) URI baseUri) {

        public Upstream {
            Objects.requireNonNull(baseUri, "baseUri is null");
        }
    }

    /**
     * Creates a new instance.
     *
     * @throws IllegalArgumentException if {@code serviceKey} is {@code null} or blank.
     */
    public EpostOpenapiProxyProperties {
        if (serviceKey == null || serviceKey.isBlank()) {
            throw new IllegalArgumentException(PREFIX + ".service-key is required");
        }
        Objects.requireNonNull(upstream, "upstream is null");
    }

    /**
     * Returns a string representation of this record, with the {@code serviceKey} masked.
     *
     * @return a string representation of this record.
     */
    @Override
    public String toString() {
        return getClass().getSimpleName() + "[serviceKey=***, upstream=" + upstream + ']';
    }
}
