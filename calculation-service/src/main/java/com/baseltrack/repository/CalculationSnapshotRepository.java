package com.baseltrack.repository; import com.baseltrack.entity.CalculationSnapshot; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
/**
 * Provides persistence access for calculation snapshot records.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface CalculationSnapshotRepository extends JpaRepository<CalculationSnapshot,Long>{List<CalculationSnapshot> findByCalculationRunId(Long id);}
