package com.baseltrack.exception;

import com.baseltrack.response.ApiResponse;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.mock.web.MockHttpServletRequest;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

import static org.junit.jupiter.api.Assertions.*;

class GlobalExceptionHandlerTest {
    private final GlobalExceptionHandler handler = new GlobalExceptionHandler();

    @AfterEach
    void clearRequest() {
        RequestContextHolder.resetRequestAttributes();
    }

    @Test
    void resourceNotFoundUsesStandardEnvelope() {
        bindRequest();
        ApiResponse<Void> body = handler.notFound(
                new ResourceNotFoundException("User not found")).getBody();

        assertEquals(HttpStatus.NOT_FOUND.value(), body.getStatus());
        assertFalse(body.isSuccess());
        assertEquals("RESOURCE_NOT_FOUND", body.getCode());
        assertEquals("trace-1", body.getTraceId());
    }

    @Test
    void duplicateResourceUsesConflictStatus() {
        bindRequest();
        ApiResponse<Void> body = handler.duplicate(
                new DuplicateResourceException("Username already exists")).getBody();

        assertEquals(HttpStatus.CONFLICT.value(), body.getStatus());
        assertEquals("DUPLICATE_RESOURCE", body.getCode());
    }

    @Test
    void unexpectedExceptionDoesNotExposeInternalMessage() {
        bindRequest();
        ApiResponse<Void> body = handler.unexpected(
                new RuntimeException("database password leaked")).getBody();

        assertEquals(HttpStatus.INTERNAL_SERVER_ERROR.value(), body.getStatus());
        assertFalse(body.getMessage().contains("password"));
    }

    private static void bindRequest() {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users/1");
        request.addHeader("X-Correlation-Id", "trace-1");
        RequestContextHolder.setRequestAttributes(new ServletRequestAttributes(request));
    }
}
