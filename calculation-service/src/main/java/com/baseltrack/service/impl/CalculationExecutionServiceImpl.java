package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CalculationRequests.FullCalculationRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationExecutionResponse;
import com.baseltrack.entity.CalculationBatch;
import com.baseltrack.entity.CalculationBatchModule;
import com.baseltrack.enums.CalculationModule;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.mapper.CalculationBatchMapper;
import com.baseltrack.repository.CalculationBatchModuleRepository;
import com.baseltrack.repository.CalculationBatchRepository;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationExecutionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.slf4j.MDC;

import java.util.List;
import java.util.HashSet;

/**
 * Implements calculation execution business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
@Slf4j
public class CalculationExecutionServiceImpl implements CalculationExecutionService {
    private final CalculationBatchRepository batches;
    private final CalculationBatchModuleRepository batchModules;
    private final CalculationBatchMapper mapper;

    public CalculationExecutionServiceImpl(
            CalculationBatchRepository batches,
            CalculationBatchModuleRepository batchModules,
            CalculationBatchMapper mapper) {
        this.batches = batches;
        this.batchModules = batchModules;
        this.mapper = mapper;
    }

    /**
     * Creates a calculation batch and per-module outcomes for the requested period.
     * Eligibility is currently blocked until the required dependency is available.
     *
     * @param request bank, reporting period, and calculation modules
     * @return persisted batch and module outcomes
     * @throws InvalidRequestException when the request contains duplicate modules
     */
    @Override
    @Transactional
    public CalculationExecutionResponse executeFull(FullCalculationRequest request) {
        Long bankId = CalculationPrincipalAccess.requireBank(request.bankId());
        Long actorId = CalculationPrincipalAccess.requireActorId();
        List<CalculationModule> requestedModules = request.modules().stream()
                .map(CalculationModule::fromRequest)
                .toList();
        if (new HashSet<>(requestedModules).size() != requestedModules.size()) {
            throw new InvalidRequestException("Calculation modules must be unique");
        }
        CalculationBatch batch = new CalculationBatch();
        batch.setBankId(bankId);
        batch.setReportingPeriod(request.reportingPeriod());
        batch.setStatus("BLOCKED");
        batch.setFailureReason(CalculationExecutionSupport.ELIGIBILITY_BLOCKER);
        batch.setCreatedByUserId(actorId);
        batch.setCorrelationId(MDC.get("traceId"));
        CalculationBatch savedBatch = batches.save(batch);
        List<CalculationBatchModule> outcomes = requestedModules.stream()
                .map(module -> {
                    CalculationBatchModule outcome = new CalculationBatchModule();
                    outcome.setBatchId(savedBatch.getId());
                    outcome.setModuleType(module.name());
                    outcome.setStatus("BLOCKED");
                    outcome.setBlockerReason(CalculationExecutionSupport.ELIGIBILITY_BLOCKER);
                    return outcome;
                })
                .toList();
        batchModules.saveAll(outcomes);
        log.info("CALCULATION_EXECUTION_RECORDED batchId={} bankId={} reportingPeriod={} modules={} outcome=BLOCKED",
                savedBatch.getId(), bankId, savedBatch.getReportingPeriod(), outcomes.size());
        return mapper.toExecutionResponse(savedBatch, outcomes);
    }
}
