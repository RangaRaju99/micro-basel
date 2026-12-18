package com.baseltrack.entity;

import java.io.Serializable;
import java.util.Objects;

/** Composite key for one hashed identifier and OTP purpose.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
public class OtpAttemptRateLimitId implements Serializable {
    private String subjectHash;
    private String purpose;

    public OtpAttemptRateLimitId() {
    }

    public OtpAttemptRateLimitId(String subjectHash, String purpose) {
        this.subjectHash = subjectHash;
        this.purpose = purpose;
    }

    @Override
    public boolean equals(Object other) {
        if (this == other) return true;
        if (!(other instanceof OtpAttemptRateLimitId that)) return false;
        return Objects.equals(subjectHash, that.subjectHash)
                && Objects.equals(purpose, that.purpose);
    }

    @Override
    public int hashCode() {
        return Objects.hash(subjectHash, purpose);
    }
}
