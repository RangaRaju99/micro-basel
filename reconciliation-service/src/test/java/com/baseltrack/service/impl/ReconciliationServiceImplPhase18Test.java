package com.baseltrack.service.impl;

import com.baseltrack.dto.request.CreateReconciliationRequest;
import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.entity.ReconciliationRecord;
import com.baseltrack.entity.ReconciliationResult;
import com.baseltrack.entity.ReconciliationRun;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.mapper.ReconciliationRecordMapper;
import com.baseltrack.mapper.ReconciliationMapper;
import com.baseltrack.mapper.ReconciliationResultMapper;
import com.baseltrack.repository.ReconciliationRepository;
import com.baseltrack.repository.ReconciliationResultRepository;
import com.baseltrack.repository.ReconciliationRunRepository;
import com.baseltrack.service.WorkflowAuditService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mapstruct.factory.Mappers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ReconciliationServiceImplPhase18Test {
    @Mock private ReconciliationRepository legacy;
    @Mock private ReconciliationRunRepository runs;
    @Mock private ReconciliationResultRepository results;
    @Mock private WorkflowAuditService audit;

    private ReconciliationServiceImpl service;

    @BeforeEach
    void setUp() {
        service = new ReconciliationServiceImpl(
                legacy,
                runs,
                results,
                Mappers.getMapper(ReconciliationRecordMapper.class),
                Mappers.getMapper(ReconciliationMapper.class),
                Mappers.getMapper(ReconciliationResultMapper.class),
                audit);
    }

    @Test
    void exactBigDecimalComparisonDoesNotClaimApprovedReconciliation() {
        List<ReconciliationResult> savedResults = new ArrayList<>();
        when(runs.save(any())).thenAnswer(invocation -> {
            ReconciliationRun run = invocation.getArgument(0);
            run.setId(7L);
            return run;
        });
        when(results.save(any())).thenAnswer(invocation -> {
            ReconciliationResult result = invocation.getArgument(0);
            result.setId((long) savedResults.size() + 1);
            savedResults.add(result);
            return result;
        });
        when(results.findByReconciliationRunIdOrderByIdAsc(7L)).thenAnswer(invocation -> List.copyOf(savedResults));

        var response = service.execute(
                new WorkflowRequests.ExecuteReconciliationRequest(
                        LocalDate.parse("2026-03-31"),
                        "SRC-001",
                        List.of(new WorkflowRequests.ReconciliationItemRequest(
                                "A", new BigDecimal("100.00"), new BigDecimal("125.00")))),
                List.of(1L),
                42L);

        assertEquals("BLOCKED", response.reconciliation().status());
        assertNotNull(response.reconciliation().blockReason());
        assertEquals(new BigDecimal("25.00"), response.results().get(0).variance());
        assertEquals("UNMATCHED", response.results().get(0).status());
        verify(audit).record(eq("RECONCILIATION"), eq("CREATE_BLOCKED_RUN"), eq(42L), any());
    }

    @Test
    void duplicateItemKeysAreRejectedBeforePersistence() {
        var request = new WorkflowRequests.ExecuteReconciliationRequest(
                LocalDate.parse("2026-03-31"),
                "SRC-001",
                List.of(
                        new WorkflowRequests.ReconciliationItemRequest("A", BigDecimal.ONE, BigDecimal.ONE),
                        new WorkflowRequests.ReconciliationItemRequest("A", BigDecimal.ONE, BigDecimal.TEN)));

        assertThrows(InvalidRequestException.class, () -> service.execute(request, List.of(1L), 42L));
        verify(runs, never()).save(any());
        verify(results, never()).save(any());
    }

    @Test
    void runRetrievalRejectsCrossBankAccess() {
        ReconciliationRun run = new ReconciliationRun();
        run.setId(7L);
        run.setBankId(1L);
        when(runs.findById(7L)).thenReturn(Optional.of(run));

        assertThrows(BankAccessDeniedException.class, () -> service.getRun(7L, List.of(2L)));
    }

    @Test
    void legacyCreateGetAndListRemainMapped() {
        when(legacy.save(any())).thenAnswer(invocation -> invocation.getArgument(0));
        assertEquals("Month-end", service.create(new CreateReconciliationRequest("Month-end")).name());

        when(legacy.findById(12L)).thenReturn(Optional.of(new ReconciliationRecord("Quarter-end")));
        assertEquals("Quarter-end", service.get(12L).name());

        when(legacy.findAll()).thenReturn(List.of(new ReconciliationRecord("Monthly")));
        assertEquals("Monthly", service.list().get(0).name());
    }
}
