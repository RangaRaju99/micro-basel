package com.baseltrack.mapper;

import com.baseltrack.dto.response.SubmissionErrorResponse;
import com.baseltrack.entity.SubmissionError;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface SubmissionErrorMapper {
    SubmissionErrorResponse toResponse(SubmissionError error);

    List<SubmissionErrorResponse> toResponses(List<SubmissionError> errors);
}
