package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_lot_number_adress_area_cd_service;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedResponseType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractResponseElementType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import tools.jackson.dataformat.xml.annotation.JacksonXmlElementWrapper;

import java.io.Serial;
import java.util.List;

/**
 * A response of {@code getSiGunGuList}; {@code <SiGunGuListResponse>}.
 */
@Setter
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class SiGunGuListResponse
        extends AbstractPairedResponseType<SiGunGuListResponse, SiGunGuListRequest> {

    @Serial
    private static final long serialVersionUID = -1398971320237101793L;

    // -----------------------------------------------------------------------------------------------------------------
    static final String ROOT_NAME = "SiGunGuListResponse";

    // -----------------------------------------------------------------------------------------------------------------
    private static final String NAME_SI_GUN_GU_LIST = "siGunGuList";

    /**
     * An element of {@code <siGunGuList>}.
     */
    @Setter
    @Getter
    @ToString(callSuper = true)
    @EqualsAndHashCode(callSuper = true)
    public static class SiGunGuListItem
            extends AbstractResponseElementType<SiGunGuListItem, SiGunGuListResponse> {

        @Serial
        private static final long serialVersionUID = -1437315650204838039L;

        @NotBlank
        @JsonProperty
        private String signguCd; // 시/군/구 코드; e.g. 종로구
    }

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS
    public SiGunGuListResponse() {
        super(SiGunGuListRequest.class);
    }

    // --------------------------------------------------------------------------------------------------- super.wrapped
    @JsonProperty(ROOT_NAME)
    @Override
    public SiGunGuListResponse getWrapped() {
        return super.getWrapped();
    }

    // -----------------------------------------------------------------------------------------------------------------
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    @JsonProperty(NAME_SI_GUN_GU_LIST)
    @JacksonXmlElementWrapper(useWrapping = false) // repeated elements, not wrapped
    private List<@Valid @NotNull SiGunGuListItem> siGunGuList;
}
