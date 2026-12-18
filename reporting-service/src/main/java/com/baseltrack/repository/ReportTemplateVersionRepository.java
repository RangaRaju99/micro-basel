package com.baseltrack.repository; import com.baseltrack.entity.ReportTemplateVersion; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
/**
 * Provides persistence access for report template version records.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ReportTemplateVersionRepository extends JpaRepository<ReportTemplateVersion,Long>{List<ReportTemplateVersion> findByTemplateIdOrderByVersionDesc(Long id);}
