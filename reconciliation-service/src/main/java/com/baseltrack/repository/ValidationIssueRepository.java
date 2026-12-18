package com.baseltrack.repository;

import com.baseltrack.entity.ValidationIssue;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/** Bank-scoped issue listing and aggregate queries through the source file.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ValidationIssueRepository extends JpaRepository<ValidationIssue, Long> {
    @Query("""
            select issue from ValidationIssue issue
            join ValidationRun run on run.id = issue.validationRunId
            join DataQualityFile file on file.id = run.dataQualityFileId
            where file.bankId = :bankId
            order by issue.createdAt desc
            """)
    List<ValidationIssue> findByBankId(@Param("bankId") Long bankId);

    @Query("""
            select count(issue) from ValidationIssue issue
            join ValidationRun run on run.id = issue.validationRunId
            join DataQualityFile file on file.id = run.dataQualityFileId
            where file.bankId = :bankId and issue.status = :status
            """)
    long countByBankIdAndStatus(@Param("bankId") Long bankId, @Param("status") String status);
}
