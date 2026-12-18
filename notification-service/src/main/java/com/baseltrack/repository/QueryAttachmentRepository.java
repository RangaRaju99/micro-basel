package com.baseltrack.repository; import com.baseltrack.entity.QueryAttachment; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
/**
 * Provides persistence access for query attachment records.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface QueryAttachmentRepository extends JpaRepository<QueryAttachment,Long>{List<QueryAttachment> findByQueryId(Long id);}
