package com.baseltrack.entity;
import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps configuration history persistence data to the configuration_schema schema. Table: configuration_history. Database keys and indexes are managed by the service migrations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="configuration_history",schema="configuration_schema")
public class ConfigurationHistory extends BaseEntity {@Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id; @Column(name="configuration_id",nullable=false) private Long configurationId; @Column(name="old_value",columnDefinition="text") private String oldValue; @Column(name="new_value",columnDefinition="text") private String newValue; @Column(name="changed_by",nullable=false,length=100) private String changedBy; @Column(name="changed_at",nullable=false) private Instant changedAt=Instant.now(); public Long getId(){return id;} public Long getConfigurationId(){return configurationId;} public void setConfigurationId(Long v){configurationId=v;} public String getOldValue(){return oldValue;} public void setOldValue(String v){oldValue=v;} public String getNewValue(){return newValue;} public void setNewValue(String v){newValue=v;} public String getChangedBy(){return changedBy;} public void setChangedBy(String v){changedBy=v;} public Instant getChangedAt(){return changedAt;} }
