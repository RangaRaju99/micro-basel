package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record ActionRequest(@NotBlank @Size(max=1000) String remarks){}
