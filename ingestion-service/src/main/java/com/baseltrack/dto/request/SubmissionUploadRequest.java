package com.baseltrack.dto.request;
import jakarta.validation.constraints.*;
import java.time.LocalDate;
import java.util.Map;
public record SubmissionUploadRequest(@Positive Long sourceSystemId,@Positive Long feedId,
 @NotNull LocalDate reportingPeriod,@Size(max=255) String fileName,
 Map<String,Object> fileMetadata){}
