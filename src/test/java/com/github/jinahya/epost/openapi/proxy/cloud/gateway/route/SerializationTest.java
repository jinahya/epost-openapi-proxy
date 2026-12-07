package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_eng_address_service.RoadAddressEngSearchListRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_lot_number_adress_area_cd_service.DetailListAreaCdResponse;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_lot_number_adress_area_cd_service.LotNumberListAreaCdRequest;
import org.junit.jupiter.api.Test;
import org.springframework.web.util.UriComponentsBuilder;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.Serializable;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Verifies that requests and responses survive Java serialization.
 */
class SerializationTest {

    @SuppressWarnings({"unchecked"})
    private static <T extends Serializable> T roundTrip(final T object) throws IOException, ClassNotFoundException {
        final var baos = new ByteArrayOutputStream();
        try (var output = new ObjectOutputStream(baos)) {
            output.writeObject(object);
        }
        try (var input = new ObjectInputStream(new ByteArrayInputStream(baos.toByteArray()))) {
            return (T) input.readObject();
        }
    }

    @Test
    void request__configurersRestored() throws Exception {
        final var request = LotNumberListAreaCdRequest.of("key", "서울", "종로구", "가회동", 10, 2);
        final var copy = roundTrip(request);
        assertThat(copy).isEqualTo(request);
        // the class-specific URI configurer is restored
        assertThat(copy.buildUri(UriComponentsBuilder.newInstance()))
                .isEqualTo(request.buildUri(UriComponentsBuilder.newInstance()));
    }

    @Test
    void request__paginated() throws Exception {
        final var request = RoadAddressEngSearchListRequest.of(
                null, "Seoul", "Jongno-gu", null, "Sejong-daero", null, new PageInfo(32, 1));
        final var copy = roundTrip(request.forNextPage());
        assertThat(copy.getCurrentPage()).isEqualTo(2);
        assertThat(copy.buildUri(UriComponentsBuilder.newInstance()).getQuery()).contains("currentPage=2");
    }

    @Test
    void response__unknownElementsDropped() throws Exception {
        final DetailListAreaCdResponse response;
        try (var resource = DetailListAreaCdResponse.class.getResourceAsStream(
                "getDetailListAreaCd_response0.xml")) {
            response = AbstractTypeUtils.unmarshalNoNamespacedInstance(DetailListAreaCdResponse.class, resource);
        }
        // a DOM element, which is not serializable
        final var document = DocumentBuilderFactory.newInstance().newDocumentBuilder().newDocument();
        response.getUnknownElements().add(document.createElement("unknown"));
        assertThat(response.getUnknownElements()).singleElement()
                .satisfies(e -> assertThat(e.getTagName()).isEqualTo("unknown"));
        final var copy = roundTrip(response);
        assertThat(copy).isEqualTo(response); // unknownElements is not part of equality
        assertThat(copy.getUnknownElements()).isEmpty();
        assertThat(copy.getDetailListAreaCd()).isEqualTo(response.getDetailListAreaCd());
    }

    /**
     * An unexpected element lands in {@code unknownElements}, as a DOM element.
     */
    @Test
    void unmarshal__unknownElement() throws Exception {
        final var xml = """
                <DetailListResponse>
                  <cmmMsgHeader><successYN>Y</successYN><returnCode>00</returnCode></cmmMsgHeader>
                  <somethingNew>value</somethingNew>
                </DetailListResponse>
                """;
        final var response = AbstractTypeUtils.unmarshalNoNamespacedInstance(
                DetailListAreaCdResponse.class,
                new ByteArrayInputStream(xml.getBytes(java.nio.charset.StandardCharsets.UTF_8)));
        assertThat(response.getUnknownElements()).singleElement()
                .satisfies(e -> assertThat(e.getTagName()).isEqualTo("somethingNew"));
    }
}
