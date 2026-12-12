package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record ModuleUpdateRequest(@NotBlank @Size(max=200) String moduleName,
 @Size(max=500) String moduleDescription,
 @NotBlank @Pattern(regexp="ACTIVE|INACTIVE") String status) {}
