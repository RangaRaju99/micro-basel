package com.baseltrack.service;
import com.baseltrack.dto.response.UserDashboardResponse;
/**
 * Defines or coordinates user dashboard business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface UserDashboardService {UserDashboardResponse get(Long bankId);}
