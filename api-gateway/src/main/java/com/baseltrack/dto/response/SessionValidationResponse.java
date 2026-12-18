package com.baseltrack.dto.response;

import java.util.List;
import java.util.UUID;

/**
 * Models session validation data exchanged by the application.
 *
 * Module: API Gateway
 *
 * Module Owner(s): Not specified in the provided ownership matrix
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record SessionValidationResponse(
        boolean valid,
        Long userId,
        String username,
        UUID sessionId,
        String role,
        List<String> permissions,
        List<String> bankIds) {
}
