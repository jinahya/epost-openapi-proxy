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
 * A response of {@code getEupMyunDongList}; {@code <EupMyunDongListResponse>}.
 */
@XmlRootElement(name = EupMyunDongListResponse.ROOT_NAME)
@XmlAccessorType(XmlAccessType.FIELD)
@Setter
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class EupMyunDongListResponse
        extends AbstractPairedResponseType<EupMyunDongListResponse, EupMyunDongListRequest> {

    @Serial
    private static final long serialVersionUID = -1785765807045692777L;

    // -----------------------------------------------------------------------------------------------------------------
    static final String ROOT_NAME = "EupMyunDongListResponse";

    // -----------------------------------------------------------------------------------------------------------------
    private static final String NAME_EUP_MYUN_DONG_LIST = "eupMyunDongList";

    /**
     * An element of {@code <eupMyunDongList>}.
     */
    @XmlAccessorType(XmlAccessType.FIELD)
    @Setter
    @Getter
    @ToString(callSuper = true)
    @EqualsAndHashCode(callSuper = true)
    public static class EupMyunDongListItem
            extends AbstractResponseElementType<EupMyunDongListItem, EupMyunDongListResponse> {

        @Serial
        private static final long serialVersionUID = -1150530789114461315L;

        @NotBlank
        @JsonProperty
        @XmlElement
        private String emdCd; // 읍/면/동 코드; e.g. 가회동
    }

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS
    public EupMyunDongListResponse() {
        super(EupMyunDongListRequest.class);
    }

    // --------------------------------------------------------------------------------------------------- super.wrapped
    @JsonProperty(ROOT_NAME)
    @Override
    public EupMyunDongListResponse getWrapped() {
        return super.getWrapped();
    }

    // -----------------------------------------------------------------------------------------------------------------
    @JsonFormat(with = JsonFormat.Feature.ACCEPT_SINGLE_VALUE_AS_ARRAY)
    @JsonProperty(NAME_EUP_MYUN_DONG_LIST)
    @XmlElement(name = NAME_EUP_MYUN_DONG_LIST)
    private List<@Valid @NotNull EupMyunDongListItem> eupMyunDongList;
}
