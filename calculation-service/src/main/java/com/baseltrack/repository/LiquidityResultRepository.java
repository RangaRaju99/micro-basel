package com.baseltrack.repository;

import com.baseltrack.entity.LiquidityResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * Provides persistence access for liquidity result records.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface LiquidityResultRepository extends JpaRepository<LiquidityResult, Long> {
    List<LiquidityResult> findByCalculationRunIdIn(Collection<Long> ids);
}
