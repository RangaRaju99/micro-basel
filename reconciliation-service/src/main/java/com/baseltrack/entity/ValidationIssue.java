package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps validation issue persistence data to the reconciliation_schema schema. Table: validation_issues. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="validation_issues",schema="reconciliation_schema")
public class ValidationIssue extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="validation_run_id",nullable=false) private Long validationRunId;
 @Column(name="issue_code",nullable=false,length=100) private String issueCode;
 @Column(columnDefinition="text") private String description;
 @Column(nullable=false) private String status="OPEN";
 @Column(name="assigned_user_id") private Long assignedUserId;
 @Column(name="resolved_at") private Instant resolvedAt;
 @Column(name="resolution_note",columnDefinition="text") private String resolutionNote;

 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getValidationRunId(){return validationRunId;} public void setValidationRunId(Long v){validationRunId=v;}
 public String getIssueCode(){return issueCode;} public void setIssueCode(String v){issueCode=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Long getAssignedUserId(){return assignedUserId;} public void setAssignedUserId(Long v){assignedUserId=v;}
 public String getResolutionNote(){return resolutionNote;} public void setResolutionNote(String v){resolutionNote=v;}
 public Instant getResolvedAt(){return resolvedAt;} public void setResolvedAt(Instant v){resolvedAt=v;}
}
