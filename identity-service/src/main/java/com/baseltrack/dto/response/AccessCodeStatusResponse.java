package com.baseltrack.dto.response;

import com.baseltrack.entity.AccessCodePurpose;
import java.util.List;

/** Purpose-specific OTP counts and metadata, without OTP values or hashes.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record AccessCodeStatusResponse(
        String employeeId,
        AccessCodePurpose purpose,
        long unused,
        long used,
        long expired,
        long revoked,
        List<AccessCodeMetadataResponse> batches) {
}
