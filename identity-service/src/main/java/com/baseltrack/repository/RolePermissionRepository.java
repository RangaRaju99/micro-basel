package com.baseltrack.repository;

import com.baseltrack.entity.RolePermission;
import com.baseltrack.entity.RolePermissionId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RolePermissionRepository extends JpaRepository<RolePermission, RolePermissionId> {
 java.util.List<RolePermission> findByRoleId(Long roleId);
 void deleteByRoleId(Long roleId);
}
