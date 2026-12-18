package com.baseltrack.repository;

import com.baseltrack.entity.OtpAttemptRateLimit;
import com.baseltrack.entity.OtpAttemptRateLimitId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Atomically updates persistent rate-limit windows across service instances.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface OtpAttemptRateLimitRepository
        extends JpaRepository<OtpAttemptRateLimit, OtpAttemptRateLimitId> {
    @Modifying
    @Query(value = """
            INSERT INTO identity_schema.otp_attempt_rate_limits AS current_window
                (subject_hash, purpose, window_started_at, request_count)
            VALUES (:subjectHash, :purpose, clock_timestamp(), 1)
            ON CONFLICT (subject_hash, purpose) DO UPDATE
            SET window_started_at = CASE
                    WHEN current_window.window_started_at
                         <= clock_timestamp() - INTERVAL '15 minutes'
                    THEN clock_timestamp()
                    ELSE current_window.window_started_at
                END,
                request_count = CASE
                    WHEN current_window.window_started_at
                         <= clock_timestamp() - INTERVAL '15 minutes'
                    THEN 1
                    ELSE current_window.request_count + 1
                END
            """, nativeQuery = true)
    int recordAttempt(@Param("subjectHash") String subjectHash, @Param("purpose") String purpose);

    @Query(value = """
            SELECT request_count
            FROM identity_schema.otp_attempt_rate_limits
            WHERE subject_hash = :subjectHash AND purpose = :purpose
            FOR UPDATE
            """, nativeQuery = true)
    Integer findRequestCount(
            @Param("subjectHash") String subjectHash, @Param("purpose") String purpose);

    @Modifying
    @Query(value = """
            DELETE FROM identity_schema.otp_attempt_rate_limits
            WHERE window_started_at < clock_timestamp() - INTERVAL '1 day'
            """, nativeQuery = true)
    int deleteExpiredWindows();

}
