package com.baseltrack.repository; import com.baseltrack.entity.QueryClarification; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
/**
 * Provides persistence access for query clarification records.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface QueryClarificationRepository extends JpaRepository<QueryClarification,Long>{List<QueryClarification> findByQueryId(Long id);}
