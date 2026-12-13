package com.baseltrack.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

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
