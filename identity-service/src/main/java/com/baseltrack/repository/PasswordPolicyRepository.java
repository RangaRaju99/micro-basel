package com.baseltrack.repository; import com.baseltrack.entity.PasswordPolicy; import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Provides persistence access for password policy records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface PasswordPolicyRepository extends JpaRepository<PasswordPolicy,Long>{}
