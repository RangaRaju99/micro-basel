package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record BankRequest(@NotBlank @Size(max=30) String bankCode,
 @NotBlank @Size(max=255) String bankName,
 @NotBlank @Size(max=100) String country,
 @NotBlank @Size(max=30) String status) {}
