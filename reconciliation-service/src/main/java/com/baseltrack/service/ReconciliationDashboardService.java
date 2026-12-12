package com.baseltrack.service;

import com.baseltrack.dto.response.WorkflowResponses;

import java.util.List;

/** Provides database-aggregated reconciliation dashboard values for authorized banks. */
public interface ReconciliationDashboardService {
    WorkflowResponses.ReconciliationDashboardResponse get(List<Long> bankIds);
}
