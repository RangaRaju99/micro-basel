package com.baseltrack.repository; import com.baseltrack.entity.RefreshToken; import org.springframework.data.jpa.repository.*; import jakarta.persistence.LockModeType; import java.util.Optional;
/**
 * Provides persistence access for refresh token records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface RefreshTokenRepository extends JpaRepository<RefreshToken,Long>{@Lock(LockModeType.PESSIMISTIC_WRITE) Optional<RefreshToken> findByTokenHash(String tokenHash); java.util.List<RefreshToken> findBySessionId(java.util.UUID sessionId);}
