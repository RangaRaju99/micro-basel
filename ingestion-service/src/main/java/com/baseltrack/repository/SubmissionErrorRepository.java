package com.baseltrack.repository;
import com.baseltrack.entity.SubmissionError;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
/**
 * Provides persistence access for submission error records.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface SubmissionErrorRepository extends JpaRepository<SubmissionError,Long>{
 List<SubmissionError> findBySubmissionId(Long id);
 Page<SubmissionError> findBySubmissionId(Long id,Pageable pageable);
}
