package com.baseltrack.entity;import jakarta.persistence.*;import java.time.Instant;/**
 * Maps ingestion records to the ingestion_schema schema.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Persists service-owned ingestion state and inherited audit metadata.
 */
@Entity @Table(name="ingestion_records")public class IngestionRecord extends BaseEntity {@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;@Column(nullable=false)private String name;@Column(nullable=false)private String status="ACTIVE";protected IngestionRecord(){}public IngestionRecord(String name){this.name=name;}public Long getId(){return id;}public String getName(){return name;}public void setName(String n){name=n;}public String getStatus(){return status;}}
