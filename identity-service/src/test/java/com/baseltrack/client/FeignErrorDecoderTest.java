package com.baseltrack.client;

import com.baseltrack.exception.DownstreamServiceException;
import feign.Request;
import feign.Response;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

class FeignErrorDecoderTest {
    private final FeignErrorDecoder decoder = new FeignErrorDecoder();

    @Test
    void mapsUnavailableDownstreamResponseToSafeException() {
        Exception exception = decoder.decode("configuration", response(503));

        DownstreamServiceException downstream = assertInstanceOf(DownstreamServiceException.class, exception);
        assertTrue(downstream.retryable());
        assertEquals(503, downstream.httpStatus());
    }

    @Test
    void doesNotRetryAuthorizationFailures() {
        DownstreamServiceException downstream = assertInstanceOf(
                DownstreamServiceException.class, decoder.decode("configuration", response(403)));

        assertFalse(downstream.retryable());
        assertEquals(403, downstream.httpStatus());
    }

    private static Response response(int status) {
        return Response.builder()
                .status(status)
                .reason("Unavailable")
                .request(Request.create(Request.HttpMethod.GET, "/api/configurations",
                        Collections.emptyMap(), null, StandardCharsets.UTF_8, null))
                .body("sensitive downstream details", StandardCharsets.UTF_8)
                .build();
    }
}
