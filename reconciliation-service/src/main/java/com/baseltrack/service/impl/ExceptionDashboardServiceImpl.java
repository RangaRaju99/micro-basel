package com.baseltrack.service.impl;

import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.repository.ApprovalCaseRepository;
import com.baseltrack.repository.BusinessExceptionRecordRepository;
import com.baseltrack.repository.InvestigationCaseRepository;
import com.baseltrack.service.ExceptionDashboardService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Aggregates business exception workflow counts within authorized bank scope.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class ExceptionDashboardServiceImpl implements ExceptionDashboardService {
    private final BusinessExceptionRecordRepository exceptions;
    private final InvestigationCaseRepository investigations;
    private final ApprovalCaseRepository approvals;

    public ExceptionDashboardServiceImpl(
            BusinessExceptionRecordRepository exceptions,
            InvestigationCaseRepository investigations,
            ApprovalCaseRepository approvals) {
        this.exceptions = exceptions;
        this.investigations = investigations;
        this.approvals = approvals;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('EXCEPTION_READ')")
    public WorkflowResponses.ExceptionDashboardResponse get(List<Long> bankIds) {
        if (bankIds == null || bankIds.isEmpty()) {
            throw new BankAccessDeniedException("No authorized bank scope is available");
        }
        return new WorkflowResponses.ExceptionDashboardResponse(
                exceptions.countByBankIdInAndStatus(bankIds, "OPEN"),
                investigations.countScopedByStatus(bankIds, "OPEN"),
                approvals.countScopedByStatus(bankIds, "PENDING"));
    }
}
