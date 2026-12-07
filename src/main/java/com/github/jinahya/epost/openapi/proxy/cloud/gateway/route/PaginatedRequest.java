package com.github.jinahya.epost.openapi.proxy.cloud.gateway.route;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

/**
 * A request with {@code countPerPage} and {@code currentPage}. Implementations declare both as (Lombok-generated)
 * properties.
 *
 * @param <T> self type parameter
 */
public interface PaginatedRequest<T extends AbstractRequestType<T> & PaginatedRequest<T>> {

    int MAX_COUNT_PER_PAGE = 50;

    int MIN_CURRENT_PAGE = 1;

    // ---------------------------------------------------------------------------------------------------- countPerPage
    @Positive
    @NotNull
    Integer getCountPerPage();

    void setCountPerPage(Integer countPerPage);

    @SuppressWarnings({"unchecked"})
    default T countPerPage(final Integer countPerPage) {
        setCountPerPage(countPerPage);
        return (T) this;
    }

    // ----------------------------------------------------------------------------------------------------- currentPage
    @Positive
    @NotNull
    Integer getCurrentPage();

    void setCurrentPage(Integer currentPage);

    @SuppressWarnings({"unchecked"})
    default T currentPage(final Integer currentPage) {
        setCurrentPage(currentPage);
        return (T) this;
    }

    default T forNextPage() {
        final var current = getCurrentPage();
        return currentPage(current == null ? 1 : current + 1);
    }
}
