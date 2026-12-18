package com.baseltrack.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="code_masters",schema="configuration_schema",uniqueConstraints=@UniqueConstraint(columnNames={"code_type","code_value"}/**
 * Maps code master persistence data to the configuration_schema schema. Table: code_masters. Database keys and indexes are managed by the service migrations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
))
public class CodeMaster extends BaseEntity {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(name="code_type",nullable=false) private String codeType; @Column(name="code_value",nullable=false) private String codeValue; @Column(length=500) private String description; @Column(nullable=false) private String status="ACTIVE";   public Long getId(){return id;} public String getCodeType(){return codeType;} public void setCodeType(String v){codeType=v;} public String getCodeValue(){return codeValue;} public void setCodeValue(String v){codeValue=v;} public String getDescription(){return description;} public void setDescription(String v){description=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}   }
