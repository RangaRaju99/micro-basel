package com.baseltrack.service;
import com.baseltrack.dto.response.SessionValidationResponse;
import com.baseltrack.dto.request.EmployeeEligibilityRequest;
import com.baseltrack.dto.response.EmployeeEligibilityResponse;
import java.util.UUID;
public interface InternalIdentityService {
    SessionValidationResponse sessionValid(UUID sessionId, String userId);
    EmployeeEligibilityResponse employeeEligible(EmployeeEligibilityRequest request);
}
