package com.baseltrack.dto.response;

import com.baseltrack.entity.AccessCodePurpose;
import java.util.List;

/** Purpose-specific OTP counts and metadata, without OTP values or hashes. */
public record AccessCodeStatusResponse(
        String employeeId,
        AccessCodePurpose purpose,
        long unused,
        long used,
        long expired,
        long revoked,
        List<AccessCodeMetadataResponse> batches) {
}
