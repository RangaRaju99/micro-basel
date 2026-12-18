package com.baseltrack.util;

import com.baseltrack.exception.InvalidRequestException;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;

/** Validates the bounded pagination contract used by bank-scoped lists.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Keeps pageable requests responsibilities within the Data Quality & Reconciliation Service boundary.
 */
public final class PageableRequests {
    private static final int MAX_PAGE_SIZE = 200;

    private PageableRequests() {
    }

    public static Pageable of(int page, int size, String sortBy, String sortDirection, String... allowedSortFields) {
        if (page < 0 || size < 1 || size > MAX_PAGE_SIZE) {
            throw new InvalidRequestException("Pagination must use a non-negative page and size between 1 and 200");
        }
        boolean allowed = java.util.Arrays.asList(allowedSortFields).contains(sortBy);
        if (!allowed) {
            throw new InvalidRequestException("Unsupported sort field");
        }
        Sort.Direction direction;
        try {
            direction = Sort.Direction.fromString(sortDirection);
        } catch (IllegalArgumentException exception) {
            throw new InvalidRequestException("Sort direction must be ASC or DESC");
        }
        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }
}
