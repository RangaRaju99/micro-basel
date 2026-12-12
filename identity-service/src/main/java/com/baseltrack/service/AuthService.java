package com.baseltrack.service;
import com.baseltrack.dto.request.*; import com.baseltrack.dto.response.*;
import java.util.UUID;
public interface AuthService {
 LoginResponse login(LoginRequest request,String traceId);
 MessageResponse logout(UUID sessionId,String traceId);
 TokenResponse refresh(RefreshTokenRequest request,String traceId);
 ForgotPasswordResponse forgotPassword(ForgotPasswordRequest request,String traceId);
 ResetTokenResponse validateResetToken(ResetTokenRequest request,String traceId);
 MessageResponse resetPassword(ResetPasswordRequest request,String traceId);
 MessageResponse changePassword(ChangePasswordRequest request,String traceId);
}
