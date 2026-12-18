package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps validation run persistence data to the reconciliation_schema schema. Table: validation_runs. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="validation_runs",schema="reconciliation_schema")
public class ValidationRun extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="data_quality_file_id",nullable=false) private Long dataQualityFileId;
 @Column(name="rule_version",length=100) private String ruleVersion;
 @Column(nullable=false) private String status;
 @Column(name="started_at",nullable=false) private Instant startedAt=Instant.now();
 @Column(name="ended_at") private Instant endedAt;
 @Column(name="failure_details",columnDefinition="text") private String failureDetails;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getDataQualityFileId(){return dataQualityFileId;} public void setDataQualityFileId(Long v){dataQualityFileId=v;}
 public String getRuleVersion(){return ruleVersion;} public void setRuleVersion(String v){ruleVersion=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Instant getStartedAt(){return startedAt;} public Instant getEndedAt(){return endedAt;} public void setEndedAt(Instant v){endedAt=v;}
 public String getFailureDetails(){return failureDetails;} public void setFailureDetails(String v){failureDetails=v;}
}
