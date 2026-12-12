package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record IngestionScheduleUpdateRequest(@NotBlank @Pattern(regexp="DAILY|WEEKLY|MONTHLY") String frequency,
 @NotBlank @Pattern(regexp="([01][0-9]|2[0-3]):[0-5][0-9]") String executionTime,
 @NotBlank @Pattern(regexp="ACTIVE|PAUSED|INACTIVE") String status){}
