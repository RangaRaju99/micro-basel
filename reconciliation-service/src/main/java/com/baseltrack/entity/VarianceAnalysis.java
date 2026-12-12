package com.baseltrack.entity; import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant;
@Entity @Table(name="variance_analysis",schema="reconciliation_schema")
public class VarianceAnalysis {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="reconciliation_run_id",nullable=false) private Long reconciliationRunId;
 @Column(name="analysis_reference") private String analysisReference;
 @Column(name="variance_amount",precision=38,scale=12) private BigDecimal varianceAmount;
 @Column(columnDefinition="text") private String explanation;
 @Column(nullable=false,length=30) private String status;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getReconciliationRunId(){return reconciliationRunId;} public void setReconciliationRunId(Long v){reconciliationRunId=v;}
 public String getAnalysisReference(){return analysisReference;} public void setAnalysisReference(String v){analysisReference=v;}
 public BigDecimal getVarianceAmount(){return varianceAmount;} public void setVarianceAmount(BigDecimal v){varianceAmount=v;}
 public String getExplanation(){return explanation;} public void setExplanation(String v){explanation=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
 public Instant getCreatedAt(){return createdAt;}
}
