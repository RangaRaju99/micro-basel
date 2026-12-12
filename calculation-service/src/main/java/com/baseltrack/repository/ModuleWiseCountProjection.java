package com.baseltrack.repository;

public interface ModuleWiseCountProjection {
    String getModule();
    Long getTotalRuns();
    Long getCompletedRuns();
    Long getFailedRuns();
}
