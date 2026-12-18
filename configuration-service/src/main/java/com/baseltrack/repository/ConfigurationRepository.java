package com.baseltrack.repository;import com.baseltrack.entity.ConfigurationRecord;import org.springframework.data.jpa.repository.JpaRepository;/**
 * Provides persistence access for configuration records.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ConfigurationRepository extends JpaRepository<ConfigurationRecord,Long>{}
