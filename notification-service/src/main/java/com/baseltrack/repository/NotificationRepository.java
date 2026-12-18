package com.baseltrack.repository;
import com.baseltrack.entity.NotificationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
/**
 * Provides persistence access for notification records.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface NotificationRepository extends JpaRepository<NotificationRecord,Long>{}
