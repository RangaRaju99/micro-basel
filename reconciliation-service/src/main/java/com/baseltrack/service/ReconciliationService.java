package com.baseltrack.service;

import com.baseltrack.dto.request.CreateReconciliationRequest;
import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.ReconciliationResponse;
import com.baseltrack.dto.response.WorkflowResponses;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

/** Reconciliation run operations and retained legacy record accessors. */
public interface ReconciliationService {
    ReconciliationResponse create(CreateReconciliationRequest request);

    ReconciliationResponse get(Long id);

    List<ReconciliationResponse> list();

    WorkflowResponses.ReconciliationEnvelope execute(
            WorkflowRequests.ExecuteReconciliationRequest request, List<Long> bankIds, Long actorId);

    WorkflowResponses.ReconciliationEnvelope getRun(Long runId, List<Long> bankIds);

    WorkflowResponses.ReconciliationsEnvelope listRuns(
            List<Long> bankIds, String status, LocalDate reportingPeriod, Pageable pageable);
}
