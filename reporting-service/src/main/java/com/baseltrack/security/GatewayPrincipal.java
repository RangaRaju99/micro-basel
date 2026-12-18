package com.baseltrack.security;

import java.io.Serializable;
import java.util.List;

/**
 * Enforces gateway security or request-boundary behavior.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Applies authentication, authorization, trusted-context, or request checks at this boundary.
 */
public record GatewayPrincipal(
        String userId,
        String username,
        List<String> roles,
        List<String> permissions,
        List<String> bankIds,
        String sessionId) implements Serializable {
}
