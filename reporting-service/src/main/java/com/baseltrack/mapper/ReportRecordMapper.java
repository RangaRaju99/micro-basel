package com.baseltrack.mapper;

import com.baseltrack.dto.request.CreateReportRequest;
import com.baseltrack.dto.response.ReportResponse;
import com.baseltrack.entity.ReportRecord;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ObjectFactory;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps report record data between application representations.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ReportRecordMapper {
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    ReportRecord toEntity(CreateReportRequest request);

    ReportResponse toResponse(ReportRecord record);

    List<ReportResponse> toResponses(List<ReportRecord> records);

    @ObjectFactory
    default ReportRecord createRecord(CreateReportRequest request) {
        return new ReportRecord(request.name());
    }
}
