package com.baseltrack.entity; import jakarta.persistence.*;
/**
 * Maps validation result persistence data to the reconciliation_schema schema. Table: validation_results. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="validation_results",schema="reconciliation_schema")
public class ValidationResult extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="validation_run_id",nullable=false) private Long validationRunId;
 @Column(name="rule_id",nullable=false) private Long ruleId;
 @Column(name="result_status",nullable=false,length=30) private String resultStatus;
 @Column(length=1000) private String message;
 @Column(name="row_reference",length=200) private String rowReference;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getValidationRunId(){return validationRunId;} public void setValidationRunId(Long v){validationRunId=v;}
 public Long getRuleId(){return ruleId;} public void setRuleId(Long v){ruleId=v;}
 public String getResultStatus(){return resultStatus;} public void setResultStatus(String v){resultStatus=v;}
 public String getMessage(){return message;} public void setMessage(String v){message=v;}
}
