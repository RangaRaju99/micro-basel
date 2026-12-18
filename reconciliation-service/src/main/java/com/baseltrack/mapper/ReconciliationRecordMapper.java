package com.baseltrack.mapper;

import com.baseltrack.dto.request.CreateReconciliationRequest;
import com.baseltrack.dto.response.ReconciliationResponse;
import com.baseltrack.entity.ReconciliationRecord;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ObjectFactory;
import org.mapstruct.ReportingPolicy;

import java.util.List;

/**
 * Maps reconciliation record data between application representations.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Centralizes conversion between domain and transport data.
 */
@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface ReconciliationRecordMapper {
    @BeanMapping(ignoreByDefault = true)
    @Mapping(target = "name", source = "name")
    ReconciliationRecord toEntity(CreateReconciliationRequest request);

    ReconciliationResponse toResponse(ReconciliationRecord record);

    List<ReconciliationResponse> toResponses(List<ReconciliationRecord> records);

    @ObjectFactory
    default ReconciliationRecord createRecord(CreateReconciliationRequest request) {
        return new ReconciliationRecord(request.name());
    }
}
