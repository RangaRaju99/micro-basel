package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CalculationRequests.CalculationSnapshotRequest;
import com.baseltrack.dto.response.CalculationResponses.CalculationSnapshotFileResponse;
import com.baseltrack.dto.response.CalculationResponses.CalculationSnapshotResponse;
import com.baseltrack.entity.CalculationResult;
import com.baseltrack.entity.CalculationSnapshot;
import com.baseltrack.enums.CalculationApprovalStatus;
import com.baseltrack.enums.CalculationStatus;
import com.baseltrack.exception.CalculationDependencyException;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.exception.ResourceNotFoundException;
import com.baseltrack.mapper.CalculationSnapshotMapper;
import com.baseltrack.repository.CalculationApprovalRepository;
import com.baseltrack.repository.CalculationResultRepository;
import com.baseltrack.repository.CalculationRunRepository;
import com.baseltrack.repository.CalculationSnapshotRepository;
import com.baseltrack.security.CalculationPrincipalAccess;
import com.baseltrack.service.CalculationSnapshotService;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.List;
import java.util.UUID;

/**
 * Implements calculation snapshot business operations.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class CalculationSnapshotServiceImpl implements CalculationSnapshotService {
    private final CalculationExecutionSupport execution;
    private final CalculationRunRepository runs;
    private final CalculationResultRepository results;
    private final CalculationApprovalRepository approvals;
    private final CalculationSnapshotRepository snapshots;
    private final CalculationSnapshotMapper snapshotMapper;

    public CalculationSnapshotServiceImpl(
            CalculationExecutionSupport execution,
            CalculationRunRepository runs,
            CalculationResultRepository results,
            CalculationApprovalRepository approvals,
            CalculationSnapshotRepository snapshots,
            CalculationSnapshotMapper snapshotMapper) {
        this.execution = execution;
        this.runs = runs;
        this.results = results;
        this.approvals = approvals;
        this.snapshots = snapshots;
        this.snapshotMapper = snapshotMapper;
    }

    @Override
    @Transactional
    public CalculationSnapshotResponse create(CalculationSnapshotRequest request) {
        var banks = CalculationPrincipalAccess.requireBanks();
        Long actorId = CalculationPrincipalAccess.requireActorId();
        var run = request.calculationId() == null
                ? latestLockedRun(request, banks)
                : execution.requireRun(request.calculationId(), banks);
        if (!CalculationStatus.LOCKED.name().equals(run.getStatus())
                || !approvals.existsByCalculationRunIdAndStatus(
                        run.getId(), CalculationApprovalStatus.APPROVED.name())) {
            throw new CalculationDependencyException(
                    "Only approved and locked calculation results can be snapshotted");
        }
        var resultRows = results.findByCalculationRunId(run.getId()).stream()
                .filter(result -> result.isApproved() && result.isLocked())
                .toList();
        if (resultRows.isEmpty()) {
            throw new CalculationDependencyException("Approved immutable result data is unavailable");
        }
        String resultContent = resultRows.stream()
                .sorted(java.util.Comparator.comparing((CalculationResult result) ->
                        result.getResultType() == null ? "" : result.getResultType())
                        .thenComparing(result -> result.getId() == null ? 0L : result.getId()))
                .map(result -> result.getResultType() + ":" + result.getResultValue() + ":"
                        + result.getResultSummary())
                .collect(java.util.stream.Collectors.joining("|"));
        String canonical = run.getId() + "|" + run.getBankId() + "|" + run.getReportingPeriod()
                + "|" + run.getCalculationType() + "|" + run.getRuleVersion() + "|"
                + resultContent;
        CalculationSnapshot snapshot = new CalculationSnapshot();
        snapshot.setCalculationRunId(run.getId());
        snapshot.setSnapshotReference(UUID.randomUUID().toString());
        snapshot.setContentHash(sha256(canonical));
        snapshot.setCreatedByUserId(actorId);
        CalculationSnapshot saved = snapshots.save(snapshot);
        execution.recordHistory(
                run.getId(), "SNAPSHOT_CREATED", actorId, saved.getSnapshotReference(),
                CalculationStatus.LOCKED.name(), CalculationStatus.LOCKED.name());
        return snapshotMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public CalculationSnapshotFileResponse get(Long snapshotId) {
        CalculationSnapshot snapshot = snapshots.findById(snapshotId)
                .orElseThrow(() -> new ResourceNotFoundException("Calculation snapshot was not found"));
        execution.requireRun(snapshot.getCalculationRunId(), CalculationPrincipalAccess.requireBanks());
        return snapshotMapper.toFileResponse(snapshot);
    }

    private com.baseltrack.entity.CalculationRun latestLockedRun(
            CalculationSnapshotRequest request,
            List<Long> banks) {
        if (request.reportingPeriod() == null || request.moduleType() == null
                || request.moduleType().isBlank()) {
            throw new InvalidRequestException("A calculationId or reportingPeriod and moduleType are required");
        }
        return runs.search(
                        banks,
                        request.reportingPeriod(),
                        request.moduleType(),
                        CalculationStatus.LOCKED.name(),
                        PageRequest.of(0, 1, Sort.by(Sort.Direction.DESC, "createdAt")))
                .getContent()
                .stream()
                .findFirst()
                .orElseThrow(() -> new CalculationDependencyException(
                        "No approved locked calculation exists for the requested period and module"));
    }

    private static String sha256(String content) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(content.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is required by the Java runtime", exception);
        }
    }
}
