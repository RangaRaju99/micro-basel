package com.baseltrack.repository;
import com.baseltrack.entity.AuditOutbox;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
/**
 * Provides persistence access for audit outbox records.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface AuditOutboxRepository extends JpaRepository<AuditOutbox,Long>{
 List<AuditOutbox> findTop50ByStatusInAndNextAttemptAtLessThanEqual(List<String> statuses,Instant nextAttemptAt);
}
