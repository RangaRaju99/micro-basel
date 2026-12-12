package com.baseltrack.mapper;

import com.baseltrack.dto.response.CalculationResponses.CalculationAuditEntryResponse;
import com.baseltrack.entity.CalculationHistory;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CalculationHistoryMapper {
    CalculationAuditEntryResponse toResponse(CalculationHistory history);

    List<CalculationAuditEntryResponse> toResponses(List<CalculationHistory> history);
}
