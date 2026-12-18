package com.baseltrack.repository;

import com.baseltrack.entity.AccessCodePurpose;
import com.baseltrack.entity.UserAccessCode;
import jakarta.persistence.LockModeType;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

/** Queries OTP rows with database locks before validation or revocation.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface UserAccessCodeRepository extends JpaRepository<UserAccessCode, Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select code from UserAccessCode code
            where code.userId = :userId
              and code.purpose = :purpose
              and code.usedAt is null
              and code.revoked = false
              and code.expiresAt > :now
            order by code.createdAt desc
            """)
    List<UserAccessCode> findUsableForUpdate(
            @Param("userId") Long userId,
            @Param("purpose") AccessCodePurpose purpose,
            @Param("now") Instant now);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("""
            select code from UserAccessCode code
            where code.userId = :userId
              and code.purpose = :purpose
              and code.usedAt is null
              and code.revoked = false
            """)
    List<UserAccessCode> findUnconsumedForUpdate(
            @Param("userId") Long userId,
            @Param("purpose") AccessCodePurpose purpose);

    List<UserAccessCode> findAllByUserIdAndPurposeOrderByCreatedAtDesc(
            Long userId, AccessCodePurpose purpose);

    @Modifying
    @Query("""
            delete from UserAccessCode code
            where code.expiresAt <= :now
              and code.usedAt is null
              and code.revoked = false
            """)
    int deleteExpiredUnused(@Param("now") Instant now);
}
