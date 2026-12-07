package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_lot_number_adress_area_cd_service;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonProperty;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedResponseType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractResponseElementType;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
 * A response of {@code getComplexListAreaCd}; {@code <ComplexListResponse>}.
 */
@XmlRootElement(name = ComplexListAreaCdResponse.ROOT_NAME)
@XmlAccessorType(XmlAccessType.FIELD)
@Setter
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class ComplexListAreaCdResponse
        extends AbstractPairedResponseType<ComplexListAreaCdResponse, ComplexListAreaCdRequest> {

    @Serial
    private static final long serialVersionUID = 3653741510424694377L;

    // -----------------------------------------------------------------------------------------------------------------
    static final String ROOT_NAME = "ComplexListResponse";

    // -----------------------------------------------------------------------------------------------------------------
    private static final String NAME_COMPLEX_LIST_AREA_CD = "complexListAreaCd";

    /**
     * An element of {@code <complexListAreaCd>}.
     */
    @XmlAccessorType(XmlAccessType.FIELD)
    @Setter
    @Getter
    @ToString(callSuper = true)
    @EqualsAndHashCode(callSuper = true)
    public static class ComplexListAreaCdItem
            extends AbstractResponseElementType<ComplexListAreaCdItem, ComplexListAreaCdResponse> {

        @Serial
        private static final long serialVersionUID = 265841556112834131L;

        @JsonProperty
        @XmlElement
        private Integer no; // 번호

        @Pattern(regexp = "\\d{5}")
        @NotNull
        @JsonProperty
        @XmlElement
        private String zipNo; // 5자리 우편번호

        @NotBlank
        @JsonProperty
        @XmlElement
        private String adres; // 지번주소
    }

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS
    public ComplexListAreaCdResponse() {
        super(ComplexListAreaCdRequest.class);
    }

    // --------------------------------------------------------------------------------------------------- super.wrapped
    @JsonProperty(ROOT_NAME)
    @Override
    public ComplexListAreaCdResponse getWrapped() {
        return super.getWrapped();
    }

    // -----------------------------------------------------------------------------------------------------------------
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    @JsonProperty(NAME_COMPLEX_LIST_AREA_CD)
    @XmlElement(name = NAME_COMPLEX_LIST_AREA_CD)
    private List<@Valid @NotNull ComplexListAreaCdItem> complexListAreaCd;
}
