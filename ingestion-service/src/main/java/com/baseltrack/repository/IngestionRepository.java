package com.baseltrack.repository;import com.baseltrack.entity.IngestionRecord;import org.springframework.data.jpa.repository.JpaRepository;/**
 * Provides persistence access for ingestion records.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface IngestionRepository extends JpaRepository<IngestionRecord,Long>{}
