package com.github.jinahya.epost.openapi.proxy.context;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.hateoas.mediatype.hal.HalConfiguration;
import org.springframework.http.MediaType;
import tools.jackson.databind.SerializationFeature;

@Configuration
class HateoasConfiguration {

    @Bean
    HalConfiguration halConfiguration() {
        return new HalConfiguration()
                .withMediaType(MediaType.APPLICATION_NDJSON)
                .withMapperBuilderCustomizer(b -> b
//                        .disable(SerializationFeature.INDENT_OUTPUT)
                                                     .disable(SerializationFeature.FAIL_ON_EMPTY_BEANS)
                );
    }
}
