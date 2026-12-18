package com.baseltrack.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.time.Instant;

/** Stores a hashed employee identifier and its current OTP request window.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity
@Table(name = "otp_attempt_rate_limits", schema = "identity_schema")
@IdClass(OtpAttemptRateLimitId.class)
public class OtpAttemptRateLimit extends BaseEntity {
    @Id
    @Column(name = "subject_hash", nullable = false, length = 64)
    private String subjectHash;

    @Id
    @Column(nullable = false, length = 30)
    private String purpose;

    @Column(name = "window_started_at", nullable = false)
    private Instant windowStartedAt;

    @Column(name = "request_count", nullable = false)
    private int requestCount;

    public String getSubjectHash() { return subjectHash; }
    public String getPurpose() { return purpose; }
    public Instant getWindowStartedAt() { return windowStartedAt; }
    public int getRequestCount() { return requestCount; }
}
