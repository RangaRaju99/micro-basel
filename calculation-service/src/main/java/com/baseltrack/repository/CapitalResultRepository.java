package com.baseltrack.repository;

import com.baseltrack.entity.CapitalResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * Provides persistence access for capital result records.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface CapitalResultRepository extends JpaRepository<CapitalResult, Long> {
    List<CapitalResult> findByCalculationRunIdIn(Collection<Long> ids);
}
