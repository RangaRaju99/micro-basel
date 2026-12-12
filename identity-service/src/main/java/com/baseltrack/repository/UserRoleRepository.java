package com.baseltrack.repository;

import com.baseltrack.entity.UserRole;
import com.baseltrack.entity.UserRoleId;
import org.springframework.data.jpa.repository.JpaRepository;

public interface UserRoleRepository extends JpaRepository<UserRole, UserRoleId> {
 java.util.List<UserRole> findByUserId(Long userId);
 java.util.List<UserRole> findByRoleId(Long roleId);
 boolean existsByRoleId(Long roleId);
 void deleteByUserId(Long userId);
}
