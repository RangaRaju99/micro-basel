package com.baseltrack.dto.response;

public record InternalNotificationEventResponse(
        Long notificationId,
        String eventId,
        String persistenceStatus,
        String deliveryStatus,
        boolean duplicate) {
}
