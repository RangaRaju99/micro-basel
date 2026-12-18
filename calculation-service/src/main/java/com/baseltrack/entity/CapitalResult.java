package com.baseltrack.entity; import jakarta.persistence.*; import java.math.BigDecimal;
/**
 * Maps capital result persistence data to the calculation_schema schema. Table: capital_results. Database keys and indexes are managed by the service migrations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="capital_results",schema="calculation_schema")
public class CapitalResult extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="calculation_run_id",nullable=false) private Long calculationRunId;
 @Column(name="tier1_capital",precision=38,scale=12) private BigDecimal tier1Capital;
 @Column(name="total_capital",precision=38,scale=12) private BigDecimal totalCapital;
 @Column(name="capital_ratio",precision=20,scale=8) private BigDecimal capitalRatio;
 @Version private long version;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getCalculationRunId(){return calculationRunId;} public void setCalculationRunId(Long v){calculationRunId=v;}
 public BigDecimal getTier1Capital(){return tier1Capital;} public void setTier1Capital(BigDecimal v){tier1Capital=v;}
 public BigDecimal getTotalCapital(){return totalCapital;} public void setTotalCapital(BigDecimal v){totalCapital=v;}
 public BigDecimal getCapitalRatio(){return capitalRatio;} public void setCapitalRatio(BigDecimal v){capitalRatio=v;}
}
