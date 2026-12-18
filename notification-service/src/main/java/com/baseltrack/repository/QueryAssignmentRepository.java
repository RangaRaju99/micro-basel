package com.baseltrack.repository; import com.baseltrack.entity.QueryAssignment; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
/**
 * Provides persistence access for query assignment records.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface QueryAssignmentRepository extends JpaRepository<QueryAssignment,Long>{List<QueryAssignment> findByQueryId(Long id);}
