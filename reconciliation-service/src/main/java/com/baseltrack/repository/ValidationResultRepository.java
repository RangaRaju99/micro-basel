package com.baseltrack.repository;

import com.baseltrack.entity.ValidationResult;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Bank-scoped validation result queries through the source file.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ValidationResultRepository extends JpaRepository<ValidationResult, Long> {
    List<ValidationResult> findByValidationRunId(Long id);

    @Query("""
            select result from ValidationResult result
            join ValidationRun run on run.id = result.validationRunId
            join DataQualityFile file on file.id = run.dataQualityFileId
            where file.bankId = :bankId
            """)
    List<ValidationResult> findByBankId(@Param("bankId") Long bankId);
}
