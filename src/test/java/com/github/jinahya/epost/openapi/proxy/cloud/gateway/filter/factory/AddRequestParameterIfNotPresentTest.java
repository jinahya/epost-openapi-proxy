package com.github.jinahya.epost.openapi.proxy.cloud.gateway.filter.factory;

import org.junit.jupiter.api.Test;
import org.springframework.cloud.gateway.filter.factory.AbstractNameValueGatewayFilterFactory.NameValueConfig;
import org.springframework.http.HttpMethod;
import org.springframework.mock.http.server.reactive.MockServerHttpRequest;
import org.springframework.mock.web.server.MockServerWebExchange;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.net.URI;

import static org.assertj.core.api.Assertions.assertThat;

class AddRequestParameterIfNotPresentTest {

    @Test
    void preservesRawQueryWhileAppendingTheEncodedKey() {
        final var query = "term=%ED%95%9C%EA%B8%80&item=1&empty=&item=2";
        assertQuery(query, query + "&ServiceKey=key%2B%2F%3D");
    }

    @Test
    void preservesAnExistingKeyRegardlessOfCase() {
        assertQuery("servicekey=caller%2Bkey", "servicekey=caller%2Bkey");
    }

    private static void assertQuery(final String input, final String expected) {
        final var config = new NameValueConfig();
        config.setName("ServiceKey");
        config.setValue("key+/=");
        final var filter = new _AddRequestParameterIfNotPresentGatewayFilterFactory().apply(config);
        final var exchange = MockServerWebExchange.from(
                MockServerHttpRequest.method(HttpMethod.GET, URI.create("/postal/?" + input)));
        StepVerifier.create(filter.filter(exchange, forwarded -> {
            assertThat(forwarded.getRequest().getURI().getRawQuery()).isEqualTo(expected);
            return Mono.empty();
        })).verifyComplete();
    }
}
