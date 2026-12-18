package com.baseltrack.service;
import com.baseltrack.dto.response.SessionValidationResponse;
import com.baseltrack.dto.request.EmployeeEligibilityRequest;
import com.baseltrack.dto.response.EmployeeEligibilityResponse;
import java.util.UUID;
/**
 * Defines or coordinates internal identity business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface InternalIdentityService {
    SessionValidationResponse sessionValid(UUID sessionId, String userId);
    EmployeeEligibilityResponse employeeEligible(EmployeeEligibilityRequest request);
}
