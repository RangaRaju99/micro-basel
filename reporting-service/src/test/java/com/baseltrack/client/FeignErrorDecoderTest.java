package com.baseltrack.client;

import com.baseltrack.exception.DownstreamServiceException;
import feign.Request;
import feign.Response;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class FeignErrorDecoderTest {
    private final FeignErrorDecoder decoder = new FeignErrorDecoder();

    @Test
    void identifiesTransientServerFailuresForRetry() {
        DownstreamServiceException failure = (DownstreamServiceException) decoder.decode(
                "identity", response(503));

        assertEquals(503, failure.httpStatus());
        assertTrue(failure.retryable());
    }

    @Test
    void doesNotRetryAuthorizationFailures() {
        DownstreamServiceException failure = (DownstreamServiceException) decoder.decode(
                "identity", response(403));

        assertEquals(403, failure.httpStatus());
        assertFalse(failure.retryable());
    }

    private static Response response(int status) {
        return Response.builder()
                .status(status)
                .reason("Downstream failure")
                .request(Request.create(Request.HttpMethod.POST, "/internal/eligibility",
                        Collections.emptyMap(), null, StandardCharsets.UTF_8, null))
                .body("sensitive downstream detail", StandardCharsets.UTF_8)
                .build();
    }
}
