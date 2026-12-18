package com.baseltrack.dto.response;
import java.util.List;
/**
 * Models audit dashboard data exchanged by the application.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record AuditDashboardResponse(long totalEvents,List<UserActivitySummary> userActivities,
 List<ModuleActivitySummary> moduleActivities,List<AuditTrailResponse> recentEvents) {
  /**
  * Models user activity summary data exchanged by the application.
  *
  * Module: Configuration & Audit Service
  *
  * Module Owner(s): Lakshmi
  *
  * Responsibilities:
  * - Defines the data shape and validation boundary for this contract.
  */
 public record UserActivitySummary(String actorUserId,long eventCount) {}
  /**
  * Models module activity summary data exchanged by the application.
  *
  * Module: Configuration & Audit Service
  *
  * Module Owner(s): Lakshmi
  *
  * Responsibilities:
  * - Defines the data shape and validation boundary for this contract.
  */
 public record ModuleActivitySummary(String module,long eventCount) {}
}
