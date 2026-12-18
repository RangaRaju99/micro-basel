package com.baseltrack.repository;

import com.baseltrack.entity.UserRole;
import com.baseltrack.entity.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Provides persistence access for user role records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
 java.util.List<UserRole> findByUserId(Long userId);
 java.util.List<UserRole> findByRoleId(Long roleId);
 boolean existsByRoleId(Long roleId);
 void deleteByUserId(Long userId);
}
