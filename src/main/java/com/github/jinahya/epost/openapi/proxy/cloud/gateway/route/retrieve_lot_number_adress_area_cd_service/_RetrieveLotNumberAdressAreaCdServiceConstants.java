package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_lot_number_adress_area_cd_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route._RouteConstants;

/**
 * Constants for <a href="https://www.data.go.kr/data/15000268/openapi.do">지번주소조회 서비스</a>.
 */
public final class _RetrieveLotNumberAdressAreaCdServiceConstants {

    public static final String SERVICE_NAME = "retrieveLotNumberAdressAreaCdService";

    public static final String OPERATION_GET_DETAIL_LIST_AREA_CD = "getDetailListAreaCd";

    public static final String REQUEST_URI_GET_DETAIL_LIST_AREA_CD =
            _RouteConstants.REQUEST_URI_POSTAL + '/' + SERVICE_NAME + '/' + SERVICE_NAME
                    + '/' + OPERATION_GET_DETAIL_LIST_AREA_CD;

    public static final String OPERATION_GET_COMPLEX_LIST_AREA_CD = "getComplexListAreaCd";

    public static final String REQUEST_URI_GET_COMPLEX_LIST_AREA_CD =
            _RouteConstants.REQUEST_URI_POSTAL + '/' + SERVICE_NAME + '/' + SERVICE_NAME
                    + '/' + OPERATION_GET_COMPLEX_LIST_AREA_CD;

    public static final String OPERATION_GET_LOT_NUMBER_LIST_AREA_CD = "getLotNumberListAreaCd";

    public static final String REQUEST_URI_GET_LOT_NUMBER_LIST_AREA_CD =
            _RouteConstants.REQUEST_URI_POSTAL + '/' + SERVICE_NAME + '/' + SERVICE_NAME
                    + '/' + OPERATION_GET_LOT_NUMBER_LIST_AREA_CD;

    public static final String OPERATION_GET_BOROD_CITY_LIST = "getBorodCityList";

    public static final String REQUEST_URI_GET_BOROD_CITY_LIST =
            _RouteConstants.REQUEST_URI_POSTAL + '/' + SERVICE_NAME + '/' + SERVICE_NAME
                    + '/' + OPERATION_GET_BOROD_CITY_LIST;

    public static final String OPERATION_GET_SI_GUN_GU_LIST = "getSiGunGuList";

    public static final String REQUEST_URI_GET_SI_GUN_GU_LIST =
            _RouteConstants.REQUEST_URI_POSTAL + '/' + SERVICE_NAME + '/' + SERVICE_NAME
                    + '/' + OPERATION_GET_SI_GUN_GU_LIST;

    public static final String OPERATION_GET_EUP_MYUN_DONG_LIST = "getEupMyunDongList";

    public static final String REQUEST_URI_GET_EUP_MYUN_DONG_LIST =
            _RouteConstants.REQUEST_URI_POSTAL + '/' + SERVICE_NAME + '/' + SERVICE_NAME
                    + '/' + OPERATION_GET_EUP_MYUN_DONG_LIST;

    public static final String PARAM_AREA_NM = "areaNm";

    public static final String PARAM_BRTC_CD = "brtcCd";

    public static final String PARAM_EMD_CD = "emdCd";

    public static final String PARAM_SEARCH_SE = "searchSe";

    public static final String PARAM_SIGNGU_CD = "signguCd";

    public static final String PARAM_SRCHWRD = "srchwrd";

    private _RetrieveLotNumberAdressAreaCdServiceConstants() {
        throw new AssertionError("instantiation is not allowed");
    }
}
