package com.baseltrack.dto.request;
import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequest(
        @NotBlank(message = "Employee ID is required") String employeeId) {
}
