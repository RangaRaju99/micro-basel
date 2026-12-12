package com.baseltrack.service;

import com.baseltrack.dto.response.WorkflowResponses;

/** Reads the locally persisted exception-category master data. */
public interface ExceptionMasterService {
    WorkflowResponses.ExceptionMastersEnvelope listActive();
}
