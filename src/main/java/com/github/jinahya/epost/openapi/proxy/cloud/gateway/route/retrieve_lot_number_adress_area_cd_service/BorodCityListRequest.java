package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_lot_number_adress_area_cd_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractPairedRequestType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route._RouteConstants;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.Setter;
import lombok.ToString;
import org.jspecify.annotations.Nullable;
import org.springframework.web.util.UriBuilder;

import java.io.Serial;
import java.util.function.BiConsumer;

/**
 * A request for {@code getBorodCityList}.
 */
@Setter
@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
public class BorodCityListRequest
        extends AbstractPairedRequestType<BorodCityListRequest, BorodCityListResponse> {

    @Serial
    private static final long serialVersionUID = -2918769900754152312L;

    // ------------------------------------------------------------------------------------------ STATIC_FACTORY_METHODS
    public static BorodCityListRequest of(@Nullable final String serviceKey) {
        final var instance = of(BorodCityListRequest::new, serviceKey);
        return instance;
    }

    // -----------------------------------------------------------------------------------------------------------------
    private static final BiConsumer<? super BorodCityListRequest, ? super UriBuilder> URI_BUILDER = (s, b) -> {
        b.path(_RetrieveLotNumberAdressAreaCdServiceConstants.REQUEST_URI_GET_BOROD_CITY_LIST);
    };

    // ---------------------------------------------------------------------------------------------------- CONSTRUCTORS
    public BorodCityListRequest() {
        super(BorodCityListResponse.class);
        setUriConfigurer(URI_BUILDER, true);
    }
}
