package com.baseltrack.dto.response;

import com.baseltrack.entity.AccessCodePurpose;
import java.time.Instant;
import java.util.UUID;

/** Non-secret lifecycle metadata for an issued OTP. */
public record AccessCodeMetadataResponse(
        UUID batchId,
        AccessCodePurpose purpose,
        Instant createdAt,
        Instant expiresAt,
        Instant usedAt,
        int failedAttempts,
        boolean revoked,
        Long createdBy) {
}
