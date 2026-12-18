package com.baseltrack.repository;import com.baseltrack.entity.ReconciliationRecord;import org.springframework.data.jpa.repository.JpaRepository;/**
 * Provides persistence access for reconciliation records.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ReconciliationRepository extends JpaRepository<ReconciliationRecord,Long>{}
