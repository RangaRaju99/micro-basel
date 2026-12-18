package com.baseltrack.repository;

import com.baseltrack.entity.CalculationHistory;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.repository.query.Param;

import java.util.Collection;
import java.util.List;

/**
 * Provides persistence access for calculation history records.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface CalculationHistoryRepository extends JpaRepository<CalculationHistory, Long> {
    List<CalculationHistory> findByCalculationRunIdOrderByCreatedAtDesc(Long id);
    List<CalculationHistory> findByCalculationRunIdInOrderByCreatedAtDesc(Collection<Long> ids);

    @Query("""
            select history from CalculationHistory history
            join CalculationRun run on run.id = history.calculationRunId
            where run.bankId in :bankIds
            order by history.createdAt desc
            """)
    List<CalculationHistory> findAuthorizedHistory(@Param("bankIds") Collection<Long> bankIds);
}
