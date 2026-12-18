package com.baseltrack.repository; import com.baseltrack.entity.UserSession; import org.springframework.data.jpa.repository.JpaRepository; import java.util.*;
/**
 * Provides persistence access for user session records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface UserSessionRepository extends JpaRepository<UserSession,Long>{Optional<UserSession> findBySessionId(UUID sessionId); List<UserSession> findByUserIdAndStatus(Long userId,String status); List<UserSession> findByUserId(Long userId);}
