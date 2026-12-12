package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record SourceSystemRequest(@NotBlank @Size(max=100) String sourceSystemCode,
 @NotBlank @Size(max=200) String sourceSystemName,@Size(max=100) String sourceType,
 @Size(max=1000) String description,@NotBlank @Pattern(regexp="ACTIVE|INACTIVE") String status){}
