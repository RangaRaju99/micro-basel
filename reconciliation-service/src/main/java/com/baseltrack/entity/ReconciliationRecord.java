package com.baseltrack.entity;import jakarta.persistence.*;import java.time.Instant;/**
 * Maps reconciliation records to the reconciliation_schema schema.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Persists service-owned reconciliation state and inherited audit metadata.
 */
@Entity @Table(name="reconciliation_records")public class ReconciliationRecord extends BaseEntity {@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;@Column(nullable=false)private String name;@Column(nullable=false)private String status="ACTIVE";protected ReconciliationRecord(){}public ReconciliationRecord(String name){this.name=name;}public Long getId(){return id;}public String getName(){return name;}public void setName(String n){name=n;}public String getStatus(){return status;}}
