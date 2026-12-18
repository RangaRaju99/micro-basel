package com.baseltrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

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
public record InternalNotificationEventRequest(
        @NotBlank(message = "Event ID is required") String eventId,
        @Positive(message = "Bank ID must be positive") Long bankId,
        Long recipientUserId,
        String recipientRole,
        @NotBlank(message = "Notification type is required") String notificationType,
        @NotBlank(message = "Message is required") String message,
        String relatedEntity,
        String relatedEntityId) {
}
