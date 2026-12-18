package com.baseltrack.repository;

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
 * Provides persistence access for workflow instance records.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface WorkflowInstanceRepository extends JpaRepository<WorkflowInstance, Long> {
    List<WorkflowInstance> findByReportIdOrderByCreatedAtDesc(Long reportId);

    Optional<WorkflowInstance> findFirstByReportIdAndReportVersionOrderByCreatedAtDesc(
            Long reportId, int reportVersion);

    @Query("select workflow from WorkflowInstance workflow, RegulatoryReport report "
            + "where report.id = workflow.reportId and report.bankId = :bankId "
            + "order by workflow.createdAt desc")
    List<WorkflowInstance> findAllByBankId(@Param("bankId") Long bankId);

    @Query("select count(workflow) from WorkflowInstance workflow, RegulatoryReport report "
            + "where report.id = workflow.reportId and report.bankId = :bankId")
    long countByBankId(@Param("bankId") Long bankId);

    @Query("select count(workflow) from WorkflowInstance workflow, RegulatoryReport report "
            + "where report.id = workflow.reportId and report.bankId = :bankId "
            + "and workflow.status = 'PENDING'")
    long countPendingByBankId(@Param("bankId") Long bankId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select workflow from WorkflowInstance workflow where workflow.id = :id")
    Optional<WorkflowInstance> findByIdForUpdate(@Param("id") Long id);
}
