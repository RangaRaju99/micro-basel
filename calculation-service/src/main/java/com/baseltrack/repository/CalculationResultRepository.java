package com.baseltrack.repository;

import com.baseltrack.entity.CalculationResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * Provides persistence access for calculation result records.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface CalculationResultRepository extends JpaRepository<CalculationResult, Long> {
    List<CalculationResult> findByCalculationRunId(Long id);
    List<CalculationResult> findByCalculationRunIdIn(Collection<Long> ids);
    List<CalculationResult> findByCalculationRunIdInAndApprovedTrue(Collection<Long> ids);
    boolean existsByCalculationRunIdAndApprovedTrue(Long id);
    boolean existsByCalculationRunId(Long id);
}
