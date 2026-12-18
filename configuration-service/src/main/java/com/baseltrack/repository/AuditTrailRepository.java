package com.baseltrack.repository; import com.baseltrack.entity.AuditTrail; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
/**
 * Provides persistence access for audit trail records.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface AuditTrailRepository extends JpaRepository<AuditTrail,Long>{Optional<AuditTrail> findByEventId(java.util.UUID eventId);}
