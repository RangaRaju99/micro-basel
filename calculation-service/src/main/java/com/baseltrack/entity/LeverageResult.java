package com.baseltrack.entity; import jakarta.persistence.*; import java.math.BigDecimal;
/**
 * Maps leverage result persistence data to the calculation_schema schema. Table: leverage_results. Database keys and indexes are managed by the service migrations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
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
