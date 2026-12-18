package com.baseltrack.repository;import com.baseltrack.entity.ReportRecord;import org.springframework.data.jpa.repository.JpaRepository;/**
 * Provides persistence access for report records.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ReportRepository extends JpaRepository<ReportRecord,Long>{}
