package com.baseltrack.repository;

import com.baseltrack.entity.RegulatoryReport;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * Provides persistence access for regulatory report records.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface RegulatoryReportRepository extends JpaRepository<RegulatoryReport, Long> {
    List<RegulatoryReport> findByBankIdAndReportingPeriod(Long bankId, LocalDate period);
    List<RegulatoryReport> findByBankIdOrderByCreatedAtDesc(Long bankId);
    long countByBankId(Long bankId);
    long countByBankIdAndApprovalStatus(Long bankId, String approvalStatus);
    long countByBankIdAndSubmissionStatusIn(Long bankId, List<String> statuses);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select report from RegulatoryReport report where report.id = :id")
    Optional<RegulatoryReport> findByIdForUpdate(@Param("id") Long id);
}
