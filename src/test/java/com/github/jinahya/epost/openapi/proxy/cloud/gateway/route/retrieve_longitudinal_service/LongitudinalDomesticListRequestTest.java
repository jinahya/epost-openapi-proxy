package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_longitudinal_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedRequestTypeTest;
import nl.jqno.equalsverifier.api.SingleTypeEqualsVerifierApi;
import org.junit.jupiter.api.Test;
import org.springframework.web.util.UriComponentsBuilder;

import static org.assertj.core.api.Assertions.assertThat;

class LongitudinalDomesticListRequestTest
        extends AbstractPairedRequestTypeTest<LongitudinalDomesticListRequest, LongitudinalDomesticListResponse> {

    LongitudinalDomesticListRequestTest() {
        super(LongitudinalDomesticListRequest.class, LongitudinalDomesticListResponse.class);
    }

    // -----------------------------------------------------------------------------------------------------------------

    @Override
    protected SingleTypeEqualsVerifierApi<LongitudinalDomesticListRequest> __equals(
            final SingleTypeEqualsVerifierApi<LongitudinalDomesticListRequest> verifierApi) {
        return super.__equals(verifierApi);
    }

    @Test
    void buildUri__() {
        final var uri = LongitudinalDomesticListRequest.of(null, "4092007735160")
                .buildUri(UriComponentsBuilder.newInstance());
        assertThat(uri.getPath())
                .isEqualTo(_RetrieveLongitudinalServiceConstants.REQUEST_URI_GET_LONGITUDINAL_DOMESTIC_LIST);
        assertThat(uri.getQuery()).contains("rgist=4092007735160");
    }
}
