package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CalculationRequests;
import com.baseltrack.entity.*;
import com.baseltrack.enums.CalculationApprovalStatus;
import com.baseltrack.enums.CalculationStatus;
import com.baseltrack.exception.CalculationDependencyException;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.exception.InvalidStateException;
import com.baseltrack.exception.ResourceNotFoundException;
import com.baseltrack.mapper.CalculationApprovalMapper;
import com.baseltrack.mapper.CalculationSnapshotMapper;
import com.baseltrack.repository.*;
import com.baseltrack.security.GatewayPrincipal;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class CalculationSnapshotLockApprovalTest {
    @Mock CalculationRunRepository runs;
    @Mock CalculationHistoryRepository history;
    @Mock CalculationApprovalRepository approvals;
    @Mock CalculationResultRepository results;
    @Mock CalculationSnapshotRepository snapshots;
    @Mock CalculationSnapshotMapper snapshotMapper;
    @Mock CalculationApprovalMapper approvalMapper;
    @Mock RwaResultRepository rwa;
    @Mock CapitalResultRepository capital;
    @Mock LiquidityResultRepository liquidity;
    @Mock LeverageResultRepository leverage;

    @BeforeEach
    void authenticate() {
        GatewayPrincipal principal = new GatewayPrincipal(
                "42", "finance", List.of("Finance Approver"),
                List.of("CALCULATION_READ", "CALCULATION_APPROVE"), List.of("7"), "session");
        SecurityContextHolder.getContext().setAuthentication(
                new UsernamePasswordAuthenticationToken(principal, null,
                        List.of(new SimpleGrantedAuthority("CALCULATION_READ"),
                                new SimpleGrantedAuthority("CALCULATION_APPROVE"))));
    }

    @AfterEach
    void clear() {
        SecurityContextHolder.clearContext();
    }

    private CalculationExecutionSupport executionSupport() {
        return new CalculationExecutionSupport(runs, history);
    }

    @Test
    void snapshotRejectsRunThatIsNotLockedAndApproved() {
        CalculationRun run = run(11L, CalculationStatus.COMPLETED.name());
        when(runs.findById(11L)).thenReturn(Optional.of(run));

        CalculationSnapshotServiceImpl service = new CalculationSnapshotServiceImpl(
                executionSupport(), runs, results, approvals, snapshots, snapshotMapper);

        assertThrows(CalculationDependencyException.class, () ->
                service.create(new CalculationRequests.CalculationSnapshotRequest(
                        LocalDate.parse("2026-03-31"), "RWA", 11L)));
        verify(snapshots, never()).save(any());
    }

    @Test
    void snapshotRequiresApprovedImmutableResultRows() {
        CalculationRun run = run(12L, CalculationStatus.LOCKED.name());
        when(runs.findById(12L)).thenReturn(Optional.of(run));
        when(approvals.existsByCalculationRunIdAndStatus(12L, CalculationApprovalStatus.APPROVED.name()))
                .thenReturn(true);
        when(results.findByCalculationRunId(12L)).thenReturn(List.of());

        CalculationSnapshotServiceImpl service = new CalculationSnapshotServiceImpl(
                executionSupport(), runs, results, approvals, snapshots, snapshotMapper);

        assertThrows(CalculationDependencyException.class, () ->
                service.create(new CalculationRequests.CalculationSnapshotRequest(
                        LocalDate.parse("2026-03-31"), "RWA", 12L)));
        verify(snapshots, never()).save(any());
    }

    @Test
    void snapshotCreatesHashAndPersistsMetadataForApprovedLockedRun() {
        CalculationRun run = run(13L, CalculationStatus.LOCKED.name());
        CalculationResult result = new CalculationResult();
        result.setId(44L);
        result.setApproved(true);
        result.setLocked(true);
        result.setResultType("RWA");
        result.setResultValue(java.math.BigDecimal.TEN);
        result.setResultSummary("approved");
        when(runs.findById(13L)).thenReturn(Optional.of(run));
        when(approvals.existsByCalculationRunIdAndStatus(13L, CalculationApprovalStatus.APPROVED.name()))
                .thenReturn(true);
        when(results.findByCalculationRunId(13L)).thenReturn(List.of(result));
        CalculationSnapshot saved = new CalculationSnapshot();
        saved.setId(5L);
        saved.setCalculationRunId(13L);
        saved.setSnapshotReference("snapshot-reference");
        saved.setContentHash("hash");
        when(snapshots.save(any(CalculationSnapshot.class))).thenReturn(saved);
        when(snapshotMapper.toResponse(saved)).thenReturn(
                new com.baseltrack.dto.response.CalculationResponses.CalculationSnapshotResponse(
                        5L, 13L, "snapshot-reference", "hash",
                        "AVAILABLE", java.time.Instant.now(), null));

        CalculationSnapshotServiceImpl service = new CalculationSnapshotServiceImpl(
                executionSupport(), runs, results, approvals, snapshots, snapshotMapper);

        var response = service.create(new CalculationRequests.CalculationSnapshotRequest(
                LocalDate.parse("2026-03-31"), "RWA", 13L));

        assertEquals(5L, response.snapshotId());
        verify(snapshots).save(argThat(snapshot ->
                snapshot.getCalculationRunId().equals(13L)
                        && snapshot.getContentHash() != null
                        && snapshot.getContentHash().length() == 64));
        verify(history).save(any(CalculationHistory.class));
    }

    @Test
    void snapshotRetrievalRejectsMissingSnapshot() {
        CalculationSnapshotServiceImpl service = new CalculationSnapshotServiceImpl(
                executionSupport(), runs, results, approvals, snapshots, snapshotMapper);
        when(snapshots.findById(99L)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> service.get(99L));
    }

    @Test
    void lockRequiresCompletedRunAndRemarks() {
        CalculationRun run = run(21L, CalculationStatus.COMPLETED.name());
        when(runs.findByIdForUpdate(21L)).thenReturn(Optional.of(run));
        CalculationLockServiceImpl service =
                new CalculationLockServiceImpl(executionSupport(), approvals, results);

        assertThrows(InvalidRequestException.class, () ->
                service.lock(21L, new CalculationRequests.CalculationLockRequest(null, null)));
        verify(results, never()).findByCalculationRunId(any());
    }

    @Test
    void lockRejectsMissingApprovedEvidence() {
        CalculationRun run = run(22L, CalculationStatus.COMPLETED.name());
        when(runs.findByIdForUpdate(22L)).thenReturn(Optional.of(run));
        when(approvals.existsByCalculationRunIdAndStatus(22L, CalculationApprovalStatus.APPROVED.name()))
                .thenReturn(false);
        CalculationLockServiceImpl service =
                new CalculationLockServiceImpl(executionSupport(), approvals, results);

        assertThrows(CalculationDependencyException.class, () ->
                service.lock(22L, new CalculationRequests.CalculationLockRequest("lock", null)));
    }

    @Test
    void lockPersistsLockedRunAndLockedApprovedRows() {
        CalculationRun run = run(23L, CalculationStatus.COMPLETED.name());
        CalculationResult result = new CalculationResult();
        result.setApproved(true);
        when(runs.findByIdForUpdate(23L)).thenReturn(Optional.of(run));
        when(approvals.existsByCalculationRunIdAndStatus(23L, CalculationApprovalStatus.APPROVED.name()))
                .thenReturn(true);
        when(results.findByCalculationRunId(23L)).thenReturn(List.of(result));
        CalculationLockServiceImpl service =
                new CalculationLockServiceImpl(executionSupport(), approvals, results);

        var response = service.lock(23L,
                new CalculationRequests.CalculationLockRequest("approved lock", null));

        assertEquals("LOCKED", response.lockStatus());
        assertTrue(result.isLocked());
        assertEquals(CalculationStatus.LOCKED.name(), run.getStatus());
        verify(results).save(result);
        verify(history).save(any(CalculationHistory.class));
    }

    @Test
    void unlockReturnsBlockedUntilApprovedUnlockPolicyExists() {
        CalculationRun run = run(24L, CalculationStatus.LOCKED.name());
        when(runs.findByIdForUpdate(24L)).thenReturn(Optional.of(run));
        CalculationLockServiceImpl service =
                new CalculationLockServiceImpl(executionSupport(), approvals, results);

        var response = service.unlock(24L,
                new CalculationRequests.CalculationUnlockRequest("correction", null));

        assertEquals("BLOCKED", response.lockStatus());
        assertEquals(CalculationStatus.LOCKED.name(), run.getStatus());
        verify(history).save(any(CalculationHistory.class));
    }

    @Test
    void rejectionRequiresReasonAndPersistsRejectedDecision() {
        CalculationRun run = run(25L, CalculationStatus.COMPLETED.name());
        CalculationHistory maker = new CalculationHistory();
        maker.setAction("CREATED");
        maker.setActorUserId(12L);
        when(runs.findByIdForUpdate(25L)).thenReturn(Optional.of(run));
        when(history.findByCalculationRunIdOrderByCreatedAtDesc(25L)).thenReturn(List.of(maker));
        when(approvals.findByCalculationRunId(25L)).thenReturn(List.of());
        CalculationApproval saved = new CalculationApproval();
        saved.setCalculationRunId(25L);
        saved.setStatus(CalculationApprovalStatus.REJECTED.name());
        when(approvals.save(any(CalculationApproval.class))).thenReturn(saved);

        CalculationApprovalServiceImpl service = new CalculationApprovalServiceImpl(
                executionSupport(), approvals, history, approvalMapper);

        var response = service.reject(25L,
                new CalculationRequests.CalculationRejectionRequest("incorrect evidence", null));

        assertEquals(CalculationStatus.REJECTED.name(), run.getStatus());
        assertEquals(CalculationApprovalStatus.REJECTED.name(), saved.getStatus());
        verify(history).save(any(CalculationHistory.class));
    }

    private static CalculationRun run(Long id, String status) {
        CalculationRun run = new CalculationRun();
        run.setId(id);
        run.setBankId(7L);
        run.setStatus(status);
        run.setReportingPeriod(LocalDate.parse("2026-03-31"));
        return run;
    }
}
