package com.baseltrack.controller;

import com.baseltrack.dto.request.InternalNotificationEventRequest;
import com.baseltrack.response.ApiResponse;
import com.baseltrack.service.NotificationService;
import com.baseltrack.util.ResponseUtil;
import io.swagger.v3.oas.annotations.Hidden;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

/**
 * Exposes HTTP endpoints for internal notification operations.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController
@Hidden
public class InternalNotificationController {
    private final NotificationService service;

    public InternalNotificationController(NotificationService service) {
        this.service = service;
    }

    @PostMapping("/internal/notifications/events")
    public ResponseEntity<ApiResponse<?>> createEvent(@Valid @RequestBody InternalNotificationEventRequest request) {
        return ResponseUtil.success(new ApiResponse<>(
                true, "Notification event persisted", "NOTIFICATION_EVENT_PERSISTED",
                service.createEvent(request), null, HttpStatus.CREATED.value(), null, null, null));
    }
}
