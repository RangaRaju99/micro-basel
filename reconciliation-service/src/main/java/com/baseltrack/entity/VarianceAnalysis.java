package com.baseltrack.entity; import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant;
/**
 * Maps variance analysis persistence data to the reconciliation_schema schema. Table: variance_analysis. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="variance_analysis",schema="reconciliation_schema")
public class VarianceAnalysis extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="reconciliation_run_id",nullable=false) private Long reconciliationRunId;
 @Column(name="analysis_reference") private String analysisReference;
 @Column(name="variance_amount",precision=38,scale=12) private BigDecimal varianceAmount;
 @Column(columnDefinition="text") private String explanation;
 @Column(nullable=false,length=30) private String status;

 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getReconciliationRunId(){return reconciliationRunId;} public void setReconciliationRunId(Long v){reconciliationRunId=v;}
 public String getAnalysisReference(){return analysisReference;} public void setAnalysisReference(String v){analysisReference=v;}
 public BigDecimal getVarianceAmount(){return varianceAmount;} public void setVarianceAmount(BigDecimal v){varianceAmount=v;}
 public String getExplanation(){return explanation;} public void setExplanation(String v){explanation=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}

}
