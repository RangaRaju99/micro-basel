package com.baseltrack.repository;
import com.baseltrack.entity.DataSubmission;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.List;
/**
 * Provides persistence access for data submission records.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface DataSubmissionRepository extends JpaRepository<DataSubmission,Long>, JpaSpecificationExecutor<DataSubmission>{
 List<DataSubmission> findByBankIdAndReportingPeriod(Long bankId,LocalDate period);
 List<DataSubmission> findBySubmissionStatus(String status);
 long countByBankIdAndSubmissionStatus(Long bankId,String status);
 long countByBankIdAndProcessingStatus(Long bankId,String status);
 @Query("select s from DataSubmission s where s.bankId=:bankId and (:feedId is null or s.dataFeedId=:feedId) and (:period is null or s.reportingPeriod=:period)")
 List<DataSubmission> findForDashboard(@Param("bankId")Long bankId,@Param("feedId")Long feedId,@Param("period")LocalDate period);
}
