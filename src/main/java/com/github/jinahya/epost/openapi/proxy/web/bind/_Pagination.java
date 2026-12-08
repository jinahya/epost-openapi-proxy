package com.github.jinahya.epost.openapi.proxy.web.bind;

import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractRequestType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.AbstractResponseType;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.CmmMsgHeader;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.PaginatedRequest;
import com.github.jinahya.epost.openapi.proxy.cloud.gateway.route.UpstreamResponseException;
import lombok.extern.slf4j.Slf4j;
import org.jspecify.annotations.Nullable;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Objects;
import java.util.function.Function;
import java.util.function.IntFunction;

/**
 * Reads all pages of a paginated upstream operation.
 * <p>
 * The first page tells the number of pages ({@code totalPage}, or {@code totalCount / countPerPage}); the rest are
 * requested, in order, with a bounded concurrency, and never beyond {@link #MAX_PAGES}. Each page uses its own request
 * instance. An upstream "no results" ({@value #RETURN_CODE_NO_RESULTS}) answer yields an empty flux; any other failure
 * is propagated (instead of silently truncating the result).
 */
@Slf4j
public final class _Pagination {

    /**
     * The number of items requested per page.
     */
    public static final int COUNT_PER_PAGE = 32;

    /**
     * The maximum number of pages read for a single client request; bounds the upstream traffic (and the daily quota) a
     * single client request may consume.
     */
    public static final int MAX_PAGES = 100;

    /**
     * The number of pages requested concurrently.
     */
    public static final int CONCURRENCY = 4;

    /**
     * The upstream {@code returnCode} for "검색결과가 없습니다." (no results).
     */
    public static final String RETURN_CODE_NO_RESULTS = "03";

    /**
     * Reads all items of all pages.
     *
     * @param requestForPage a function returns a new request for a (1-based) page number.
     * @param exchange       a function exchanges a request for its response.
     * @param items          a function extracts items from a response; may return {@code null} for no items.
     * @param <REQUEST>      request type parameter
     * @param <RESPONSE>     response type parameter
     * @param <ITEM>         item type parameter
     * @return a flux of all items, in page order.
     */
    @SuppressWarnings({
            "java:S119" // <REQUEST ...>
    })
    public static <
            REQUEST extends AbstractRequestType<REQUEST> & PaginatedRequest<REQUEST>,
            RESPONSE extends AbstractResponseType<RESPONSE>,
            ITEM>
    Flux<ITEM> paginate(final IntFunction<? extends REQUEST> requestForPage,
                        final Function<? super REQUEST, ? extends Mono<RESPONSE>> exchange,
                        final Function<? super RESPONSE, ? extends @Nullable List<ITEM>> items) {
        Objects.requireNonNull(requestForPage, "requestForPage is null");
        Objects.requireNonNull(exchange, "exchange is null");
        Objects.requireNonNull(items, "items is null");
        final Function<RESPONSE, List<ITEM>> itemsOf = r -> Objects.requireNonNullElse(items.apply(r), List.of());
        return Flux.defer(() -> {
            final REQUEST first = requestForPage.apply(1);
            return exchange.apply(first)
                    .onErrorResume(
                            UpstreamResponseException.class,
                            e -> RETURN_CODE_NO_RESULTS.equals(e.getReturnCode()) ? Mono.empty() : Mono.error(e)
                    )
                    .flatMapMany(r -> {
                        final var pages = pages(r.getCmmMsgHeader(), first.getCountPerPage());
                        if (pages > MAX_PAGES) {
                            log.warn("truncating {} pages to {}; request: {}", pages, MAX_PAGES, first);
                        }
                        final var head = Flux.fromIterable(itemsOf.apply(r));
                        if (pages <= 1) {
                            return head;
                        }
                        return head.concatWith(
                                Flux.range(2, Math.min(pages, MAX_PAGES) - 1)
                                        .flatMapSequential(p -> exchange.apply(requestForPage.apply(p)), CONCURRENCY)
                                        .flatMapIterable(itemsOf)
                        );
                    });
        });
    }

    /**
     * Returns the number of pages specified by the first page's header.
     */
    static int pages(final @Nullable CmmMsgHeader header, final @Nullable Integer requestedCountPerPage) {
        if (header == null) {
            return 1;
        }
        final var totalPage = header.getTotalPage();
        if (totalPage != null && totalPage > 0) {
            return totalPage;
        }
        final var totalCount = header.getTotalCount();
        final var reportedCountPerPage = header.getCountPerPage();
        final var countPerPage = reportedCountPerPage != null && reportedCountPerPage > 0
                ? reportedCountPerPage : requestedCountPerPage;
        if (totalCount != null && countPerPage != null && countPerPage > 0) {
            return Math.max(1, Math.ceilDiv(totalCount, countPerPage));
        }
        return 1;
    }

    private _Pagination() {
        throw new AssertionError("instantiation is not allowed");
    }
}
