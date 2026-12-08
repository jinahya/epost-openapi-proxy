package com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_search_all_service;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.ApplicationContext;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.context.junit.jupiter.SpringJUnitConfig;
import org.springframework.test.web.reactive.server.WebTestClient;
import org.springframework.web.reactive.config.DelegatingWebFluxConfiguration;

import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_search_all_service._RetrieveNewAdressAreCdSearchAllServiceApiConstants.REQUEST_PARAM_SRCHWRD;
import static com.github.jinahya.epost.openapi.proxy.web.bind.retrieve_new_adress_area_cd_search_all_service._RetrieveNewAdressAreCdSearchAllServiceApiConstants.REQUEST_URI_SEARCH;
import static org.mockito.Mockito.verifyNoInteractions;

@SpringJUnitConfig({DelegatingWebFluxConfiguration.class, RetrieveNewAdressAreaCdSearchAllServiceApiController.class})
class RetrieveNewAdressAreaCdSearchAllServiceApiControllerTest {

    @Autowired
    private ApplicationContext context;

    @MockitoBean
    private RetrieveNewAdressAreaCdSearchAllServiceApiService service;

    @Test
    void rejectsBlankSearchTermsBeforeCallingTheService() {
        WebTestClient.bindToApplicationContext(context)
                .build()
                .get()
                .uri(builder -> builder.path(REQUEST_URI_SEARCH)
                        .queryParam(REQUEST_PARAM_SRCHWRD, "  ")
                        .build())
                .exchange()
                .expectStatus().isBadRequest();
        verifyNoInteractions(service);
    }
}
