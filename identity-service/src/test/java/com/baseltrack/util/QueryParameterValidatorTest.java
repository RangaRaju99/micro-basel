package com.baseltrack.util;

import com.baseltrack.exception.InvalidRequestException;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class QueryParameterValidatorTest {
    @Test
    void acceptsValidPaginationAndSort() {
        assertDoesNotThrow(() -> QueryParameterValidator.validate(
                Map.of("page", "0", "size", "100", "sortBy", "createdAt", "sortDirection", "DESC")));
    }

    @Test
    void rejectsOversizedPage() {
        assertThrows(InvalidRequestException.class,
                () -> QueryParameterValidator.validate(Map.of("size", "101")));
    }

    @Test
    void rejectsUnsafeSortField() {
        assertThrows(InvalidRequestException.class,
                () -> QueryParameterValidator.validate(Map.of("sortBy", "name;DROP TABLE")));
    }
}
