package com.baseltrack.entity; import jakarta.persistence.*; import java.math.BigDecimal;
@Entity @Table(name="liquidity_results",schema="calculation_schema")
public class LiquidityResult extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="calculation_run_id",nullable=false) private Long calculationRunId;
 @Column(name="liquidity_value",precision=38,scale=12) private BigDecimal liquidityValue;
 @Column(name="liquidity_ratio",precision=20,scale=8) private BigDecimal liquidityRatio;
 @Version private long version;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getCalculationRunId(){return calculationRunId;} public void setCalculationRunId(Long v){calculationRunId=v;}
 public BigDecimal getLiquidityValue(){return liquidityValue;} public void setLiquidityValue(BigDecimal v){liquidityValue=v;}
 public BigDecimal getLiquidityRatio(){return liquidityRatio;} public void setLiquidityRatio(BigDecimal v){liquidityRatio=v;}
}
