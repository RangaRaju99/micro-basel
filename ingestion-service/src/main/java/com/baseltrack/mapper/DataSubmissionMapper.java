package com.baseltrack.mapper;

import com.baseltrack.dto.response.SubmissionResponse;
import com.baseltrack.entity.DataSubmission;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps data submission data between application representations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface DataSubmissionMapper {
    @org.mapstruct.Mapping(target = "submissionStatus", expression = "java(com.baseltrack.enums.SubmissionStatus.valueOf(submission.getSubmissionStatus()).name())")
    @org.mapstruct.Mapping(target = "processingStatus", expression = "java(com.baseltrack.enums.ProcessingStatus.valueOf(submission.getProcessingStatus()).name())")
    @org.mapstruct.Mapping(target = "validationStatus", expression = "java(com.baseltrack.enums.ValidationStatus.valueOf(submission.getValidationStatus()).name())")
    @org.mapstruct.Mapping(target = "malwareScanStatus", expression = "java(com.baseltrack.enums.FileSecurityStatus.valueOf(submission.getMalwareScanStatus()).name())")
    SubmissionResponse toResponse(DataSubmission submission);

    List<SubmissionResponse> toResponses(List<DataSubmission> submissions);
}
