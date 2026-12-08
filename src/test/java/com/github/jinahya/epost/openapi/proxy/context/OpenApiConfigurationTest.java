package com.github.jinahya.epost.openapi.proxy.context;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.Paths;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import org.junit.jupiter.api.Test;
import org.springdoc.core.utils.Constants;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigurationTest {

    private static OpenAPI customize(final OpenAPI openApi) {
        new OpenApiConfiguration().epostOpenapiProxyOpenApiCustomizer().customise(openApi);
        return openApi;
    }

    private static OpenAPI withPaths(final OpenAPI openApi) {
        return openApi.paths(new Paths()
                                     .addPathItem("/api/some", new PathItem().get(new Operation()))
                                     .addPathItem("/other", new PathItem().get(new Operation())));
    }

    @Test
    void info_filled_whenDefault() {
        final var openApi = customize(
                new OpenAPI().info(new Info().title(Constants.DEFAULT_TITLE).version(Constants.DEFAULT_VERSION)));
        assertThat(openApi.getInfo().getTitle()).isEqualTo(OpenApiConfiguration.TITLE);
        assertThat(openApi.getInfo().getDescription()).isEqualTo(OpenApiConfiguration.DESCRIPTION);
    }

    @Test
    void info_kept_whenDefinedByDownstream() {
        final var info = new Info().title("mine").version("1");
        final var openApi = customize(new OpenAPI().info(info));
        assertThat(openApi.getInfo()).isSameAs(info);
        assertThat(info.getTitle()).isEqualTo("mine");
        assertThat(info.getDescription()).isNull();
    }

    @Test
    void badGateway_added_toApiOperationsOnly() {
        final var openApi = customize(withPaths(new OpenAPI()));
        assertThat(openApi.getPaths().get("/api/some").getGet().getResponses())
                .containsKey(OpenApiConfiguration.RESPONSE_CODE_BAD_GATEWAY);
        assertThat(openApi.getPaths().get("/other").getGet().getResponses()).isNull();
    }

    @Test
    void badGateway_kept_whenDeclared() {
        final var declared = new ApiResponse().description("declared");
        final var openApi = withPaths(new OpenAPI());
        openApi.getPaths().get("/api/some").getGet()
                .responses(new ApiResponses().addApiResponse(OpenApiConfiguration.RESPONSE_CODE_BAD_GATEWAY, declared));
        customize(openApi);
        assertThat(openApi.getPaths().get("/api/some").getGet().getResponses())
                .containsEntry(OpenApiConfiguration.RESPONSE_CODE_BAD_GATEWAY, declared);
    }
}
