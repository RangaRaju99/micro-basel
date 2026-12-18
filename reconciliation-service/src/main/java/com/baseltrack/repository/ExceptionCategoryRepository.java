package com.baseltrack.repository; import com.baseltrack.entity.ExceptionCategory; import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Provides persistence access for exception category records.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ExceptionCategoryRepository extends JpaRepository<ExceptionCategory,Long>{}
