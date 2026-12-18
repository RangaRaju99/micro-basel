package com.baseltrack.repository;
import com.baseltrack.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
/**
 * Provides persistence access for notification entity records.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface NotificationEntityRepository extends JpaRepository<Notification,Long>{
    List<Notification> findByRecipientUserIdAndStatus(Long id,String status);
    Optional<Notification> findByRelatedEntityAndRelatedEntityId(String relatedEntity, String relatedEntityId);
}
