package com.baseltrack.repository; import com.baseltrack.entity.PasswordHistory; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
/**
 * Provides persistence access for password history records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface PasswordHistoryRepository extends JpaRepository<PasswordHistory,Long>{List<PasswordHistory> findByUserIdOrderByChangedAtDesc(Long userId);}
