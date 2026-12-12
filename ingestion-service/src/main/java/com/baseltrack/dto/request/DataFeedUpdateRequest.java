package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
public record DataFeedUpdateRequest(@NotBlank @Size(max=200) String feedName,
 @Size(max=100) String feedType,@Pattern(regexp="(?i)CSV|XML|JSON|XLSX") String fileFormat,
 @NotBlank @Pattern(regexp="ACTIVE|INACTIVE") String status){}
