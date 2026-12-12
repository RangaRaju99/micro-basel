package com.baseltrack.response;

import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.Test;

import java.util.Map;

import static org.junit.jupiter.api.Assertions.*;

class ApiResponseTest {
    private final ObjectMapper mapper = new ObjectMapper().findAndRegisterModules();

    @Test
    void successResponseContainsStandardFields() {
        ApiResponse<String> response = new ApiResponse<>(true, "Retrieved", "RESOURCE_RETRIEVED",
                "value", null, 200, "/api/resources", "GET", "trace-1");

        assertTrue(response.isSuccess());
        assertEquals(200, response.getStatus());
        assertEquals("trace-1", response.getTraceId());
        assertNotNull(response.getTimestamp());
    }

    @Test
    void validationResponseContainsFieldErrors() {
        ApiResponse<Void> response = new ApiResponse<>(false, "Validation failed",
                "VALIDATION_FAILED", null, Map.of("name", "Name is required"),
                400, "/api/resources", "POST", "trace-2");

        assertFalse(response.isSuccess());
        assertEquals("Name is required", response.getErrors().get("name"));
    }

    @Test
    void responseSerializesWithExactFieldNames() throws Exception {
        String json = mapper.writeValueAsString(new ApiResponse<>(true, "OK", "OK",
                "value", null, 200, "/api/resources", "GET", "trace-3"));

        assertTrue(json.contains("\"success\":true"));
        assertTrue(json.contains("\"traceId\":\"trace-3\""));
        assertTrue(json.contains("\"timestamp\""));
    }
}
