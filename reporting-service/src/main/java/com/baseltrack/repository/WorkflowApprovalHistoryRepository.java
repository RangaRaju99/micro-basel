package com.baseltrack.repository;

import com.baseltrack.entity.WorkflowApprovalHistory;
import com.baseltrack.entity.WorkflowInstance;
import com.baseltrack.entity.WorkflowStage;
import com.baseltrack.entity.RegulatoryReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

/**
 * Provides persistence access for workflow approval history records.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface WorkflowApprovalHistoryRepository extends JpaRepository<WorkflowApprovalHistory, Long> {
    List<WorkflowApprovalHistory> findByWorkflowStageIdOrderByCreatedAtDesc(Long id);
    List<WorkflowApprovalHistory> findByWorkflowStageIdInAndReportVersion(
            List<Long> stageIds, int reportVersion);

    @Query("select history from WorkflowApprovalHistory history, WorkflowStage stage, "
            + "WorkflowInstance workflow, RegulatoryReport report "
            + "where history.workflowStageId = stage.id and stage.workflowId = workflow.id "
            + "and workflow.reportId = report.id and report.bankId = :bankId "
            + "order by history.createdAt desc")
    List<WorkflowApprovalHistory> findAllByBankId(@Param("bankId") Long bankId);
}
