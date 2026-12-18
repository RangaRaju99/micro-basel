package com.baseltrack.repository; import com.baseltrack.entity.ReportRequest; import org.springframework.data.jpa.repository.JpaRepository; import java.time.LocalDate; import java.util.List;
/**
 * Provides persistence access for report request records.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface ReportRequestRepository extends JpaRepository<ReportRequest,Long>{
 List<ReportRequest> findByBankIdAndReportingPeriod(Long bankId,LocalDate period);
 List<ReportRequest> findByBankIdOrderByCreatedAtDesc(Long bankId);
 long countByBankId(Long bankId);
 long countByBankIdAndStatus(Long bankId,String status);
}
