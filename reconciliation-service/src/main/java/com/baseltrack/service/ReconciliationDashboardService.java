package com.baseltrack.service;

import com.baseltrack.dto.response.WorkflowResponses;

import java.util.List;

/** Provides database-aggregated reconciliation dashboard values for authorized banks.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface ReconciliationDashboardService {
    WorkflowResponses.ReconciliationDashboardResponse get(List<Long> bankIds);
}
