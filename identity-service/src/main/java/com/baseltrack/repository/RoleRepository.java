package com.baseltrack.repository; import com.baseltrack.entity.Role; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
/**
 * Provides persistence access for role records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface RoleRepository extends JpaRepository<Role,Long>{Optional<Role> findByName(String name);}
