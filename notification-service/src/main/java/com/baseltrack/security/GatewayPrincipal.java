package com.baseltrack.security;

import java.io.Serializable;
import java.util.List;

/**
 * Enforces gateway security or request-boundary behavior.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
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
