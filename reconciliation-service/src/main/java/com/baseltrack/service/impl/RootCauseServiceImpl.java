package com.baseltrack.service.impl;

import com.baseltrack.dto.response.WorkflowResponses;
import com.baseltrack.mapper.ExceptionMasterMapper;
import com.baseltrack.repository.RootCauseCategoryRepository;
import com.baseltrack.service.RootCauseService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Reads the root-cause values owned by the Reconciliation schema.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Applies domain rules and coordinates persistence and dependent components.
 */
@Service
public class RootCauseServiceImpl implements RootCauseService {
    private final RootCauseCategoryRepository rootCauses;
    private final ExceptionMasterMapper mapper;

    public RootCauseServiceImpl(RootCauseCategoryRepository rootCauses, ExceptionMasterMapper mapper) {
        this.rootCauses = rootCauses;
        this.mapper = mapper;
    }

    @Override
    @Transactional(readOnly = true)
    @PreAuthorize("hasAuthority('ROOT_CAUSE_READ')")
    public WorkflowResponses.RootCausesEnvelope listActive() {
        return new WorkflowResponses.RootCausesEnvelope(
                mapper.toRootCauseResponses(rootCauses.findAll().stream()
                        .filter(category -> "ACTIVE".equals(category.getStatus()))
                        .toList()));
    }
}
