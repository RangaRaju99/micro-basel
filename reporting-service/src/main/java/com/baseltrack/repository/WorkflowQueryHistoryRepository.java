package com.baseltrack.repository;

import com.baseltrack.entity.WorkflowQueryHistory;
import com.baseltrack.entity.WorkflowQuery;
import com.baseltrack.entity.WorkflowInstance;
import com.baseltrack.entity.RegulatoryReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Provides persistence access for workflow query history records.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface WorkflowQueryHistoryRepository extends JpaRepository<WorkflowQueryHistory, Long> {
    List<WorkflowQueryHistory> findByQueryIdOrderByCreatedAt(Long queryId);

    @Query("select history from WorkflowQueryHistory history, WorkflowQuery query, "
            + "WorkflowInstance workflow, RegulatoryReport report "
            + "where history.queryId = query.id and query.workflowId = workflow.id "
            + "and workflow.reportId = report.id and report.bankId = :bankId "
            + "order by history.createdAt desc")
    List<WorkflowQueryHistory> findAllByBankId(@Param("bankId") Long bankId);
}
