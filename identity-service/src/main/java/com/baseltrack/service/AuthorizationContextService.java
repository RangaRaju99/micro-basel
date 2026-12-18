package com.baseltrack.service;
import com.baseltrack.security.AuthorizationContext;
/**
 * Defines or coordinates authorization context business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface AuthorizationContextService {AuthorizationContext forUser(Long userId);}
