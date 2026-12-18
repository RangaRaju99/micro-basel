package com.baseltrack.repository; import com.baseltrack.entity.QueryStatusHistory; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
/**
 * Provides persistence access for query status history records.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface QueryStatusHistoryRepository extends JpaRepository<QueryStatusHistory,Long>{List<QueryStatusHistory> findByQueryIdOrderByCreatedAtDesc(Long id);}
