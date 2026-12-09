package com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.CmmMsgHeader;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_service.NewAddressListAreaCdRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_service.NewAddressListAreaCdResponse;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.format.FormatterRegistry;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.config.DelegatingWebFluxConfiguration;
import org.springframework.web.reactive.config.WebFluxConfigurer;
import org.springframework.web.util.UriBuilder;
import reactor.core.publisher.Mono;

import java.net.URI;
import java.util.List;
import java.util.function.Function;

import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service._RetrieveNewAdressAreaCdServiceApiConstants.REQUEST_PARAM_SEARCH_SE;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service._RetrieveNewAdressAreaCdServiceApiConstants.REQUEST_PARAM_SRCHWRD;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_service._RetrieveNewAdressAreaCdServiceApiConstants.REQUEST_URI_SEARCH;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.atLeastOnce;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@SpringJUnitConfig({
        DelegatingWebFluxConfiguration.class,
        RetrieveNewAdressAreaCdServiceApiControllerTest.Converters.class,
        RetrieveNewAdressAreaCdServiceApiController.class
})
class RetrieveNewAdressAreaCdServiceApiControllerTest {

    /**
     * Registers the {@code searchSe} converter, as Spring Boot does for {@code Converter} beans.
     */
    @Configuration(proxyBeanMethods = false)
    static class Converters {

        @Bean
        StringToSearchSeConverter stringToSearchSeConverter() {
            return new StringToSearchSeConverter();
        }

        @Bean
        WebFluxConfigurer converterRegisterer(final StringToSearchSeConverter converter) {
            return new WebFluxConfigurer() {
                @Override
                public void addFormatters(final FormatterRegistry registry) {
                    registry.addConverter(converter);
                }
            };
        }
    }

    private static NewAddressListAreaCdResponse page(final int currentPage, final int totalPage,
                                                     final String... zipNos) {
        final var header = new CmmMsgHeader();
        header.setSuccessYN(CmmMsgHeader.SUCCESS_YN_Y);
        header.setReturnCode(CmmMsgHeader.RETURN_CODE_00);
        header.setCurrentPage(currentPage);
        header.setTotalPage(totalPage);
        final var response = new NewAddressListAreaCdResponse();
        response.setCmmMsgHeader(header);
        response.setNewAddressListAreaCdList(List.of(zipNos).stream().map(z -> {
            final var item = new NewAddressListAreaCdResponse.NewAddressListAreaCd();
            item.setZipNo(z);
            return item;
        }).toList());
        return response;
    }

    @Autowired
    private ApplicationContext context;

    @MockitoBean
    private RetrieveNewAdressAreaCdServiceApiService service;

    private WebTestClient.ResponseSpec search(final Function<UriBuilder, URI> uri) {
        return WebTestClient.bindToApplicationContext(context)
                .build()
                .get()
                .uri(uri)
                .accept(MediaType.APPLICATION_NDJSON)
                .exchange();
    }

    private void givenTwoPages() {
        when(service.exchange(any(NewAddressListAreaCdRequest.class))).thenAnswer(i -> {
            final NewAddressListAreaCdRequest request = i.getArgument(0);
            return Mono.just(request.getCurrentPage() == 1 ? page(1, 2, "12621", "12622") : page(2, 2, "12623"));
        });
    }

    private List<NewAddressListAreaCdRequest> requests() {
        final var captor = ArgumentCaptor.forClass(NewAddressListAreaCdRequest.class);
        verify(service, atLeastOnce()).exchange(captor.capture());
        return captor.getAllValues();
    }

    @Test
    void search_readsAllPages() {
        givenTwoPages();
        final var body = search(b -> b.path(REQUEST_URI_SEARCH)
                .queryParam(REQUEST_PARAM_SEARCH_SE, NewAddressListAreaCdRequest.SEARCH_SE_DONG)
                .queryParam(REQUEST_PARAM_SRCHWRD, "홍문동")
                .build())
                .expectStatus().isOk()
                .expectBody(String.class).returnResult().getResponseBody();
        assertThat(body).isNotNull();
        assertThat(body.lines().toList()).hasSize(3).satisfiesExactly(
                l -> assertThat(l).contains("\"12621\""),
                l -> assertThat(l).contains("\"12622\""),
                l -> assertThat(l).contains("\"12623\"")
        );
        assertThat(requests()).hasSize(2).allSatisfy(r -> {
            assertThat(r.getSearchSe()).isSameAs(NewAddressListAreaCdRequest.SearchSe.DONG);
            assertThat(r.getSrchwrd()).isEqualTo("홍문동");
        });
    }

    @Test
    void search_defaultsSearchSeToRoad_whenOmitted() {
        givenTwoPages();
        search(b -> b.path(REQUEST_URI_SEARCH).queryParam(REQUEST_PARAM_SRCHWRD, "세종로 17").build())
                .expectStatus().isOk()
                .expectBody(String.class).returnResult();
        assertThat(requests()).allSatisfy(r -> {
            assertThat(r.getSearchSe()).isSameAs(NewAddressListAreaCdRequest.SearchSe.ROAD);
            assertThat(r.getSrchwrd()).isEqualTo("세종로 17");
        });
    }

    @Test
    void search_rejectsUnknownSearchSe() {
        search(b -> b.path(REQUEST_URI_SEARCH)
                .queryParam(REQUEST_PARAM_SEARCH_SE, "unknown")
                .queryParam(REQUEST_PARAM_SRCHWRD, "세종로")
                .build())
                .expectStatus().isBadRequest();
        verifyNoInteractions(service);
    }

    @Test
    void search_rejectsBlankSrchwrd() {
        search(b -> b.path(REQUEST_URI_SEARCH).queryParam(REQUEST_PARAM_SRCHWRD, "  ").build())
                .expectStatus().isBadRequest();
        verifyNoInteractions(service);
    }

    @Test
    void search_rejectsMissingSrchwrd() {
        search(b -> b.path(REQUEST_URI_SEARCH).build())
                .expectStatus().isBadRequest();
        verifyNoInteractions(service);
    }
}
