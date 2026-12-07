package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_lot_number_adress_area_cd_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedRequestType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.PaginatedRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route._RouteConstants;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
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
 * A request for {@code getDetailListAreaCd}.
 */
@Setter
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class DetailListAreaCdRequest
        extends AbstractPairedRequestType<DetailListAreaCdRequest, DetailListAreaCdResponse>
        implements PaginatedRequest<DetailListAreaCdRequest> {

    @Serial
    private static final long serialVersionUID = -1528154451258177121L;

    // ------------------------------------------------------------------------------------------ STATIC_FACTORY_METHODS
    public static DetailListAreaCdRequest of(@Nullable final String serviceKey, final String searchSe,
                                             final String srchwrd, final Integer countPerPage,
                                             final Integer currentPage) {
        final var instance = of(DetailListAreaCdRequest::new, serviceKey);
        instance.setSearchSe(searchSe);
        instance.setSrchwrd(srchwrd);
        instance.setCountPerPage(countPerPage);
        instance.setCurrentPage(currentPage);
        return instance;
    }

    // -----------------------------------------------------------------------------------------------------------------
    private static final BiConsumer<? super DetailListAreaCdRequest, ? super UriBuilder> URI_BUILDER = (s, b) -> {
        b.path(_RetrieveLotNumberAdressAreaCdServiceConstants.REQUEST_URI_GET_DETAIL_LIST_AREA_CD)
                .queryParam(_RetrieveLotNumberAdressAreaCdServiceConstants.PARAM_SEARCH_SE, s.getSearchSe())
                .queryParam(_RetrieveLotNumberAdressAreaCdServiceConstants.PARAM_SRCHWRD, s.getSrchwrd())
                .queryParam(_RouteConstants.REQUEST_PARAM_COUNT_PER_PAGE, s.getCountPerPage())
                .queryParam(_RouteConstants.REQUEST_PARAM_CURRENT_PAGE, s.getCurrentPage());
    };

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS
    public DetailListAreaCdRequest() {
        super(DetailListAreaCdResponse.class);
        setUriConfigurer(URI_BUILDER, true);
    }

    // -----------------------------------------------------------------------------------------------------------------
    @Pattern(regexp = "dong|post|sido")
    @NotBlank
    private String searchSe; // 검색구분; dong: 동(읍/면)명/아파트/건물명, post: 우편번호, sido: 시/군/구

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
