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
 * A response of {@code getLotNumberListAreaCd}; {@code <LotNumberListResponse>}.
 */
@Setter
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class LotNumberListAreaCdResponse
        extends AbstractPairedResponseType<LotNumberListAreaCdResponse, LotNumberListAreaCdRequest> {

    @Serial
    private static final long serialVersionUID = -3384852067848040963L;

    // -----------------------------------------------------------------------------------------------------------------
    static final String ROOT_NAME = "LotNumberListResponse";

    // -----------------------------------------------------------------------------------------------------------------
    private static final String NAME_LOT_NUMBER_LIST_AREA_CD = "lotNumberListAreaCd";

    /**
     * An element of {@code <lotNumberListAreaCd>}.
     */
    @Setter
    @Getter
    @ToString(callSuper = true)
    @EqualsAndHashCode(callSuper = true)
    public static class LotNumberListAreaCdItem
            extends AbstractResponseElementType<LotNumberListAreaCdItem, LotNumberListAreaCdResponse> {

        @Serial
        private static final long serialVersionUID = 4197925839432638514L;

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
    public LotNumberListAreaCdResponse() {
        super(LotNumberListAreaCdRequest.class);
    }

    // --------------------------------------------------------------------------------------------------- super.wrapped
    @JsonProperty(ROOT_NAME)
    @Override
    public LotNumberListAreaCdResponse getWrapped() {
        return super.getWrapped();
    }

    // -----------------------------------------------------------------------------------------------------------------
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    @JsonProperty(NAME_LOT_NUMBER_LIST_AREA_CD)
    @JacksonXmlElementWrapper(useWrapping = false) // repeated elements, not wrapped
    private List<@Valid @NotNull LotNumberListAreaCdItem> lotNumberListAreaCd;
}
