package com.baseltrack.repository; import com.baseltrack.entity.SupportingDocument; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
/**
 * Provides persistence access for supporting document records.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface SupportingDocumentRepository extends JpaRepository<SupportingDocument,Long>{List<SupportingDocument> findByReportId(Long id);}
