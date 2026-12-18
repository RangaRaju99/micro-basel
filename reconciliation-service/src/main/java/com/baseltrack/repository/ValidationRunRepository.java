package com.baseltrack.repository;

import com.baseltrack.entity.ValidationRun;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Bank-scoped DQ validation-run and aggregate queries.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ValidationRunRepository extends JpaRepository<ValidationRun, Long> {
    List<ValidationRun> findByDataQualityFileId(Long id);

    @Query("""
            select run from ValidationRun run
            join DataQualityFile file on file.id = run.dataQualityFileId
            where file.bankId = :bankId
            """)
    List<ValidationRun> findByBankId(@Param("bankId") Long bankId);

    @Query("""
            select count(run) from ValidationRun run
            join DataQualityFile file on file.id = run.dataQualityFileId
            where file.bankId = :bankId and run.status = :status
            """)
    long countByBankIdAndStatus(@Param("bankId") Long bankId, @Param("status") String status);

    @Query("""
            select count(run) from ValidationRun run
            join DataQualityFile file on file.id = run.dataQualityFileId
            where file.bankId = :bankId
            """)
    long countByBankId(@Param("bankId") Long bankId);
}
