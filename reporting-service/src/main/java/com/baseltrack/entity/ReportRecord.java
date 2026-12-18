package com.baseltrack.entity;import jakarta.persistence.*;import java.time.Instant;/**
 * Maps report records to the reporting_schema schema.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Persists service-owned report state and inherited audit metadata.
 */
@Entity @Table(name="report_records")public class ReportRecord extends BaseEntity {@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;@Column(nullable=false)private String name;@Column(nullable=false)private String status="ACTIVE";protected ReportRecord(){}public ReportRecord(String name){this.name=name;}public Long getId(){return id;}public String getName(){return name;}public void setName(String n){name=n;}public String getStatus(){return status;}}
