package com.baseltrack.repository; import com.baseltrack.entity.ModuleMaster; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
/**
 * Provides persistence access for module master records.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ModuleMasterRepository extends JpaRepository<ModuleMaster,Long>{Optional<ModuleMaster> findByCode(String code);}
