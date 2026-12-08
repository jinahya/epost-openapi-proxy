package com.github.jinahya.epost.openapi.proxy.web.bind;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.CmmMsgHeader;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_search_all_service.NewAddressListAreaCdSearchAllRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.retrieve_new_adress_area_cd_search_all_service.NewAddressListAreaCdSearchAllResponse;
import org.junit.jupiter.api.Test;
import reactor.core.publisher.Mono;
import reactor.test.StepVerifier;

import java.util.ArrayList;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

class PaginationTest {

    @Test
    void usesReportedTotalPagesAndCreatesFreshRequestsForEachSubscription() {
        final var requests = new ArrayList<NewAddressListAreaCdSearchAllRequest>();
        final var items = _Pagination.paginate(
                page -> NewAddressListAreaCdSearchAllRequest.of(null, "Seoul", 32, page),
                request -> {
                    requests.add(request);
                    final var header = new CmmMsgHeader();
                    header.setCurrentPage(request.getCurrentPage());
                    header.setTotalPage(3);
                    header.setTotalCount(6);
                    return Mono.just(new NewAddressListAreaCdSearchAllResponse().cmmMsgHeader(header));
                },
                response -> List.of(response.getCmmMsgHeader().getCurrentPage()));

        assertThat(requests).isEmpty();
        StepVerifier.create(items).expectNext(1, 2, 3).verifyComplete();
        StepVerifier.create(items).expectNext(1, 2, 3).verifyComplete();
        assertThat(requests.getFirst()).isNotSameAs(requests.get(3));
    }

    @Test
    void derivesPagesFromReportedPageSizeWhenTotalPagesIsAbsent() {
        final var header = new CmmMsgHeader();
        header.setTotalCount(23);
        header.setCountPerPage(10);

        assertThat(_Pagination.pages(header, 32)).isEqualTo(3);
    }
}
