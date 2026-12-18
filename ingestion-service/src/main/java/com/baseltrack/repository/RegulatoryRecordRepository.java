package com.baseltrack.repository;
import com.baseltrack.entity.RegulatoryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
/**
 * Provides persistence access for regulatory record records.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface RegulatoryRecordRepository extends JpaRepository<RegulatoryRecord,Long>{
    List<RegulatoryRecord> findByResourceTypeOrderByCreatedAtDesc(String resourceType);
}
