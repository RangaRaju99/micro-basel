package com.baseltrack.repository;
import com.baseltrack.entity.DataFeed;
import org.springframework.data.jpa.repository.*;
import java.util.*;
/**
 * Provides persistence access for data feed records.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface DataFeedRepository extends JpaRepository<DataFeed,Long>, JpaSpecificationExecutor<DataFeed>{Optional<DataFeed> findByCode(String code); List<DataFeed> findBySourceSystemId(Long id); long countByStatus(String status);}
