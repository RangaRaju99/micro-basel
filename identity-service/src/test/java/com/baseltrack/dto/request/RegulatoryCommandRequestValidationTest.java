package com.baseltrack.dto.request;

import jakarta.validation.Validation;
import jakarta.validation.Validator;
import org.junit.jupiter.api.Test;

import java.util.HashMap;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class RegulatoryCommandRequestValidationTest {
    private final Validator validator = Validation.buildDefaultValidatorFactory().getValidator();

    @Test
    void acceptsValidRequest() {
        assertTrue(validator.validate(new RegulatoryCommandRequest("approved", Map.of("bankId", 1))).isEmpty());
    }

    @Test
    void rejectsOversizedRemarks() {
        assertFalse(validator.validate(
                new RegulatoryCommandRequest("x".repeat(10001), Map.of())).isEmpty());
    }

    @Test
    void rejectsOversizedDataMap() {
        Map<String,Object> data = new HashMap<>();
        for (int i = 0; i < 1001; i++) data.put("key-" + i, i);
        assertFalse(validator.validate(new RegulatoryCommandRequest(null, data)).isEmpty());
    }
}
