package com.baseltrack.entity; import jakarta.persistence.*; import java.time.*;
@Entity @Table(name="regulatory_reports",schema="reporting_schema")
public class RegulatoryReport {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="report_request_id") private Long reportRequestId;
 @Column(name="template_version_id",nullable=false) private Long templateVersionId;
 @Column(name="calculation_result_id") private Long calculationResultId;
 @Column(name="bank_id",nullable=false) private Long bankId;
 @Column(name="reporting_period",nullable=false) private LocalDate reportingPeriod;
 @Column(name="generation_status",nullable=false) private String generationStatus="PENDING";
 @Column(name="approval_status",nullable=false) private String approvalStatus="PENDING";
 @Column(name="submission_status",nullable=false) private String submissionStatus="NOT_SUBMITTED";
 @Column(name="report_version",nullable=false) private int reportVersion=1;
 @Column(name="file_reference") private String fileReference;
 @Column(nullable=false) private boolean archived;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 @Column(name="updated_at",nullable=false) private Instant updatedAt=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getReportRequestId(){return reportRequestId;} public void setReportRequestId(Long v){reportRequestId=v;}
 public Long getTemplateVersionId(){return templateVersionId;} public void setTemplateVersionId(Long v){templateVersionId=v;}
 public Long getCalculationResultId(){return calculationResultId;} public void setCalculationResultId(Long v){calculationResultId=v;}
 public Long getBankId(){return bankId;} public void setBankId(Long v){bankId=v;}
 public LocalDate getReportingPeriod(){return reportingPeriod;} public void setReportingPeriod(LocalDate v){reportingPeriod=v;}
 public String getGenerationStatus(){return generationStatus;} public void setGenerationStatus(String v){generationStatus=v;}
 public String getApprovalStatus(){return approvalStatus;} public void setApprovalStatus(String v){approvalStatus=v;}
 public String getSubmissionStatus(){return submissionStatus;} public void setSubmissionStatus(String v){submissionStatus=v;}
 public int getReportVersion(){return reportVersion;} public void setReportVersion(int v){reportVersion=v;}
 public String getFileReference(){return fileReference;} public void setFileReference(String v){fileReference=v;}
 public boolean isArchived(){return archived;} public void setArchived(boolean v){archived=v;}
 public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
