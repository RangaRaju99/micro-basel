package com.baseltrack.entity; import jakarta.persistence.*; import java.math.BigDecimal;
@Entity @Table(name="leverage_results",schema="calculation_schema")
public class LeverageResult extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="calculation_run_id",nullable=false) private Long calculationRunId;
 @Column(name="leverage_exposure",precision=38,scale=12) private BigDecimal leverageExposure;
 @Column(name="leverage_ratio",precision=20,scale=8) private BigDecimal leverageRatio;
 @Version private long version;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getCalculationRunId(){return calculationRunId;} public void setCalculationRunId(Long v){calculationRunId=v;}
 public BigDecimal getLeverageExposure(){return leverageExposure;} public void setLeverageExposure(BigDecimal v){leverageExposure=v;}
 public BigDecimal getLeverageRatio(){return leverageRatio;} public void setLeverageRatio(BigDecimal v){leverageRatio=v;}
}
