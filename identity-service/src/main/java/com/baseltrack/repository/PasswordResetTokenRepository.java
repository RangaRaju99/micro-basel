package com.baseltrack.repository; import com.baseltrack.entity.PasswordResetToken; import org.springframework.data.jpa.repository.*; import jakarta.persistence.LockModeType; import java.util.Optional;
/**
 * Provides persistence access for password reset token records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface PasswordResetTokenRepository extends JpaRepository<PasswordResetToken,Long>{
 @Lock(LockModeType.PESSIMISTIC_WRITE) Optional<PasswordResetToken> findByTokenHash(String tokenHash);
 Optional<PasswordResetToken> findFirstByTokenHash(String tokenHash);
 java.util.List<PasswordResetToken> findByUserIdAndConsumedAtIsNull(Long userId);
}
