package com.baseltrack.repository; import com.baseltrack.entity.RootCauseCategory; import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Provides persistence access for root cause category records.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface RootCauseCategoryRepository extends JpaRepository<RootCauseCategory,Long>{}
