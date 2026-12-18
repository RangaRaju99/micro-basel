package com.baseltrack.entity; import jakarta.persistence.*; import java.math.BigDecimal;
/**
 * Maps reconciliation result persistence data to the reconciliation_schema schema. Table: reconciliation_results. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="reconciliation_results",schema="reconciliation_schema")
public class ReconciliationResult extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="reconciliation_run_id",nullable=false) private Long reconciliationRunId;
 @Column(name="item_code",nullable=false,length=100) private String itemCode;
 @Column(name="expected_value",precision=38,scale=12) private BigDecimal expectedValue;
 @Column(name="actual_value",precision=38,scale=12) private BigDecimal actualValue;
 @Column(precision=38,scale=12) private BigDecimal variance;
 @Column(nullable=false,length=30) private String status;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getReconciliationRunId(){return reconciliationRunId;} public void setReconciliationRunId(Long v){reconciliationRunId=v;}
 public String getItemCode(){return itemCode;} public void setItemCode(String v){itemCode=v;}
 public BigDecimal getExpectedValue(){return expectedValue;} public void setExpectedValue(BigDecimal v){expectedValue=v;}
 public BigDecimal getActualValue(){return actualValue;} public void setActualValue(BigDecimal v){actualValue=v;}
 public BigDecimal getVariance(){return variance;} public void setVariance(BigDecimal v){variance=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
