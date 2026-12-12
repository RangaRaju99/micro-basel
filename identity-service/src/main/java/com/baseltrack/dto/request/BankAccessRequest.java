package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
import java.util.List;
public record BankAccessRequest(@NotEmpty List<@NotNull @Positive Long> bankIds) {}
