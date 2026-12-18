package com.baseltrack.dto.response;import java.time.Instant;/**
 * Models notification data exchanged by the application.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record NotificationResponse(Long id,String name,String status,Instant createdAt){}
