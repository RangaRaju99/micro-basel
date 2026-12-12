package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record DataFeedRequest(@NotBlank @Size(max=100) String feedCode,
 @NotBlank @Size(max=200) String feedName,@Positive Long sourceSystemId,
 @Size(max=100) String feedType,@Pattern(regexp="(?i)CSV|XML|JSON|XLSX") String fileFormat,
 @NotBlank @Pattern(regexp="ACTIVE|INACTIVE") String status){}
