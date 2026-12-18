package com.baseltrack.repository; import com.baseltrack.entity.ConfigurationHistory; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
/**
 * Provides persistence access for configuration history records.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ConfigurationHistoryRepository extends JpaRepository<ConfigurationHistory,Long>{List<ConfigurationHistory> findByConfigurationIdOrderByChangedAtDesc(Long id);}
