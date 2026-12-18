package com.baseltrack.entity; import jakarta.persistence.*; import java.math.BigDecimal; import java.time.Instant;
/**
 * Maps calculation result persistence data to the calculation_schema schema. Table: calculation_results. Database keys and indexes are managed by the service migrations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="calculation_results",schema="calculation_schema")
public class CalculationResult extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="calculation_run_id",nullable=false) private Long calculationRunId;
 @Column(name="result_type",nullable=false,length=50) private String resultType;
 @Column(name="result_value",precision=38,scale=12) private BigDecimal resultValue;
 @Column(name="result_summary",columnDefinition="text") private String resultSummary;
 @Column(nullable=false) private boolean approved;
 @Column(nullable=false) private boolean locked;
 @Version private long version;

 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getCalculationRunId(){return calculationRunId;} public void setCalculationRunId(Long v){calculationRunId=v;}
 public String getResultType(){return resultType;} public void setResultType(String v){resultType=v;}
 public BigDecimal getResultValue(){return resultValue;} public void setResultValue(BigDecimal v){resultValue=v;}
 public String getResultSummary(){return resultSummary;} public void setResultSummary(String v){resultSummary=v;}
 public boolean isApproved(){return approved;} public void setApproved(boolean v){approved=v;}
 public boolean isLocked(){return locked;} public void setLocked(boolean v){locked=v;}

}
