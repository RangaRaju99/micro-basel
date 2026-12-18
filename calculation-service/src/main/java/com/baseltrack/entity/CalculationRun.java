package com.baseltrack.entity; import jakarta.persistence.*; import java.time.*;
/**
 * Maps calculation run persistence data to the calculation_schema schema. Table: calculation_runs. Database keys and indexes are managed by the service migrations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="calculation_runs",schema="calculation_schema")
public class CalculationRun extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="bank_id",nullable=false) private Long bankId;
 @Column(name="reporting_period",nullable=false) private LocalDate reportingPeriod;
 @Column(name="calculation_type",nullable=false,length=50) private String calculationType;
 @Column(name="execution_mode",nullable=false,length=50) private String executionMode;
 @Column(nullable=false,length=30) private String status;
 @Column(name="input_reference") private String inputReference;
 @Column(name="rule_version",length=100) private String ruleVersion;
 @Column(name="started_at") private Instant startedAt;
 @Column(name="ended_at") private Instant endedAt;
 @Column(name="failure_details",columnDefinition="text") private String failureDetails;
 @Column(name="retry_count",nullable=false) private int retryCount;
 @Version private long version;

 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getBankId(){return bankId;} public void setBankId(Long v){bankId=v;}
 public LocalDate getReportingPeriod(){return reportingPeriod;} public void setReportingPeriod(LocalDate v){reportingPeriod=v;}
 public String getCalculationType(){return calculationType;} public void setCalculationType(String v){calculationType=v;}
 public String getExecutionMode(){return executionMode;} public void setExecutionMode(String v){executionMode=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public String getInputReference(){return inputReference;} public void setInputReference(String v){inputReference=v;}
 public String getRuleVersion(){return ruleVersion;} public void setRuleVersion(String v){ruleVersion=v;}
 public Instant getStartedAt(){return startedAt;} public void setStartedAt(Instant v){startedAt=v;}
 public Instant getEndedAt(){return endedAt;} public void setEndedAt(Instant v){endedAt=v;}
 public String getFailureDetails(){return failureDetails;} public void setFailureDetails(String v){failureDetails=v;}
 public int getRetryCount(){return retryCount;} public void setRetryCount(int v){retryCount=v;}
 public long getVersion(){return version;}

}
