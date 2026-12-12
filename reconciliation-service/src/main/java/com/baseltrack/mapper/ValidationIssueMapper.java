package com.baseltrack.mapper;

import com.baseltrack.dto.response.DqResponses;
import com.baseltrack.entity.ValidationIssue;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ValidationIssueMapper {
    @Mapping(target = "status", expression = "java(com.baseltrack.enums.IssueStatus.valueOf(issue.getStatus()).name())")
    @Mapping(target = "createdAt", ignore = true)
    DqResponses.IssueResponse toResponse(ValidationIssue issue);

    List<DqResponses.IssueResponse> toResponses(List<ValidationIssue> issues);
}
