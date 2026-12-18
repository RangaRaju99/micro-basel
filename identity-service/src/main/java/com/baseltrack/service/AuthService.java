package com.baseltrack.service;
import com.baseltrack.dto.request.*; import com.baseltrack.dto.response.*;
import com.baseltrack.entity.User;
import java.util.UUID;
/**
 * Defines or coordinates authentication business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface AuthService {
 LoginResponse login(LoginRequest request,String traceId);
 LoginResponse loginAfterOtp(User user,String traceId);
 MessageResponse logout(UUID sessionId,String traceId);
 TokenResponse refresh(RefreshTokenRequest request,String traceId);
 MessageResponse forgotPassword(ForgotPasswordRequest request,String traceId);
 ResetTokenResponse validateResetToken(ResetTokenRequest request,String traceId);
 MessageResponse resetPassword(ResetPasswordRequest request,String traceId);
 MessageResponse changePassword(ChangePasswordRequest request,String traceId);
}
