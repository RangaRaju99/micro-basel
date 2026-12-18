package com.baseltrack.service.impl;

import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.mapper.ExceptionMasterMapper;
import com.baseltrack.repository.ExceptionCategoryRepository;
import com.baseltrack.service.ExceptionMasterService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reads the exception-category values owned by the Reconciliation schema.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class ExceptionMasterServiceImpl implements ExceptionMasterService {
    private final ExceptionCategoryRepository categories;
    private final ExceptionMasterMapper mapper;

    public ExceptionMasterServiceImpl(ExceptionCategoryRepository categories, ExceptionMasterMapper mapper) {
        this.categories = categories;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('EXCEPTION_READ')")
    public WorkflowResponses.ExceptionMastersEnvelope listActive() {
        return new WorkflowResponses.ExceptionMastersEnvelope(
                mapper.toExceptionResponses(categories.findAll().stream()
                        .filter(category -> "ACTIVE".equals(category.getStatus()))
                        .toList()));
    }
}
