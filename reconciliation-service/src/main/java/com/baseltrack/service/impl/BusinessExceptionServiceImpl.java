package com.baseltrack.service.impl;

import com.baseltrack.dto.request.WorkflowRequests;
import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.entity.BusinessExceptionRecord;
import com.baseltrack.entity.ExceptionCategory;
import com.baseltrack.entity.RootCauseCategory;
import com.baseltrack.enums.BusinessExceptionStatus;
import com.baseltrack.exception.BankAccessDeniedException;
import com.baseltrack.exception.BusinessExceptionNotFoundException;
import com.baseltrack.exception.ExceptionCategoryNotFoundException;
import com.baseltrack.exception.InvalidRequestException;
import com.baseltrack.exception.RootCauseNotFoundException;
import com.baseltrack.mapper.BusinessExceptionMapper;
import com.baseltrack.repository.BusinessExceptionRecordRepository;
import com.baseltrack.repository.ExceptionCategoryRepository;
import com.baseltrack.repository.RootCauseCategoryRepository;
import com.baseltrack.service.BusinessExceptionService;
import com.baseltrack.service.WorkflowAuditService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/** Creates and retrieves persisted business exceptions using local master references.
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
public class BusinessExceptionServiceImpl implements BusinessExceptionService {
    private final BusinessExceptionRecordRepository exceptions;
    private final ExceptionCategoryRepository categories;
    private final RootCauseCategoryRepository rootCauses;
    private final BusinessExceptionMapper mapper;
    private final WorkflowAuditService audit;

    public BusinessExceptionServiceImpl(
            BusinessExceptionRecordRepository exceptions,
            ExceptionCategoryRepository categories,
            RootCauseCategoryRepository rootCauses,
            BusinessExceptionMapper mapper,
            WorkflowAuditService audit) {
        this.exceptions = exceptions;
        this.categories = categories;
        this.rootCauses = rootCauses;
        this.mapper = mapper;
        this.audit = audit;
    }

    @Override
    @PreAuthorize("hasAuthority('EXCEPTION_CREATE')")
    public WorkflowResponses.BusinessExceptionEnvelope create(
            WorkflowRequests.CreateBusinessExceptionRequest request, Long bankId, Long actorId) {
        if (bankId == null || bankId <= 0 || actorId == null || actorId <= 0) {
            throw new BankAccessDeniedException("Authenticated bank and user identity are required");
        }
        ExceptionCategory category = categories.findById(request.categoryId())
                .orElseThrow(() -> new ExceptionCategoryNotFoundException(request.categoryId()));
        if (!"ACTIVE".equals(category.getStatus())) {
            throw new InvalidRequestException("Exception category is inactive");
        }
        if (request.rootCauseId() != null) {
            RootCauseCategory rootCause = rootCauses.findById(request.rootCauseId())
                    .orElseThrow(() -> new RootCauseNotFoundException(request.rootCauseId()));
            if (!"ACTIVE".equals(rootCause.getStatus())) {
                throw new InvalidRequestException("Root-cause value is inactive");
            }
        }

        BusinessExceptionRecord exception = new BusinessExceptionRecord();
        exception.setCategoryId(category.getId());
        exception.setRootCauseId(request.rootCauseId());
        exception.setBankId(bankId);
        exception.setDescription(request.description());
        exception.setStatus(BusinessExceptionStatus.OPEN.name());
        exception = exceptions.save(exception);
        audit.record("BUSINESS_EXCEPTION", "CREATE", actorId,
                new AuditPayload(exception.getId(), bankId, exception.getCategoryId(), exception.getRootCauseId()));
        return new WorkflowResponses.BusinessExceptionEnvelope(mapper.toResponse(exception));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('EXCEPTION_READ')")
    public WorkflowResponses.BusinessExceptionEnvelope get(Long exceptionId, List<Long> bankIds) {
        requireBanks(bankIds);
        BusinessExceptionRecord exception = exceptions.findById(exceptionId)
                .orElseThrow(() -> new BusinessExceptionNotFoundException(exceptionId));
        if (!bankIds.contains(exception.getBankId())) {
            throw new BankAccessDeniedException("Business exception is outside the authorized bank scope");
        }
        return new WorkflowResponses.BusinessExceptionEnvelope(mapper.toResponse(exception));
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('EXCEPTION_READ')")
    public WorkflowResponses.BusinessExceptionsEnvelope list(
            List<Long> bankIds, String status, Pageable pageable) {
        requireBanks(bankIds);
        String normalizedStatus = validateStatus(status);
        Page<BusinessExceptionRecord> page = exceptions.findScoped(bankIds, normalizedStatus, pageable);
        return new WorkflowResponses.BusinessExceptionsEnvelope(
                mapper.toResponses(page.getContent()),
                new WorkflowResponses.PageMetadata(page.getNumber(), page.getSize(), page.getTotalElements(),
                        page.getTotalPages(), page.isFirst(), page.isLast()));
    }

    private static String validateStatus(String status) {
        if (status == null || status.isBlank()) {
            return null;
        }
        try {
            return BusinessExceptionStatus.valueOf(status).name();
        } catch (IllegalArgumentException exception) {
            throw new InvalidRequestException("Unsupported business exception status");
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
    private record AuditPayload(Long exceptionId, Long bankId, Long categoryId, Long rootCauseId) {
    }
}
