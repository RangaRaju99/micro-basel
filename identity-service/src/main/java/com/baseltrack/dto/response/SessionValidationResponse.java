package com.baseltrack.dto.response;

import java.util.List;
import java.util.UUID;

public record SessionValidationResponse(
        boolean valid,
        Long userId,
        String username,
        UUID sessionId,
        String role,
        List<String> permissions,
        List<String> bankIds) {
}
