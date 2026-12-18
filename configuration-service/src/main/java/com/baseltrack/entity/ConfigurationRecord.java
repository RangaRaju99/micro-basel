package com.baseltrack.entity;import jakarta.persistence.*;import java.time.Instant;/**
 * Maps configuration records to the configuration_schema schema.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Persists service-owned configuration state and inherited audit metadata.
 */
@Entity @Table(name="configuration_records")public class ConfigurationRecord extends BaseEntity {@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;@Column(nullable=false)private String name;@Column(nullable=false)private String status="ACTIVE";protected ConfigurationRecord(){}public ConfigurationRecord(String name){this.name=name;}public Long getId(){return id;}public String getName(){return name;}public void setName(String n){name=n;}public String getStatus(){return status;}}
