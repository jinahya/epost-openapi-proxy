package com.github.jinahya.epost.openapi.proxy.context;

import org.junit.jupiter.api.Test;
import org.springframework.boot.context.properties.bind.BindException;
import org.springframework.boot.context.properties.bind.Binder;
import org.springframework.boot.context.properties.source.MapConfigurationPropertySource;

import java.net.URI;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class EpostOpenapiProxyPropertiesTest {

    private static EpostOpenapiProxyProperties bind(final Map<String, String> map) {
        return new Binder(new MapConfigurationPropertySource(map))
                .bindOrCreate(EpostOpenapiProxyProperties.PREFIX, EpostOpenapiProxyProperties.class);
    }

    @Test
    void bind_defaultUpstreamBaseUri_whenOnlyServiceKeySet() {
        final var properties = bind(Map.of("epost.openapi.proxy.service-key", "key"));
        assertThat(properties.serviceKey()).isEqualTo("key");
        assertThat(properties.upstream().baseUri()).isEqualTo(URI.create("http://openapi.epost.go.kr"));
    }

    @Test
    void bind_overriddenUpstreamBaseUri() {
        final var properties = bind(Map.of(
                "epost.openapi.proxy.service-key", "key",
                "epost.openapi.proxy.upstream.base-uri", "http://localhost:8081"
        ));
        assertThat(properties.upstream().baseUri()).isEqualTo(URI.create("http://localhost:8081"));
    }

    @Test
    void bind_fails_whenServiceKeyMissing() {
        assertThatThrownBy(() -> bind(Map.of()))
                .isInstanceOf(BindException.class)
                .hasRootCauseInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void toString_masksServiceKey() {
        final var properties = bind(Map.of("epost.openapi.proxy.service-key", "secret"));
        assertThat(properties.toString()).doesNotContain("secret");
    }
}
