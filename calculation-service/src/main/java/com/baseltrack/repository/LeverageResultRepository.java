package com.baseltrack.repository;

import com.baseltrack.entity.LeverageResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * Provides persistence access for leverage result records.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface LeverageResultRepository extends JpaRepository<LeverageResult, Long> {
    List<LeverageResult> findByCalculationRunIdIn(Collection<Long> ids);
}
