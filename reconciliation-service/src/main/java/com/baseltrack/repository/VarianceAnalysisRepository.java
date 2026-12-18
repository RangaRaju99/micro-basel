package com.baseltrack.repository;

import com.baseltrack.entity.VarianceAnalysis;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Persistence queries for analyses and bank-scoped dashboard totals.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface VarianceAnalysisRepository extends JpaRepository<VarianceAnalysis, Long> {
    List<VarianceAnalysis> findByReconciliationRunId(Long id);

    @Query("""
            select count(analysis) from VarianceAnalysis analysis
            join ReconciliationRun run on run.id = analysis.reconciliationRunId
            where run.bankId in :bankIds
            """)
    long countByBankIds(@Param("bankIds") List<Long> bankIds);
}
