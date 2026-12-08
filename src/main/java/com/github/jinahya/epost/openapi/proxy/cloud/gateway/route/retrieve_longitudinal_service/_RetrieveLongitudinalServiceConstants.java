package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_longitudinal_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route._RouteConstants;

/**
 * Constants for <a href="https://www.data.go.kr/data/15000390/openapi.do">국내우편물 종적 조회 서비스</a>.
 */
public final class _RetrieveLongitudinalServiceConstants {

    public static final String SERVICE_NAME = "retrieveLongitudinalService";

    public static final String OPERATION_GET_LONGITUDINAL_DOMESTIC_LIST = "getLongitudinalDomesticList";

    public static final String REQUEST_URI_GET_LONGITUDINAL_DOMESTIC_LIST =
            _RouteConstants.REQUEST_URI_TRACE + '/' + SERVICE_NAME + '/' + SERVICE_NAME
                    + '/' + OPERATION_GET_LONGITUDINAL_DOMESTIC_LIST;

    /**
     * 등기번호 (13 digits).
     */
    public static final String PARAM_RGIST = "rgist";

    private _RetrieveLongitudinalServiceConstants() {
        throw new AssertionError("instantiation is not allowed");
    }
}
