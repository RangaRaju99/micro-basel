package com.baseltrack.mapper;

import com.baseltrack.dto.response.SubmissionErrorResponse;
import com.baseltrack.entity.SubmissionError;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps submission error data between application representations.
 *
 * Module: Data Ingestion Service
 *
 * Module Owner(s): Bhavya, Yogapriya
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SubmissionErrorMapper {
    SubmissionErrorResponse toResponse(SubmissionError error);

    List<SubmissionErrorResponse> toResponses(List<SubmissionError> errors);
}
