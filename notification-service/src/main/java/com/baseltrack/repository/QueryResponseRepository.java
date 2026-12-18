package com.baseltrack.repository; import com.baseltrack.entity.QueryResponse; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
/**
 * Provides persistence access for query response records.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface QueryResponseRepository extends JpaRepository<QueryResponse,Long>{List<QueryResponse> findByQueryIdOrderByCreatedAtDesc(Long id);}
