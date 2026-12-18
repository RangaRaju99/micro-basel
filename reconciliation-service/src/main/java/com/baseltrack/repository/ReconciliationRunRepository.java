package com.baseltrack.repository;

import com.baseltrack.entity.ReconciliationRun;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

/** Bank-scoped persistence queries for reconciliation runs and dashboard aggregates.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ReconciliationRunRepository extends JpaRepository<ReconciliationRun, Long> {
    @Query("""
            select run from ReconciliationRun run
            where run.bankId in :bankIds
              and (:status is null or run.status = :status)
              and (:period is null or run.reportingPeriod = :period)
            """)
    Page<ReconciliationRun> findScoped(
            @Param("bankIds") List<Long> bankIds,
            @Param("status") String status,
            @Param("period") LocalDate period,
            Pageable pageable);

    long countByBankIdIn(List<Long> bankIds);

    @Query("select count(run) from ReconciliationRun run where run.bankId in :bankIds and run.status <> 'COMPLETED'")
    long countOpenByBankIds(@Param("bankIds") List<Long> bankIds);
}
