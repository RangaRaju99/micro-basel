package com.baseltrack.dto.response;

/**
 * Models internal notification event data exchanged by the application.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record InternalNotificationEventResponse(
        Long notificationId,
        String eventId,
        String persistenceStatus,
        String deliveryStatus,
        boolean duplicate) {
}
