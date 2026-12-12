package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record CodeMasterRequest(@NotBlank @Size(max=100) String codeType,
 @NotBlank @Size(max=100) String codeValue,
 @Size(max=500) String codeDescription,
 @NotBlank @Pattern(regexp="ACTIVE|INACTIVE") String status) {}
