package com.baseltrack.service;

import com.baseltrack.dto.response.WorkflowResponses;

/** Reads locally persisted root-cause master data without inventing values. */
public interface RootCauseService {
    WorkflowResponses.RootCausesEnvelope listActive();
}
