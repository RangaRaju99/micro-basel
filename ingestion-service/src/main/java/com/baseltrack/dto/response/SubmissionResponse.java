package com.baseltrack.dto.response;
import java.time.*;
public record SubmissionResponse(Long id,Long bankId,Long dataFeedId,LocalDate reportingPeriod,String originalFileName,
 Long fileSize,String contentType,String checksum,String submissionStatus,String processingStatus,
 String validationStatus,String malwareScanStatus,Integer recordCount,int retryCount,Instant createdAt,Instant updatedAt){}
