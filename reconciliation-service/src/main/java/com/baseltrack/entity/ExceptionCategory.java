package com.baseltrack.entity; import jakarta.persistence.*;
/**
 * Maps exception category persistence data to the reconciliation_schema schema. Table: exception_categories. Database keys and indexes are managed by the service migrations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="exception_categories",schema="reconciliation_schema") public class ExceptionCategory extends BaseEntity {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(nullable=false,unique=true,length=100) private String code; @Column(nullable=false,length=200) private String name; @Column(nullable=false) private String status="ACTIVE"; public Long getId(){return id;} public void setId(Long v){id=v;} public String getCode(){return code;} public void setCode(String v){code=v;} public String getName(){return name;} public void setName(String v){name=v;} public String getStatus(){return status;} public void setStatus(String v){status=v;}}
