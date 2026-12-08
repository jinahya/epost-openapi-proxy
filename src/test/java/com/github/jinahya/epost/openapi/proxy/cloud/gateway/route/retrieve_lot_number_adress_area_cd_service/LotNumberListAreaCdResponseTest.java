package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_lot_number_adress_area_cd_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedResponseTypeTest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractResponseElementTypeTest;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class LotNumberListAreaCdResponseTest
        extends AbstractPairedResponseTypeTest<LotNumberListAreaCdResponse, LotNumberListAreaCdRequest> {

    @Nested
    class LotNumberListAreaCdItemTest
            extends
            AbstractResponseElementTypeTest<LotNumberListAreaCdResponse.LotNumberListAreaCdItem, LotNumberListAreaCdResponse> {

        LotNumberListAreaCdItemTest() {
            super(LotNumberListAreaCdResponse.LotNumberListAreaCdItem.class);
        }
    }

    LotNumberListAreaCdResponseTest() {
        super(LotNumberListAreaCdResponse.class);
    }

    /**
     * Verifies a response recorded from the live API.
     */
    @Test
    void __xml() throws Throwable {
        final var unmarshalled = unmarshalNoNamespacedInstanceFromResource("getLotNumberListAreaCd_response0.xml");
        verifyValid(unmarshalled);
        assertThat(unmarshalled.getCmmMsgHeader().isSucceeded()).isTrue();
        assertThat(unmarshalled.getLotNumberListAreaCd()).isNotEmpty();
    }
}
