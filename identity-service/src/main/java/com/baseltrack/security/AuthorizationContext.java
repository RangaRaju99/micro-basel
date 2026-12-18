package com.baseltrack.security;
import java.util.List;
/**
 * Enforces authorization context security or request-boundary behavior.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Applies authentication, authorization, trusted-context, or request checks at this boundary.
 */
public record AuthorizationContext(String role,List<String> permissions,List<String> bankIds) {}
