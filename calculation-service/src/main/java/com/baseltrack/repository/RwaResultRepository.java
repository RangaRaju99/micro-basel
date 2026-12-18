package com.baseltrack.repository;

import com.baseltrack.entity.RwaResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

/**
 * Provides persistence access for rwa result records.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface RwaResultRepository extends JpaRepository<RwaResult, Long> {
    List<RwaResult> findByCalculationRunIdIn(Collection<Long> ids);
}
