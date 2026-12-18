package com.baseltrack.entity;import jakarta.persistence.*;import java.time.Instant;/**
 * Maps identity records to the identity_schema schema.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Persists identity state and inherited audit metadata.
 */
@Entity @Table(name="identity_records")public class IdentityRecord extends BaseEntity {@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;@Column(nullable=false)private String name;@Column(nullable=false)private String status="ACTIVE";protected IdentityRecord(){}public IdentityRecord(String name){this.name=name;}public Long getId(){return id;}public String getName(){return name;}public void setName(String n){name=n;}public String getStatus(){return status;}}
