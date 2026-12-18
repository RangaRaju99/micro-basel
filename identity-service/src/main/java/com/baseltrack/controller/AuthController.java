package com.baseltrack.controller;
import com.baseltrack.dto.request.*;import com.baseltrack.dto.response.*;import com.baseltrack.response.ApiResponse;import com.baseltrack.service.AuthService;import com.baseltrack.util.ResponseUtil;import jakarta.validation.Valid;import org.springframework.http.ResponseEntity;import org.springframework.web.bind.annotation.*;
/**
 * Exposes HTTP endpoints for authentication operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Validates transport input and delegates business processing to the service layer.
 */
@RestController @RequestMapping("/api/auth") public class AuthController{private final AuthService service;public AuthController(AuthService s){service=s;}
 @PostMapping({"/login","/login/password"}) public ResponseEntity<ApiResponse<?>> login(@Valid @RequestBody LoginRequest r,@RequestHeader("X-Correlation-Id")String trace){return ResponseUtil.ok(new ApiResponse<>(true,"Login successful","LOGIN_SUCCESS",service.login(r,trace),null,200,null,null,trace));}
 @PostMapping("/logout") public ResponseEntity<ApiResponse<?>> logout(@Valid @RequestBody LogoutRequest r,@RequestHeader("X-Correlation-Id")String trace){return ResponseUtil.ok(new ApiResponse<>(true,"Logout successful","LOGOUT_SUCCESS",service.logout(r.sessionId(),trace),null,200,null,null,trace));}
 @PostMapping("/refresh-token") public ResponseEntity<ApiResponse<?>> refresh(@Valid @RequestBody RefreshTokenRequest r,@RequestHeader("X-Correlation-Id")String trace){return ResponseUtil.ok(new ApiResponse<>(true,"Token refreshed","TOKEN_REFRESHED",service.refresh(r,trace),null,200,null,null,trace));}
 @PostMapping("/forgot-password") public ResponseEntity<ApiResponse<?>> forgot(@Valid @RequestBody ForgotPasswordRequest r,@RequestHeader("X-Correlation-Id")String trace){return ResponseUtil.ok(new ApiResponse<>(true,"Continue with an administrator-issued password-reset OTP","PASSWORD_RESET_OTP_REQUIRED",service.forgotPassword(r,trace),null,200,null,null,trace));}
 @PostMapping("/reset-password/validate") public ResponseEntity<ApiResponse<?>> validate(@Valid @RequestBody ResetTokenRequest r,@RequestHeader("X-Correlation-Id")String trace){return ResponseUtil.ok(new ApiResponse<>(true,"Reset token is valid","RESET_TOKEN_VALID",service.validateResetToken(r,trace),null,200,null,null,trace));}
 @PostMapping("/reset-password") public ResponseEntity<ApiResponse<?>> reset(@Valid @RequestBody ResetPasswordRequest r,@RequestHeader("X-Correlation-Id")String trace){return ResponseUtil.ok(new ApiResponse<>(true,"Password reset successful","PASSWORD_RESET_SUCCESS",service.resetPassword(r,trace),null,200,null,null,trace));}
 @PostMapping("/change-password") public ResponseEntity<ApiResponse<?>> change(@Valid @RequestBody ChangePasswordRequest r,@RequestHeader("X-Correlation-Id")String trace){return ResponseUtil.ok(new ApiResponse<>(true,"Password changed","PASSWORD_CHANGED",service.changePassword(r,trace),null,200,null,null,trace));}
}
