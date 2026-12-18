package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CreateReconciliationRequest;
import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.PageResponse;
import com.baseltrack.dto.response.ReconciliationResponse;
import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.entity.ReconciliationRecord;
import com.baseltrack.entity.ReconciliationResult;
import com.baseltrack.entity.ReconciliationRun;
import com.baseltrack.enums.ReconciliationResultStatus;
import com.baseltrack.enums.ReconciliationStatus;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.exception.ReconciliationRunNotFoundException;
import com.baseltrack.mapper.ReconciliationRecordMapper;
import com.baseltrack.mapper.ReconciliationMapper;
import com.baseltrack.mapper.ReconciliationResultMapper;
import com.baseltrack.repository.ReconciliationRepository;
import com.baseltrack.repository.ReconciliationResultRepository;
import com.baseltrack.repository.ReconciliationRunRepository;
import com.baseltrack.service.ReconciliationService;
import com.baseltrack.service.WorkflowAuditService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Executes exact item comparisons and keeps runs blocked without approved dataset and policy sources.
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
@Slf4j
public class ReconciliationServiceImpl implements ReconciliationService {
    private static final String BLOCK_REASON = "Approved matching policy and eligible dataset source are unavailable";

    private final ReconciliationRepository legacy;
    private final ReconciliationRunRepository runs;
    private final ReconciliationResultRepository results;
    private final ReconciliationRecordMapper legacyMapper;
    private final ReconciliationMapper runMapper;
    private final ReconciliationResultMapper resultMapper;
    private final WorkflowAuditService audit;

    public ReconciliationServiceImpl(
            ReconciliationRepository legacy,
            ReconciliationRunRepository runs,
            ReconciliationResultRepository results,
            ReconciliationRecordMapper legacyMapper,
            ReconciliationMapper runMapper,
            ReconciliationResultMapper resultMapper,
            WorkflowAuditService audit) {
        this.legacy = legacy;
        this.runs = runs;
        this.results = results;
        this.legacyMapper = legacyMapper;
        this.runMapper = runMapper;
        this.resultMapper = resultMapper;
        this.audit = audit;
    }

    @Override
    public ReconciliationResponse create(CreateReconciliationRequest request) {
        return legacyMapper.toResponse(legacy.save(legacyMapper.toEntity(request)));
    }

    @Override
    @Transactional(readOnly = true)
    public ReconciliationResponse get(Long id) {
        return legacy.findById(id)
                .map(legacyMapper::toResponse)
                .orElseThrow(() -> new com.baseltrack.exception.ResourceNotFoundException("Reconciliation not found"));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ReconciliationResponse> list() {
        return legacyMapper.toResponses(legacy.findAll());
    }

    @Override
    @PreAuthorize("hasAuthority('RECONCILIATION_EXECUTE')")
    public WorkflowResponses.ReconciliationEnvelope execute(
            WorkflowRequests.ExecuteReconciliationRequest request, List<Long> bankIds, Long actorId) {
        Long bankId = singleBank(bankIds);
        if (actorId == null || actorId <= 0) {
            throw new BankAccessDeniedException("Authenticated user identity is unavailable");
        }

        Set<String> itemCodes = new HashSet<>();
        for (WorkflowRequests.ReconciliationItemRequest item : request.items()) {
            if (!itemCodes.add(item.itemCode())) {
                throw new InvalidRequestException("Duplicate reconciliation item code: " + item.itemCode());
            }
        }

        ReconciliationRun run = new ReconciliationRun();
        run.setBankId(bankId);
        run.setReportingPeriod(request.reportingPeriod());
        run.setSourceReference(request.sourceReference());
        run.setStatus(ReconciliationStatus.BLOCKED.name());
        run.setEndedAt(Instant.now());
        run = runs.save(run);

        for (WorkflowRequests.ReconciliationItemRequest item : request.items()) {
            BigDecimal variance = item.actualValue().subtract(item.expectedValue());
            ReconciliationResult result = new ReconciliationResult();
            result.setReconciliationRunId(run.getId());
            result.setItemCode(item.itemCode());
            result.setExpectedValue(item.expectedValue());
            result.setActualValue(item.actualValue());
            result.setVariance(variance);
            result.setStatus(variance.compareTo(BigDecimal.ZERO) == 0
                    ? ReconciliationResultStatus.MATCHED.name()
                    : ReconciliationResultStatus.UNMATCHED.name());
            results.save(result);
        }

        audit.record("RECONCILIATION", "CREATE_BLOCKED_RUN", actorId, new AuditPayload(
                run.getId(), bankId, request.reportingPeriod(), request.sourceReference(), BLOCK_REASON));
        log.info("RECONCILIATION_RUN_RECORDED runId={} bankId={} reportingPeriod={} items={} outcome=BLOCKED",
                run.getId(), bankId, run.getReportingPeriod(), request.items().size());
        return new WorkflowResponses.ReconciliationEnvelope(
                runMapper.toResponse(run),
                resultMapper.toResponses(results.findByReconciliationRunIdOrderByIdAsc(run.getId())));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('RECONCILIATION_READ')")
    public WorkflowResponses.ReconciliationEnvelope getRun(Long runId, List<Long> bankIds) {
        ReconciliationRun run = scopedRun(runId, bankIds);
        return new WorkflowResponses.ReconciliationEnvelope(
                runMapper.toResponse(run),
                resultMapper.toResponses(results.findByReconciliationRunIdOrderByIdAsc(runId)));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('RECONCILIATION_READ')")
    public WorkflowResponses.ReconciliationsEnvelope listRuns(
            List<Long> bankIds, String status, LocalDate reportingPeriod, Pageable pageable) {
        requireBanks(bankIds);
        String normalizedStatus = validateStatus(status);
        Page<ReconciliationRun> page = runs.findScoped(bankIds, normalizedStatus, reportingPeriod, pageable);
        return new WorkflowResponses.ReconciliationsEnvelope(
                runMapper.toResponses(page.getContent()), metadata(page));
    }

    private ReconciliationRun scopedRun(Long runId, List<Long> bankIds) {
        requireBanks(bankIds);
        ReconciliationRun run = runs.findById(runId).orElseThrow(() -> new ReconciliationRunNotFoundException(runId));
        if (!bankIds.contains(run.getBankId())) {
            throw new BankAccessDeniedException("Reconciliation run is outside the authorized bank scope");
        }
        return run;
    }

    private static String validateStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return ReconciliationStatus.valueOf(status).name();
        } catch (IllegalArgumentException exception) {
            throw new InvalidRequestException("Unsupported reconciliation status");
        }
    }

    private static Long singleBank(List<Long> bankIds) {
        requireBanks(bankIds);
        if (bankIds.size() != 1) {
            throw new BankAccessDeniedException("A single authorized bank is required to create a reconciliation");
        }
        return bankIds.get(0);
    }

    private static void requireBanks(List<Long> bankIds) {
        if (bankIds == null || bankIds.isEmpty() || bankIds.stream().anyMatch(id -> id == null || id <= 0)) {
            throw new BankAccessDeniedException("No authorized bank scope is available");
        }
    }

    private static WorkflowResponses.PageMetadata metadata(Page<?> page) {
        return new WorkflowResponses.PageMetadata(
                page.getNumber(), page.getSize(), page.getTotalElements(), page.getTotalPages(),
                page.isFirst(), page.isLast());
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
            Long runId, Long bankId, LocalDate reportingPeriod, String sourceReference, String blockReason) {
    }
}
