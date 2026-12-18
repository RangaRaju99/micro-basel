package com.baseltrack.repository;

import com.baseltrack.entity.WorkflowQuery;
import com.baseltrack.entity.WorkflowInstance;
import com.baseltrack.entity.RegulatoryReport;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

/**
 * Provides persistence access for workflow query records.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface WorkflowQueryRepository extends JpaRepository<WorkflowQuery, Long> {
    List<WorkflowQuery> findByWorkflowIdOrderByCreatedAt(Long workflowId);
    List<WorkflowQuery> findByWorkflowIdAndReportVersionOrderByCreatedAt(Long workflowId, int reportVersion);
    @Query("select query from WorkflowQuery query, WorkflowInstance workflow, RegulatoryReport report "
            + "where query.workflowId = workflow.id and workflow.reportId = report.id "
            + "and report.bankId = :bankId order by query.createdAt desc")
    List<WorkflowQuery> findAllByBankId(@Param("bankId") Long bankId);
    boolean existsByWorkflowIdAndReportVersionAndStatusIn(
            Long workflowId, int reportVersion, List<String> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select query from WorkflowQuery query where query.id = :id")
    Optional<WorkflowQuery> findByIdForUpdate(@Param("id") Long id);
}
