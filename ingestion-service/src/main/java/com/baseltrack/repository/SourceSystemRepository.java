package com.baseltrack.repository;
import com.baseltrack.entity.SourceSystem;
import org.springframework.data.jpa.repository.*;
import java.util.Optional;
/**
 * Provides persistence access for source system records.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface SourceSystemRepository extends JpaRepository<SourceSystem,Long>, JpaSpecificationExecutor<SourceSystem>{Optional<SourceSystem> findByCode(String code);}
