package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record ModuleRequest(@NotBlank @Size(max=100) String moduleCode,
 @NotBlank @Size(max=200) String moduleName,
 @Size(max=500) String moduleDescription,
 @NotBlank @Pattern(regexp="ACTIVE|INACTIVE") String status) {}
