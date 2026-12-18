package com.baseltrack.repository;

import com.baseltrack.entity.CalculationBatchModule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/**
 * Provides persistence access for calculation batch module records.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface CalculationBatchModuleRepository extends JpaRepository<CalculationBatchModule, Long> {
    List<CalculationBatchModule> findByBatchIdOrderByModuleType(Long batchId);
}
