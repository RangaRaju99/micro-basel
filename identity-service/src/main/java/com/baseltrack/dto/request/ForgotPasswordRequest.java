package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record ForgotPasswordRequest(@NotBlank(message="Email is required") @Email String email,
                                    @NotBlank(message="Username is required") String username) {}
