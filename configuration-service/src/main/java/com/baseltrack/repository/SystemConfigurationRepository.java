package com.baseltrack.repository; import com.baseltrack.entity.SystemConfiguration; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
/**
 * Provides persistence access for system configuration records.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface SystemConfigurationRepository extends JpaRepository<SystemConfiguration,Long>{Optional<SystemConfiguration> findByConfigKey(String key);}
