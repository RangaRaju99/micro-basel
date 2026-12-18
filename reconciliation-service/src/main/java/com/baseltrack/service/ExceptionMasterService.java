package com.baseltrack.service;

import com.baseltrack.dto.response.WorkflowResponses;

/** Reads the locally persisted exception-category master data.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface ExceptionMasterService {
    WorkflowResponses.ExceptionMastersEnvelope listActive();
}
