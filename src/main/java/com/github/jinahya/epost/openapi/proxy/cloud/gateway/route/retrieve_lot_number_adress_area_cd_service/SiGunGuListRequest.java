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
 * A request for {@code getSiGunGuList}.
 */
@Setter
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class SiGunGuListRequest
        extends AbstractPairedRequestType<SiGunGuListRequest, SiGunGuListResponse> {

    @Serial
    private static final long serialVersionUID = -1742788638017726872L;

    // ------------------------------------------------------------------------------------------ STATIC_FACTORY_METHODS
    public static SiGunGuListRequest of(@Nullable final String serviceKey, final String brtcCd) {
        final var instance = of(SiGunGuListRequest::new, serviceKey);
        instance.setBrtcCd(brtcCd);
        return instance;
    }

    // -----------------------------------------------------------------------------------------------------------------
    private static final BiConsumer<? super SiGunGuListRequest, ? super UriBuilder> URI_BUILDER = (s, b) -> {
        b.path(_RetrieveLotNumberAdressAreaCdServiceConstants.REQUEST_URI_GET_SI_GUN_GU_LIST)
                .queryParam(_RetrieveLotNumberAdressAreaCdServiceConstants.PARAM_BRTC_CD, s.getBrtcCd());
    };

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS
    public SiGunGuListRequest() {
        super(SiGunGuListResponse.class);
        setUriConfigurer(URI_BUILDER, true);
    }

    // -----------------------------------------------------------------------------------------------------------------
    @NotBlank
    private String brtcCd; // 광역시/도 코드; e.g. 서울, 경기
}
