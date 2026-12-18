package com.baseltrack.mapper;

import com.baseltrack.dto.request.DqRequests;
import com.baseltrack.dto.response.DqResponses;
import com.baseltrack.entity.ValidationRule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps validation rule data between application representations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ValidationRuleMapper {
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", source = "ruleCode")
    @Mapping(target = "name", source = "ruleName")
    @Mapping(target = "ruleDefinition", source = "ruleDefinition")
    @Mapping(target = "version", constant = "1")
    @Mapping(target = "status", constant = "ACTIVE")
    ValidationRule toEntity(DqRequests.CreateRuleRequest request);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "code", ignore = true)
    @Mapping(target = "name", ignore = true)
    @Mapping(target = "version", ignore = true)
    @Mapping(target = "status", expression = "java(com.baseltrack.enums.ValidationRuleStatus.valueOf(request.status()).name())")
    void update(DqRequests.UpdateRuleRequest request, @MappingTarget ValidationRule rule);

    @Mapping(target = "status", expression = "java(com.baseltrack.enums.ValidationRuleStatus.valueOf(rule.getStatus()).name())")
    DqResponses.RuleResponse toResponse(ValidationRule rule);

    List<DqResponses.RuleResponse> toResponses(List<ValidationRule> rules);
}
