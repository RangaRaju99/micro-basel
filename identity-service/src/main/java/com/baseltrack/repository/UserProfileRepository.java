package com.baseltrack.repository; import com.baseltrack.entity.UserProfile; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
/**
 * Provides persistence access for user profile records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface UserProfileRepository extends JpaRepository<UserProfile,Long>{Optional<UserProfile> findByUserId(Long userId);}
