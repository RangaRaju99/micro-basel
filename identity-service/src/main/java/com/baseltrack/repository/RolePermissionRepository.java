package com.baseltrack.repository;

import com.baseltrack.entity.RolePermission;
import com.baseltrack.entity.RolePermissionId;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Provides persistence access for role permission records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId> {
 java.util.List<RolePermission> findByRoleId(Long roleId);
 void deleteByRoleId(Long roleId);
}
