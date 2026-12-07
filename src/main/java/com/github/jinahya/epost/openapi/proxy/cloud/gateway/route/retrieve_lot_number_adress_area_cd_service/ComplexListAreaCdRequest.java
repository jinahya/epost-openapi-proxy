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
 * A request for {@code getComplexListAreaCd}.
 */
@Setter
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class ComplexListAreaCdRequest
        extends AbstractPairedRequestType<ComplexListAreaCdRequest, ComplexListAreaCdResponse>
        implements PaginatedRequest<ComplexListAreaCdRequest> {

    @Serial
    private static final long serialVersionUID = -2449692191426077987L;

    // ------------------------------------------------------------------------------------------ STATIC_FACTORY_METHODS
    public static ComplexListAreaCdRequest of(@Nullable final String serviceKey, final String areaNm,
                                              final String searchSe, final String srchwrd, final Integer countPerPage,
                                              final Integer currentPage) {
        final var instance = of(ComplexListAreaCdRequest::new, serviceKey);
        instance.setAreaNm(areaNm);
        instance.setSearchSe(searchSe);
        instance.setSrchwrd(srchwrd);
        instance.setCountPerPage(countPerPage);
        instance.setCurrentPage(currentPage);
        return instance;
    }

    // -----------------------------------------------------------------------------------------------------------------
    private static final BiConsumer<? super ComplexListAreaCdRequest, ? super UriBuilder> URI_BUILDER = (s, b) -> {
        b.path(_RetrieveLotNumberAdressAreaCdServiceConstants.REQUEST_URI_GET_COMPLEX_LIST_AREA_CD)
                .queryParam(_RetrieveLotNumberAdressAreaCdServiceConstants.PARAM_AREA_NM, s.getAreaNm())
                .queryParam(_RetrieveLotNumberAdressAreaCdServiceConstants.PARAM_SEARCH_SE, s.getSearchSe())
                .queryParam(_RetrieveLotNumberAdressAreaCdServiceConstants.PARAM_SRCHWRD, s.getSrchwrd())
                .queryParam(_RouteConstants.REQUEST_PARAM_COUNT_PER_PAGE, s.getCountPerPage())
                .queryParam(_RouteConstants.REQUEST_PARAM_CURRENT_PAGE, s.getCurrentPage());
    };

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS
    public ComplexListAreaCdRequest() {
        super(ComplexListAreaCdResponse.class);
        setUriConfigurer(URI_BUILDER, true);
    }

    // -----------------------------------------------------------------------------------------------------------------
    @NotBlank
    private String areaNm; // 동(읍/면)명/아파트/건물명

    @NotBlank
    private String searchSe; // 검색조합; e.g. and

    @NotBlank
    private String srchwrd; // 검색어

    // -----------------------------------------------------------------------------------------------------------------
    @Positive
    @NotNull
    private Integer countPerPage; // 페이지당 출력 개수

    @Positive
    @NotNull
    private Integer currentPage; // 출력될 페이지 번호
}
