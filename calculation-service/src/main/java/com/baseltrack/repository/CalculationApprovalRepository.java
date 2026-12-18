package com.baseltrack.repository;

import com.baseltrack.entity.CalculationApproval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * Provides persistence access for calculation approval records.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface CalculationApprovalRepository extends JpaRepository<CalculationApproval, Long> {
    List<CalculationApproval> findByCalculationRunId(Long id);
    List<CalculationApproval> findByCalculationRunIdInAndStatus(
            Collection<Long> calculationRunIds, String status);
    boolean existsByCalculationRunIdAndStatus(Long id, String status);
}
