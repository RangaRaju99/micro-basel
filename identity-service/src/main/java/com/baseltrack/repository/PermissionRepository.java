package com.baseltrack.repository; import com.baseltrack.entity.Permission; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
/**
 * Provides persistence access for permission records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface PermissionRepository extends JpaRepository<Permission,Long>{Optional<Permission> findByCode(String code);}
