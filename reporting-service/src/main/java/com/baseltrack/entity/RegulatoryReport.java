package com.baseltrack.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;

/**
 * Maps regulatory report persistence data to the reporting_schema schema. Table: regulatory_reports. Database keys and indexes are managed by the service migrations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity
@Table(name = "regulatory_reports", schema = "reporting_schema")
public class RegulatoryReport extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "report_request_id")
    private Long reportRequestId;

    @Column(name = "template_version_id", nullable = false)
    private Long templateVersionId;

    @Column(name = "calculation_result_id")
    private Long calculationResultId;

    @Column(name = "bank_id", nullable = false)
    private Long bankId;

    @Column(name = "reporting_period", nullable = false)
    private LocalDate reportingPeriod;

    @Column(name = "generation_status", nullable = false)
    private String generationStatus = "PENDING";

    @Column(name = "approval_status", nullable = false)
    private String approvalStatus = "PENDING";

    @Column(name = "submission_status", nullable = false)
    private String submissionStatus = "NOT_SUBMITTED";

    @Column(name = "report_version", nullable = false)
    private int reportVersion = 1;

    @Column(name = "file_reference")
    private String fileReference;

    @Column(nullable = false)
    private boolean archived;

    @Column(name = "created_by_user_id")
    private Long createdByUserId;





    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Long getReportRequestId() { return reportRequestId; }
    public void setReportRequestId(Long reportRequestId) { this.reportRequestId = reportRequestId; }
    public Long getTemplateVersionId() { return templateVersionId; }
    public void setTemplateVersionId(Long templateVersionId) { this.templateVersionId = templateVersionId; }
    public Long getCalculationResultId() { return calculationResultId; }
    public void setCalculationResultId(Long calculationResultId) { this.calculationResultId = calculationResultId; }
    public Long getBankId() { return bankId; }
    public void setBankId(Long bankId) { this.bankId = bankId; }
    public LocalDate getReportingPeriod() { return reportingPeriod; }
    public void setReportingPeriod(LocalDate reportingPeriod) { this.reportingPeriod = reportingPeriod; }
    public String getGenerationStatus() { return generationStatus; }
    public void setGenerationStatus(String generationStatus) { this.generationStatus = generationStatus; }
    public String getApprovalStatus() { return approvalStatus; }
    public void setApprovalStatus(String approvalStatus) { this.approvalStatus = approvalStatus; }
    public String getSubmissionStatus() { return submissionStatus; }
    public void setSubmissionStatus(String submissionStatus) { this.submissionStatus = submissionStatus; }
    public int getReportVersion() { return reportVersion; }
    public void setReportVersion(int reportVersion) { this.reportVersion = reportVersion; }
    public String getFileReference() { return fileReference; }
    public void setFileReference(String fileReference) { this.fileReference = fileReference; }
    public boolean isArchived() { return archived; }
    public void setArchived(boolean archived) { this.archived = archived; }
    public Long getCreatedByUserId() { return createdByUserId; }
    public void setCreatedByUserId(Long createdByUserId) { this.createdByUserId = createdByUserId; }



}
