package com.baseltrack.dto.response;

import com.baseltrack.entity.AccessCodePurpose;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

/** One-time administrator response; plaintext codes are never persisted.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record GeneratedAccessCodeBatchResponse(
        UUID batchId,
        AccessCodePurpose purpose,
        int count,
        Instant createdAt,
        Instant expiresAt,
        List<String> codes) {
}
