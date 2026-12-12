package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record SystemConfigurationUpdateRequest(@NotBlank @Size(max=10000) String configValue,
 @Size(max=500) String description) {}
