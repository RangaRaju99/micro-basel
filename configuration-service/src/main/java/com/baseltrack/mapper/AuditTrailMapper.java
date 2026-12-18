package com.baseltrack.mapper;

import com.baseltrack.dto.response.AuditTrailResponse;
import com.baseltrack.entity.AuditTrail;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps audit trail data between application representations.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface AuditTrailMapper {
    @Mapping(target = "auditId", source = "id")
    @Mapping(target = "moduleName", source = "module")
    @Mapping(target = "eventTimestamp", source = "createdAt")
    AuditTrailResponse toResponse(AuditTrail auditTrail);

    List<AuditTrailResponse> toResponses(List<AuditTrail> auditTrails);
}
