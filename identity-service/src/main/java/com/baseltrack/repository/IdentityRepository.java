package com.baseltrack.repository;import com.baseltrack.entity.IdentityRecord;import org.springframework.data.jpa.repository.JpaRepository;/**
 * Provides persistence access for identity records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface IdentityRepository extends JpaRepository<IdentityRecord,Long>{}
