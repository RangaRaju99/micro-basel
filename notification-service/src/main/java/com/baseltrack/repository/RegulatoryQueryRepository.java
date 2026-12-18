package com.baseltrack.repository; import com.baseltrack.entity.RegulatoryQuery; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
/**
 * Provides persistence access for regulatory query records.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface RegulatoryQueryRepository extends JpaRepository<RegulatoryQuery,Long>{List<RegulatoryQuery> findByStatus(String status); List<RegulatoryQuery> findByAssignedUserIdAndStatus(Long id,String status);}
