package com.baseltrack.util;

/**
 * Provides header behavior in the Regulatory Reporting & Workflow Service module.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Keeps header responsibilities within the Regulatory Reporting & Workflow Service boundary.
 */
public final class HeaderConstants {
    private HeaderConstants() {
    }

    public static final String USER_ID = "X-User-Id";
    public static final String USERNAME = "X-Username";
    public static final String ROLES = "X-Roles";
    public static final String PERMISSIONS = "X-Permissions";
    public static final String BANK_IDS = "X-Bank-Ids";
    public static final String SESSION_ID = "X-Session-Id";
    public static final String CORRELATION_ID = "X-Correlation-Id";
    public static final String CALLER_SERVICE = "X-Caller-Service";
    public static final String INTERNAL_TARGET = "X-Internal-Target";
    public static final String INTERNAL_TIMESTAMP = "X-Internal-Timestamp";
    public static final String INTERNAL_NONCE = "X-Internal-Nonce";
    public static final String INTERNAL_SIGNATURE = "X-Internal-Signature";
}
