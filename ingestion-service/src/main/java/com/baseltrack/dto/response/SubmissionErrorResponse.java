package com.baseltrack.dto.response;
import java.time.Instant;
public record SubmissionErrorResponse(Long id,Long submissionId,Integer rowNumber,String fieldName,String errorCode,String message,Instant createdAt){}
