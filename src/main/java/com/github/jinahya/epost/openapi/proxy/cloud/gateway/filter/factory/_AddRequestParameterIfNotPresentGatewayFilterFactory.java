package com.github.jinahya.epost.openapi.proxy.cloud.gateway.filter.factory;

import org.springframework.cloud.gateway.filter.GatewayFilter;
import org.springframework.cloud.gateway.filter.factory.AbstractNameValueGatewayFilterFactory;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Objects;

/**
 * Adds a request parameter, unless a parameter of the same name (case-insensitively) is already present; e.g.,
 * {@code _AddRequestParameterIfNotPresent=ServiceKey, ${epost.openapi.proxy.service-key}}.
 * <p>
 * Spring Cloud Gateway has {@code AddRequestParameter} (which, as of 5.x, no longer double-encodes;
 * <a href="https://github.com/spring-cloud/spring-cloud-gateway/issues/3466">#3466</a>) and
 * {@code AddRequestHeadersIfNotPresent}, but no <em>if-not-present</em> variant for parameters.
 * <p>
 * The incoming (already encoded) raw query is kept <em>as is</em>; only the configured parameter is appended, fully
 * encoded, so that, e.g., {@code +}, {@code /}, and {@code =} of a data.go.kr service key are sent as {@code %2B},
 * {@code %2F}, and {@code %3D}.
 *
 * @author Jin Kwon &lt;onacit_at_gmail.com&gt;
 */
@Component
class _AddRequestParameterIfNotPresentGatewayFilterFactory
        extends AbstractNameValueGatewayFilterFactory {

    @Override
    public GatewayFilter apply(final NameValueConfig config) {
        final var name = Objects.requireNonNull(config.getName(), "name is null");
        final var value = Objects.requireNonNull(config.getValue(), "value is null");
        final var param = URLEncoder.encode(name, StandardCharsets.UTF_8)
                + '='
                + URLEncoder.encode(value, StandardCharsets.UTF_8);
        return (exchange, chain) -> {
            final var request = exchange.getRequest();
            if (isPresent(request, name)) {
                return chain.filter(exchange);
            }
            final var uri = request.getURI();
            final var raw = uri.getRawQuery();
            final var delimiter = raw == null ? "?" : raw.isEmpty() ? "" : "&";
            final var uriText = uri.toString();
            final int end = uri.getRawFragment() == null ? uriText.length() : uriText.indexOf('#');
            final var newUri = URI.create(uriText.substring(0, end) + delimiter + param + uriText.substring(end));
            return chain.filter(exchange.mutate().request(request.mutate().uri(newUri).build()).build());
        };
    }

    /**
     * Checks whether a query parameter of specified name is present, case-insensitively; the upstream accepts both
     * {@code serviceKey} and {@code ServiceKey}.
     */
    private static boolean isPresent(final ServerHttpRequest request, final String name) {
        return request.getQueryParams().keySet().stream().anyMatch(name::equalsIgnoreCase);
    }
}
