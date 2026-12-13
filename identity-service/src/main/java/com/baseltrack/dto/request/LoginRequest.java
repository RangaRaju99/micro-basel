package com.baseltrack.dto.request;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
public record LoginRequest(@Schema(description="Employee ID used as the login username", example="EMP1001")
                           @NotBlank(message="Employee ID is required") String username,
                           @NotBlank(message="Password is required") String password) {}
