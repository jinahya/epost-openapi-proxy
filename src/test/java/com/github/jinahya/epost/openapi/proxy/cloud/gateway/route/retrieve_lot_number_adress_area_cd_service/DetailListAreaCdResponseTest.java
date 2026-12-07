package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_lot_number_adress_area_cd_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedResponseTypeTest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractResponseElementTypeTest;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class DetailListAreaCdResponseTest
        extends AbstractPairedResponseTypeTest<DetailListAreaCdResponse, DetailListAreaCdRequest> {

    @Nested
    class DetailListAreaCdItemTest
            extends
            AbstractResponseElementTypeTest<DetailListAreaCdResponse.DetailListAreaCdItem, DetailListAreaCdResponse> {

        DetailListAreaCdItemTest() {
            super(DetailListAreaCdResponse.DetailListAreaCdItem.class);
        }
    }

    DetailListAreaCdResponseTest() {
        super(DetailListAreaCdResponse.class);
    }

    /**
     * Verifies a response recorded from the live API.
     */
    @Test
    void __xml() throws Throwable {
        final var unmarshalled = unmarshalNoNamespacedInstanceFromResource("getDetailListAreaCd_response0.xml");
        verifyValid(unmarshalled);
        assertThat(unmarshalled.getCmmMsgHeader().isSucceeded()).isTrue();
        assertThat(unmarshalled.getDetailListAreaCd()).isNotEmpty();
    }
}
