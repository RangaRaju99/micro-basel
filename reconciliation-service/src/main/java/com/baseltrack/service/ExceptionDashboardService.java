package com.baseltrack.service;

import com.baseltrack.dto.response.WorkflowResponses;

import java.util.List;

/** Provides database-aggregated exception workflow dashboard values for authorized banks. */
public interface ExceptionDashboardService {
    WorkflowResponses.ExceptionDashboardResponse get(List<Long> bankIds);
}
