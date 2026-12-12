package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record CodeMasterUpdateRequest(@NotBlank @Size(max=100) String codeValue,
 @Size(max=500) String codeDescription,
 @NotBlank @Pattern(regexp="ACTIVE|INACTIVE") String status) {}
