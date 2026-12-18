package com.baseltrack.dto.response;

import com.baseltrack.entity.AccessCodePurpose;
import java.time.Instant;
import java.util.UUID;

/** Non-secret lifecycle metadata for an issued OTP.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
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
