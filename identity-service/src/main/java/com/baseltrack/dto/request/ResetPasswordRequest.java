package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record ResetPasswordRequest(@NotBlank(message="Reset token is required") String token,
                                   @NotBlank(message="New password is required") String newPassword,
                                   @NotBlank(message="Password confirmation is required") String confirmPassword) {}
