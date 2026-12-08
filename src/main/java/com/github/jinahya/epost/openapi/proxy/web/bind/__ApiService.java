package com.github.jinahya.epost.openapi.proxy.web.bind;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedRequestType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedResponseType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractRequestType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractResponseType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.web.server.reactive.context.ReactiveWebServerInitializedEvent;
import org.springframework.context.event.EventListener;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Objects;
import java.util.Optional;

@NoArgsConstructor(access = AccessLevel.PROTECTED)
@Slf4j
@SuppressWarnings({
        "java:S101" // Class names should comply with a naming convention
})
// https://github.com/spring-projects/spring-boot/issues/41862
abstract class __ApiService {

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS

    // -----------------------------------------------------------------------------------------------------------------

    /**
     * Captures the builder Spring Boot configures (codecs, observation, customizers); falls back to a plain builder
     * when none is available.
     */
    @Autowired
    void setWebClientBuilderProvider(final ObjectProvider<WebClient.Builder> webClientBuilderProvider) {
        this.webClientBuilderProvider = webClientBuilderProvider;
    }

    /**
     * Builds, once, the client for calling this application's own gateway routes, when the (main) web server starts.
     *
     * @param event the event.
     */
    @EventListener
    protected // required
    void onApplicationEvent(final ReactiveWebServerInitializedEvent event) {
        if (event.getApplicationContext().getServerNamespace() != null) {
            return; // e.g., the "management" server on a separate port
        }
        final var builder = Optional.ofNullable(webClientBuilderProvider)
                .map(p -> p.getIfAvailable(WebClient::builder))
                .orElseGet(WebClient::builder);
        // loopback; no (blocking) host name resolution, and works regardless of the host's LAN address
        webClient = builder.clone()
                .baseUrl("http://127.0.0.1:" + event.getWebServer().getPort())
                .build();
    }

    // ------------------------------------------------------------------------------------------------------- webClient
    private WebClient webClient() {
        final var client = webClient;
        if (client == null) {
            throw new IllegalStateException("the web server has not been initialized, yet");
        }
        return client;
    }

    /**
     * Exchanges a specified type of response for specified request.
     *
     * @param request      the request.
     * @param responseType the type of {@link RESPONSE}.
     * @param <RESPONSE>   response type parameter
     * @return a mono of {@link RESPONSE}.
     */
    @SuppressWarnings({
            "java:S119" // <RESPONSE ...>
    })
    protected <RESPONSE extends AbstractResponseType<RESPONSE>>
    Mono<RESPONSE> exchangeResponseFor(@Valid @NotNull final AbstractRequestType<?> request,
                                       @NotNull final Class<RESPONSE> responseType) {
        Objects.requireNonNull(request, "request is null");
        Objects.requireNonNull(responseType, "responseType is null");
        return request.exchange(webClient(), responseType);
    }

    @SuppressWarnings({
            "java:S119" // <REQUEST ...>
    })
    protected <
            REQUEST extends AbstractPairedRequestType<REQUEST, RESPONSE>,
            RESPONSE extends AbstractPairedResponseType<RESPONSE, REQUEST>>
    Mono<RESPONSE> exchangeResponse(@Valid @NotNull final REQUEST requestInstance) {
        Objects.requireNonNull(requestInstance, "requestInstance is null");
        return requestInstance.exchange(webClient());
    }

    // -----------------------------------------------------------------------------------------------------------------
    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private ObjectProvider<WebClient.Builder> webClientBuilderProvider;

    @Setter(AccessLevel.NONE)
    @Getter(AccessLevel.NONE)
    private volatile WebClient webClient;
}
