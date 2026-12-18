package com.baseltrack.repository;

import com.baseltrack.entity.CalculationRun;
import jakarta.persistence.LockModeType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.Optional;

/**
 * Provides persistence access for calculation run records.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface CalculationRunRepository extends JpaRepository<CalculationRun, Long> {
    @Query("""
            select run from CalculationRun run
            where run.bankId in :bankIds
              and (:reportingPeriod is null or run.reportingPeriod = :reportingPeriod)
              and (:calculationType is null or run.calculationType = :calculationType)
              and (:status is null or run.status = :status)
            """)
    Page<CalculationRun> search(
            @Param("bankIds") Collection<Long> bankIds,
            @Param("reportingPeriod") LocalDate reportingPeriod,
            @Param("calculationType") String calculationType,
            @Param("status") String status,
            Pageable pageable);

    List<CalculationRun> findByBankIdInAndStatusIn(Collection<Long> bankIds, Collection<String> statuses);

    List<CalculationRun> findByBankIdInAndStatus(Collection<Long> bankIds, String status);

    List<CalculationRun> findByBankIdInAndIdIn(Collection<Long> bankIds, Collection<Long> ids);

    long countByBankIdIn(Collection<Long> bankIds);

    long countByBankIdInAndStatus(Collection<Long> bankIds, String status);

    List<CalculationRun> findByBankIdIn(Collection<Long> bankIds);

    @Query("""
            select count(run) from CalculationRun run
            where run.bankId in :bankIds
              and (:fromTime is null or run.createdAt >= :fromTime)
              and (:toTime is null or run.createdAt < :toTime)
              and (:status is null or run.status = :status)
            """)
    long countByAuthorizedBanksAndCreatedAt(
            @Param("bankIds") Collection<Long> bankIds,
            @Param("fromTime") java.time.Instant fromTime,
            @Param("toTime") java.time.Instant toTime,
            @Param("status") String status);

    @Query("""
            select run.calculationType as module,
                   count(run) as totalRuns,
                   sum(case when run.status = 'COMPLETED' then 1 else 0 end) as completedRuns,
                   sum(case when run.status = 'FAILED' then 1 else 0 end) as failedRuns
            from CalculationRun run
            where run.bankId in :bankIds
            group by run.calculationType
            order by run.calculationType
            """)
    List<ModuleWiseCountProjection> summarizeByCalculationType(@Param("bankIds") Collection<Long> bankIds);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select run from CalculationRun run where run.id = :id")
    Optional<CalculationRun> findByIdForUpdate(@Param("id") Long id);
}
