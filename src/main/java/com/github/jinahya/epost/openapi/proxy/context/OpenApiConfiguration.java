package com.github.jinahya.epost.openapi.proxy.context;

import com.github.jinahya.epost.openapi.proxy.web.bind.__WebBindConstants;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.springdoc.core.customizers.GlobalOpenApiCustomizer;
import org.springdoc.core.utils.Constants;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.Objects;
import java.util.Optional;

/**
 * Contributes the parts of the OpenAPI document that are common to all {@code /api} operations.
 * <p>
 * The {@link Info info} is filled only when the downstream application doesn't define its own (e.g. with an
 * {@link OpenAPI} bean).
 */
@Configuration(proxyBeanMethods = false)
class OpenApiConfiguration {

    static final String TITLE = "epost-openapi-proxy";

    static final String DESCRIPTION = """
            A proxy for the OpenAPI services of [openapi.epost.go.kr](http://openapi.epost.go.kr).
            
            The `/api/**` operations are resource-oriented, plain JSON, views over the upstream services. Operations \
            that return multiple items return a JSON array with `application/json` (the default), or stream each item \
            as a line with `application/x-ndjson`.
            
            Failures of the upstream (including non-`00` `returnCode`s) are responded with `502 Bad Gateway`.""";

    static final String API_PATH_PREFIX = __WebBindConstants.REQUEST_URI_API + '/';

    static final String RESPONSE_CODE_BAD_GATEWAY = "502";

    static boolean isDefault(final Info info) {
        return info == null || info.getTitle() == null || Constants.DEFAULT_TITLE.equals(info.getTitle());
    }

    static void addIfAbsent(final ApiResponses responses, final String code, final String description) {
        if (!responses.containsKey(code)) {
            responses.addApiResponse(code, new ApiResponse().description(description));
        }
    }

    static void customize(final Operation operation) {
        final var responses = Optional.ofNullable(operation.getResponses()).orElseGet(() -> {
            final var r = new ApiResponses();
            operation.setResponses(r);
            return r;
        });
        addIfAbsent(responses, RESPONSE_CODE_BAD_GATEWAY,
                    "The upstream failed, or responded with a non-`00` `returnCode`.");
    }

    @Bean
    GlobalOpenApiCustomizer epostOpenapiProxyOpenApiCustomizer() {
        return openApi -> {
            if (isDefault(openApi.getInfo())) {
                final var version = Optional.ofNullable(OpenApiConfiguration.class.getPackage())
                        .map(Package::getImplementationVersion)
                        .orElse(Constants.DEFAULT_VERSION);
                openApi.setInfo(new Info().title(TITLE).description(DESCRIPTION).version(version));
            }
            Optional.ofNullable(openApi.getPaths()).ifPresent(paths -> paths.forEach((path, item) -> {
                if (!path.startsWith(API_PATH_PREFIX)) {
                    return;
                }
                item.readOperations().stream().filter(Objects::nonNull).forEach(OpenApiConfiguration::customize);
            }));
        };
    }
}
