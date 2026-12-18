package com.baseltrack.repository;
import com.baseltrack.entity.IngestionScheduleRun;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
/**
 * Provides persistence access for ingestion schedule run records.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface IngestionScheduleRunRepository extends JpaRepository<IngestionScheduleRun,Long>{
 List<IngestionScheduleRun> findByScheduleId(Long id);
 Page<IngestionScheduleRun> findByScheduleId(Long id,Pageable pageable);
 long countByStatus(String status);
}
