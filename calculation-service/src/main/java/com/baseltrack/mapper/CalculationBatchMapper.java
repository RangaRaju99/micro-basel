package com.baseltrack.mapper;

import com.baseltrack.dto.response.CalculationResponses.CalculationExecutionResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationExecutionSummaryResponse;
import com.baseltrack.dto.response.CalculationResponses.ModuleExecutionResponse;
import com.baseltrack.entity.CalculationBatch;
import com.baseltrack.entity.CalculationBatchModule;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import java.util.List;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.ERROR)
public interface CalculationBatchMapper {
    @Mapping(target = "module", source = "moduleType")
    @Mapping(target = "reason", source = "blockerReason")
    ModuleExecutionResponse toModuleResponse(CalculationBatchModule module);

    List<ModuleExecutionResponse> toModuleResponses(List<CalculationBatchModule> modules);

    @Mapping(target = "calculationBatchId", source = "id")
    @Mapping(target = "executionSummary", ignore = true)
    CalculationExecutionResponse toExecutionResponse(CalculationBatch batch);

    default CalculationExecutionResponse toExecutionResponse(
            CalculationBatch batch,
            List<CalculationBatchModule> modules) {
        CalculationExecutionResponse base = toExecutionResponse(batch);
        return new CalculationExecutionResponse(
                new CalculationExecutionSummaryResponse(
                        batch.getStatus(),
                        batch.getFailureReason(),
                        toModuleResponses(modules)),
                base.calculationBatchId());
    }
}
