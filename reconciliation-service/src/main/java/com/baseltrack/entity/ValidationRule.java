package com.baseltrack.entity; import jakarta.persistence.*;
/**
 * Maps validation rule persistence data to the reconciliation_schema schema. Table: validation_rules. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="validation_rules",schema="reconciliation_schema")
public class ValidationRule extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=100) private String code;
 @Column(nullable=false,length=200) private String name;
 @Column(name="rule_definition",nullable=false,columnDefinition="text") private String ruleDefinition;
 @Column(nullable=false) private int version=1;
 @Column(nullable=false) private String status="ACTIVE";
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getCode(){return code;} public void setCode(String v){code=v;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getRuleDefinition(){return ruleDefinition;} public void setRuleDefinition(String v){ruleDefinition=v;}
 public int getVersion(){return version;} public void setVersion(int v){version=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
