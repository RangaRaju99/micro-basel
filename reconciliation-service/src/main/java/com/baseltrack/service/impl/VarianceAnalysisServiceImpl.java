package com.baseltrack.service.impl;

import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.entity.ReconciliationRun;
import com.baseltrack.entity.VarianceAnalysis;
import com.baseltrack.enums.ReconciliationStatus;
import com.baseltrack.enums.VarianceClassification;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.exception.InvalidStateException;
import com.baseltrack.exception.ReconciliationRunNotFoundException;
import com.baseltrack.exception.VarianceAnalysisNotFoundException;
import com.baseltrack.mapper.VarianceAnalysisMapper;
import com.baseltrack.repository.ReconciliationRunRepository;
import com.baseltrack.repository.VarianceAnalysisRepository;
import com.baseltrack.service.VarianceAnalysisService;
import com.baseltrack.service.WorkflowAuditService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.List;

/** Persists exact, caller-supplied variance values only for completed in-scope runs.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
@Transactional
public class VarianceAnalysisServiceImpl implements VarianceAnalysisService {
    private final ReconciliationRunRepository runs;
    private final VarianceAnalysisRepository analyses;
    private final VarianceAnalysisMapper mapper;
    private final WorkflowAuditService audit;

    public VarianceAnalysisServiceImpl(
            ReconciliationRunRepository runs,
            VarianceAnalysisRepository analyses,
            VarianceAnalysisMapper mapper,
            WorkflowAuditService audit) {
        this.runs = runs;
        this.analyses = analyses;
        this.mapper = mapper;
        this.audit = audit;
    }

    @Override
    @PreAuthorize("hasAuthority('VARIANCE_ANALYSIS_EXECUTE')")
    public WorkflowResponses.VarianceEnvelope create(
            WorkflowRequests.CreateVarianceRequest request, List<Long> bankIds, Long actorId) {
        requireBanks(bankIds);
        if (actorId == null || actorId <= 0) {
            throw new BankAccessDeniedException("Authenticated user identity is unavailable");
        }
        ReconciliationRun run = runs.findById(request.reconciliationRunId())
                .orElseThrow(() -> new ReconciliationRunNotFoundException(request.reconciliationRunId()));
        requireRunScope(run, bankIds);
        if (!ReconciliationStatus.COMPLETED.name().equals(run.getStatus())) {
            throw new InvalidStateException("Variance analysis requires a completed eligible reconciliation run");
        }

        VarianceAnalysis analysis = new VarianceAnalysis();
        analysis.setReconciliationRunId(run.getId());
        analysis.setAnalysisReference(request.analysisReference());
        analysis.setVarianceAmount(request.varianceAmount());
        analysis.setExplanation(request.explanation());
        analysis.setStatus((request.varianceAmount().compareTo(BigDecimal.ZERO) == 0
                ? VarianceClassification.NO_VARIANCE
                : VarianceClassification.VARIANCE).name());
        analysis = analyses.save(analysis);
        audit.record("VARIANCE_ANALYSIS", "CREATE", actorId, new AuditPayload(
                analysis.getId(), run.getId(), run.getBankId(), analysis.getVarianceAmount(), analysis.getStatus()));
        return new WorkflowResponses.VarianceEnvelope(mapper.toResponse(analysis));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('VARIANCE_ANALYSIS_READ')")
    public WorkflowResponses.VarianceEnvelope get(Long varianceId, List<Long> bankIds) {
        requireBanks(bankIds);
        VarianceAnalysis analysis = analyses.findById(varianceId)
                .orElseThrow(() -> new VarianceAnalysisNotFoundException(varianceId));
        ReconciliationRun run = runs.findById(analysis.getReconciliationRunId())
                .orElseThrow(() -> new ReconciliationRunNotFoundException(analysis.getReconciliationRunId()));
        requireRunScope(run, bankIds);
        return new WorkflowResponses.VarianceEnvelope(mapper.toResponse(analysis));
    }

    private static void requireRunScope(ReconciliationRun run, List<Long> bankIds) {
        if (!bankIds.contains(run.getBankId())) {
            throw new BankAccessDeniedException("Reconciliation run is outside the authorized bank scope");
        }
    }

    private static void requireBanks(List<Long> bankIds) {
        if (bankIds == null || bankIds.isEmpty()) {
            throw new BankAccessDeniedException("No authorized bank scope is available");
        }
    }

        /**
     * Defines or coordinates audit payload business operations.
     *
     * Module: Data Quality & Reconciliation Service
     *
     * Module Owner(s): Yogapriya, Sathish
     *
     * Responsibilities:
     * - Provides the service-level contract or workflow for this module.
     */
    private record AuditPayload(
            Long analysisId, Long reconciliationRunId, Long bankId, BigDecimal varianceAmount, String status) {
    }
}
