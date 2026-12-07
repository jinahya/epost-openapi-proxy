package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_lot_number_adress_area_cd_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedRequestType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.PaginatedRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route._RouteConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.jspecify.annotations.Nullable;
import org.springframework.web.util.UriBuilder;

import java.io.Serial;
import java.util.function.BiConsumer;

/**
 * A request for {@code getLotNumberListAreaCd}.
 */
@Setter
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class LotNumberListAreaCdRequest
        extends AbstractPairedRequestType<LotNumberListAreaCdRequest, LotNumberListAreaCdResponse>
        implements PaginatedRequest<LotNumberListAreaCdRequest> {

    @Serial
    private static final long serialVersionUID = 2622677874566000511L;

    // ------------------------------------------------------------------------------------------ STATIC_FACTORY_METHODS
    public static LotNumberListAreaCdRequest of(@Nullable final String serviceKey, final String brtcCd,
                                                final String signguCd, final String emdCd, final Integer countPerPage,
                                                final Integer currentPage) {
        final var instance = of(LotNumberListAreaCdRequest::new, serviceKey);
        instance.setBrtcCd(brtcCd);
        instance.setSignguCd(signguCd);
        instance.setEmdCd(emdCd);
        instance.setCountPerPage(countPerPage);
        instance.setCurrentPage(currentPage);
        return instance;
    }

    // -----------------------------------------------------------------------------------------------------------------
    private static final BiConsumer<? super LotNumberListAreaCdRequest, ? super UriBuilder> URI_BUILDER = (s, b) -> {
        b.path(_RetrieveLotNumberAdressAreaCdServiceConstants.REQUEST_URI_GET_LOT_NUMBER_LIST_AREA_CD)
                .queryParam(_RetrieveLotNumberAdressAreaCdServiceConstants.PARAM_BRTC_CD, s.getBrtcCd())
                .queryParam(_RetrieveLotNumberAdressAreaCdServiceConstants.PARAM_SIGNGU_CD, s.getSignguCd())
                .queryParam(_RetrieveLotNumberAdressAreaCdServiceConstants.PARAM_EMD_CD, s.getEmdCd())
                .queryParam(_RouteConstants.REQUEST_PARAM_COUNT_PER_PAGE, s.getCountPerPage())
                .queryParam(_RouteConstants.REQUEST_PARAM_CURRENT_PAGE, s.getCurrentPage());
    };

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS
    public LotNumberListAreaCdRequest() {
        super(LotNumberListAreaCdResponse.class);
        setUriConfigurer(URI_BUILDER, true);
    }

    // -----------------------------------------------------------------------------------------------------------------
    @NotBlank
    private String brtcCd; // 광역시/도 코드; e.g. 서울, 전남 (see getBorodCityList)

    @NotBlank
    private String signguCd; // 시/군/구 코드; e.g. 종로구 (see getSiGunGuList)

    @NotBlank
    private String emdCd; // 읍/면/동 코드; e.g. 가회동 (see getEupMyunDongList)

    // -----------------------------------------------------------------------------------------------------------------
    @Positive
    @NotNull
    private Integer countPerPage; // 페이지당 출력 개수

    @Positive
    @NotNull
    private Integer currentPage; // 출력될 페이지 번호
}
