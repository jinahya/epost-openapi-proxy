package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_lot_number_adress_area_cd_service;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedResponseType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractResponseElementType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.xml.bind.annotation.XmlAccessType;
import jakarta.xml.bind.annotation.XmlAccessorType;
import jakarta.xml.bind.annotation.XmlElement;
import jakarta.xml.bind.annotation.XmlRootElement;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;

import java.io.Serial;
import java.util.List;

/**
 * A response of {@code getBorodCityList}; {@code <BorodCityResponse>}.
 */
@XmlRootElement(name = BorodCityListResponse.ROOT_NAME)
@XmlAccessorType(XmlAccessType.FIELD)
@Setter
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BorodCityListResponse
        extends AbstractPairedResponseType<BorodCityListResponse, BorodCityListRequest> {

    @Serial
    private static final long serialVersionUID = 3623601441932447612L;

    // -----------------------------------------------------------------------------------------------------------------
    static final String ROOT_NAME = "BorodCityResponse";

    // -----------------------------------------------------------------------------------------------------------------
    private static final String NAME_BOROD_CITY = "borodCity";

    /**
     * An element of {@code <borodCity>}.
     */
    @XmlAccessorType(XmlAccessType.FIELD)
    @Setter
    @Getter
    @ToString(callSuper = true)
    @EqualsAndHashCode(callSuper = true)
    public static class BorodCity
            extends AbstractResponseElementType<BorodCity, BorodCityListResponse> {

        @Serial
        private static final long serialVersionUID = 1251026485200709548L;

        @NotBlank
        @JsonProperty
        @XmlElement
        private String brtcCd; // 광역시/도 코드 (영문); e.g. seoul

        @NotBlank
        @JsonProperty
        @XmlElement
        private String brtcNm; // 광역시/도 명; e.g. 서울
    }

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS
    public BorodCityListResponse() {
        super(BorodCityListRequest.class);
    }

    // --------------------------------------------------------------------------------------------------- super.wrapped
    @JsonProperty(ROOT_NAME)
    @Override
    public BorodCityListResponse getWrapped() {
        return super.getWrapped();
    }

    // -----------------------------------------------------------------------------------------------------------------
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    @JsonProperty(NAME_BOROD_CITY)
    @XmlElement(name = NAME_BOROD_CITY)
    private List<@Valid @NotNull BorodCity> borodCity;
}
