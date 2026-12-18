package com.baseltrack.service;

import com.baseltrack.dto.response.WorkflowResponses;

/** Reads locally persisted root-cause master data without inventing values.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface RootCauseService {
    WorkflowResponses.RootCausesEnvelope listActive();
}
