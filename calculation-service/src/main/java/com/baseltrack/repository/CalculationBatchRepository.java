package com.baseltrack.repository;

import com.baseltrack.entity.CalculationBatch;
import org.springframework.data.jpa.repository.JpaRepository;

/**
 * Provides persistence access for calculation batch records.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface CalculationBatchRepository extends JpaRepository<CalculationBatch, Long> {}
