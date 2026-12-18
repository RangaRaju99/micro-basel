package com.baseltrack.repository;
import com.baseltrack.entity.IngestionSchedule;
import org.springframework.data.jpa.repository.*;
import java.util.List;
/**
 * Provides persistence access for ingestion schedule records.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface IngestionScheduleRepository extends JpaRepository<IngestionSchedule,Long>, JpaSpecificationExecutor<IngestionSchedule>{List<IngestionSchedule> findByStatus(String status);}
