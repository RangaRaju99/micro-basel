package com.baseltrack.entity; import jakarta.persistence.*; import java.math.BigDecimal;
/**
 * Maps rwa result persistence data to the calculation_schema schema. Table: rwa_results. Database keys and indexes are managed by the service migrations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="rwa_results",schema="calculation_schema")
public class RwaResult extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="calculation_run_id",nullable=false) private Long calculationRunId;
 @Column(name="exposure_amount",precision=38,scale=12) private BigDecimal exposureAmount;
 @Column(name="risk_weighted_assets",precision=38,scale=12) private BigDecimal riskWeightedAssets;
 @Version private long version;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getCalculationRunId(){return calculationRunId;} public void setCalculationRunId(Long v){calculationRunId=v;}
 public BigDecimal getExposureAmount(){return exposureAmount;} public void setExposureAmount(BigDecimal v){exposureAmount=v;}
 public BigDecimal getRiskWeightedAssets(){return riskWeightedAssets;} public void setRiskWeightedAssets(BigDecimal v){riskWeightedAssets=v;}
}
