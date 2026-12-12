package com.baseltrack.client;

import com.baseltrack.exception.DownstreamServiceException;
import feign.Request;
import feign.Response;
import org.junit.jupiter.api.Test;

import java.nio.charset.StandardCharsets;
import java.util.Collections;

import static org.junit.jupiter.api.Assertions.assertInstanceOf;

class FeignErrorDecoderTest {
    private final FeignErrorDecoder decoder = new FeignErrorDecoder();

    @Test
    void mapsUnavailableDownstreamResponseToSafeException() {
        Exception exception = decoder.decode("configuration", response(503));

        assertInstanceOf(DownstreamServiceException.class, exception);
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
