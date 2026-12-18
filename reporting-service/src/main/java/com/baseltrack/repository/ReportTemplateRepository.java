package com.baseltrack.repository;
import com.baseltrack.entity.ReportTemplate;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;
/**
 * Provides persistence access for report template records.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ReportTemplateRepository extends JpaRepository<ReportTemplate,Long>{Optional<ReportTemplate> findByCode(String code);}
