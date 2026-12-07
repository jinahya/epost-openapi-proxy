package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_lot_number_adress_area_cd_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedRequestType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route._RouteConstants;
import jakarta.validation.constraints.NotBlank;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.jspecify.annotations.Nullable;
import org.springframework.web.util.UriBuilder;

import java.io.Serial;
import java.util.function.BiConsumer;

/**
 * A request for {@code getEupMyunDongList}.
 */
@Setter
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class EupMyunDongListRequest
        extends AbstractPairedRequestType<EupMyunDongListRequest, EupMyunDongListResponse> {

    @Serial
    private static final long serialVersionUID = -617893454243382733L;

    // ------------------------------------------------------------------------------------------ STATIC_FACTORY_METHODS
    public static EupMyunDongListRequest of(@Nullable final String serviceKey, final String brtcCd,
                                            final String signguCd) {
        final var instance = of(EupMyunDongListRequest::new, serviceKey);
        instance.setBrtcCd(brtcCd);
        instance.setSignguCd(signguCd);
        return instance;
    }

    // -----------------------------------------------------------------------------------------------------------------
    private static final BiConsumer<? super EupMyunDongListRequest, ? super UriBuilder> URI_BUILDER = (s, b) -> {
        b.path(_RetrieveLotNumberAdressAreaCdServiceConstants.REQUEST_URI_GET_EUP_MYUN_DONG_LIST)
                .queryParam(_RetrieveLotNumberAdressAreaCdServiceConstants.PARAM_BRTC_CD, s.getBrtcCd())
                .queryParam(_RetrieveLotNumberAdressAreaCdServiceConstants.PARAM_SIGNGU_CD, s.getSignguCd());
    };

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS
    public EupMyunDongListRequest() {
        super(EupMyunDongListResponse.class);
        setUriConfigurer(URI_BUILDER, true);
    }

    // -----------------------------------------------------------------------------------------------------------------
    @NotBlank
    private String brtcCd; // 광역시/도 코드; e.g. 서울

    @NotBlank
    private String signguCd; // 시/군/구 코드; e.g. 종로구
}
