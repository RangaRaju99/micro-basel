package com.baseltrack.dto.request;
import jakarta.validation.constraints.NotBlank;
public record ResetTokenRequest(@NotBlank(message="Reset token is required") String token) {}
