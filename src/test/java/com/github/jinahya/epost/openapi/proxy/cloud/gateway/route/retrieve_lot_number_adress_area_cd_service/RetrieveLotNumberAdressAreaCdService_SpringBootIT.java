package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_lot_number_adress_area_cd_service;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route._RouteSpringBootIT;
import lombok.extern.slf4j.Slf4j;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Exercises all operations of {@code retrieveLotNumberAdressAreaCdService} through the gateway route.
 */
@DisplayName("/retrieveLotNumberAdressAreaCdService")
@Slf4j
class RetrieveLotNumberAdressAreaCdService_SpringBootIT
        extends _RouteSpringBootIT {

    @Test
    void getDetailListAreaCd() {
        final var response = exchange(DetailListAreaCdRequest.of(null, "dong", "주월동", 10, 1));
        assertValid(response);
        assertSucceeded(response);
        assertThat(response.getDetailListAreaCd()).isNotEmpty();
    }

    @Test
    void getComplexListAreaCd() {
        final var response = exchange(ComplexListAreaCdRequest.of(null, "주월동", "and", "우체국", 10, 1));
        assertValid(response);
        assertSucceeded(response);
        assertThat(response.getComplexListAreaCd()).isNotEmpty();
    }

    @Test
    void getLotNumberListAreaCd() {
        final var response = exchange(LotNumberListAreaCdRequest.of(null, "서울", "종로구", "가회동", 10, 1));
        assertValid(response);
        assertSucceeded(response);
        assertThat(response.getLotNumberListAreaCd()).isNotEmpty();
    }

    /**
     * Walks the region hierarchy: 광역시/도 → 시/군/구 → 읍/면/동.
     */
    @Test
    void getBorodCityList_getSiGunGuList_getEupMyunDongList() {
        final var cities = exchange(BorodCityListRequest.of(null));
        assertValid(cities);
        assertSucceeded(cities);
        assertThat(cities.getBorodCity()).isNotEmpty()
                .anySatisfy(c -> assertThat(c.getBrtcNm()).isEqualTo("서울"));
        // getSiGunGuList takes the Korean name (e.g. 서울), not the English code (e.g. seoul)
        final var siGunGus = exchange(SiGunGuListRequest.of(null, "서울"));
        assertValid(siGunGus);
        assertSucceeded(siGunGus);
        assertThat(siGunGus.getSiGunGuList()).isNotEmpty()
                .anySatisfy(s -> assertThat(s.getSignguCd()).isEqualTo("종로구"));
        final var eupMyunDongs = exchange(EupMyunDongListRequest.of(null, "서울", "종로구"));
        assertValid(eupMyunDongs);
        assertSucceeded(eupMyunDongs);
        assertThat(eupMyunDongs.getEupMyunDongList()).isNotEmpty();
    }
}
