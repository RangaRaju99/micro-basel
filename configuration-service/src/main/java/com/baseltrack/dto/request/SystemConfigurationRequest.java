package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record SystemConfigurationRequest(@NotBlank @Size(max=200) String configKey,
 @NotBlank @Size(max=10000) String configValue,
 @Positive Long moduleId,
 @Size(max=500) String description) {}
