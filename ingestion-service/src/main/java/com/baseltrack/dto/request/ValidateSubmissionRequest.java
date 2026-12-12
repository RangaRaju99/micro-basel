package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record ValidateSubmissionRequest(@NotBlank @Pattern(regexp="STRUCTURAL|CSV_STRUCTURE") String validationType){}
