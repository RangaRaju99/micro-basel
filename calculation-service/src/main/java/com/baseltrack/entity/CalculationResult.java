package com.baseltrack.entity; import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant;
@Entity @Table(name="calculation_results",schema="calculation_schema")
public class CalculationResult {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="calculation_run_id",nullable=false) private Long calculationRunId;
 @Column(name="result_type",nullable=false,length=50) private String resultType;
 @Column(name="result_value",precision=38,scale=12) private BigDecimal resultValue;
 @Column(name="result_summary",columnDefinition="text") private String resultSummary;
 @Column(nullable=false) private boolean approved;
 @Column(nullable=false) private boolean locked;
 @Version private long version;
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getCalculationRunId(){return calculationRunId;} public void setCalculationRunId(Long v){calculationRunId=v;}
 public String getResultType(){return resultType;} public void setResultType(String v){resultType=v;}
 public BigDecimal getResultValue(){return resultValue;} public void setResultValue(BigDecimal v){resultValue=v;}
 public String getResultSummary(){return resultSummary;} public void setResultSummary(String v){resultSummary=v;}
 public boolean isApproved(){return approved;} public void setApproved(boolean v){approved=v;}
 public boolean isLocked(){return locked;} public void setLocked(boolean v){locked=v;}
 public Instant getCreatedAt(){return createdAt;}
}
