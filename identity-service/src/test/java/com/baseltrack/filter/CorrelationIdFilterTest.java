package com.baseltrack.filter;

import com.baseltrack.util.HeaderConstants;
import jakarta.servlet.FilterChain;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.slf4j.MDC;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.mock.web.MockHttpServletResponse;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;

class CorrelationIdFilterTest {
    private final CorrelationIdFilter filter = new CorrelationIdFilter();

    @AfterEach
    void clearMdc() {
        MDC.clear();
    }

    @Test
    void preservesValidCorrelationIdAndClearsMdc() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users");
        request.addHeader(HeaderConstants.CORRELATION_ID, "trace-123");
        MockHttpServletResponse response = new MockHttpServletResponse();
        FilterChain chain = (incoming, outgoing) -> assertEquals("trace-123", MDC.get("traceId"));

        filter.doFilter(request, response, chain);

        assertEquals("trace-123", response.getHeader(HeaderConstants.CORRELATION_ID));
        assertNull(MDC.get("traceId"));
    }

    @Test
    void replacesInvalidCorrelationId() throws Exception {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users");
        request.addHeader(HeaderConstants.CORRELATION_ID, "bad\ntrace");
        MockHttpServletResponse response = new MockHttpServletResponse();

        filter.doFilter(request, response, (incoming, outgoing) -> {});

        assertEquals(400, response.getStatus());
        assertNull(MDC.get("traceId"));
    }
}
