package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_lot_number_adress_area_cd_service;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedResponseType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractResponseElementType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;

import java.io.Serial;
import java.util.List;

/**
 * A response of {@code getDetailListAreaCd}; {@code <DetailListResponse>}.
 */
@Setter
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class DetailListAreaCdResponse
        extends AbstractPairedResponseType<DetailListAreaCdResponse, DetailListAreaCdRequest> {

    @Serial
    private static final long serialVersionUID = -4030864587232368311L;

    // -----------------------------------------------------------------------------------------------------------------
    static final String ROOT_NAME = "DetailListResponse";

    // -----------------------------------------------------------------------------------------------------------------
    private static final String NAME_DETAIL_LIST_AREA_CD = "detailListAreaCd";

    /**
     * An element of {@code <detailListAreaCd>}.
     */
    @Setter
    @Getter
    @ToString(callSuper = true)
    @EqualsAndHashCode(callSuper = true)
    public static class DetailListAreaCdItem
            extends AbstractResponseElementType<DetailListAreaCdItem, DetailListAreaCdResponse> {

        @Serial
        private static final long serialVersionUID = 2116790968494496205L;

        @JsonProperty
        private Integer no; // 번호

        @Pattern(regexp = "\\d{5}")
        @NotNull
        @JsonProperty
        private String zipNo; // 5자리 우편번호

        @NotBlank
        @JsonProperty
        private String adres; // 지번주소
    }

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS
    public DetailListAreaCdResponse() {
        super(DetailListAreaCdRequest.class);
    }

    // --------------------------------------------------------------------------------------------------- super.wrapped
    @JsonProperty(ROOT_NAME)
    @Override
    public DetailListAreaCdResponse getWrapped() {
        return super.getWrapped();
    }

    // -----------------------------------------------------------------------------------------------------------------
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    @JsonProperty(NAME_DETAIL_LIST_AREA_CD)
    @JacksonXmlElementWrapper(useWrapping = false) // repeated elements, not wrapped
    private List<@Valid @NotNull DetailListAreaCdItem> detailListAreaCd;
}
