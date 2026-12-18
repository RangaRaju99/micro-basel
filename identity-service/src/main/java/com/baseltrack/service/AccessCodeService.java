package com.baseltrack.service;

import com.baseltrack.dto.request.AccessCodeLoginRequest;
import com.baseltrack.dto.request.GenerateAccessCodeBatchRequest;
import com.baseltrack.dto.request.RevokeAccessCodesRequest;
import com.baseltrack.dto.request.VerifyPasswordResetOtpRequest;
import com.baseltrack.dto.response.AccessCodeStatusResponse;
import com.baseltrack.dto.response.GeneratedAccessCodeBatchResponse;
import com.baseltrack.dto.response.LoginResponse;
import com.baseltrack.dto.response.PasswordResetAuthorizationResponse;
import com.baseltrack.entity.AccessCodePurpose;

/** Defines OTP management, authentication, and password-recovery operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface AccessCodeService {
    GeneratedAccessCodeBatchResponse generateBatch(GenerateAccessCodeBatchRequest request, String traceId);
    AccessCodeStatusResponse status(String employeeId, AccessCodePurpose purpose);
    int revokeUnused(RevokeAccessCodesRequest request, String traceId);
    LoginResponse login(AccessCodeLoginRequest request, String traceId);
    PasswordResetAuthorizationResponse verifyPasswordResetOtp(
            VerifyPasswordResetOtpRequest request, String traceId);
}
