package com.baseltrack.repository; import com.baseltrack.entity.CodeMaster; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
/**
 * Provides persistence access for code master records.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface CodeMasterRepository extends JpaRepository<CodeMaster,Long>{Optional<CodeMaster> findByCodeTypeAndCodeValue(String type,String value);}
