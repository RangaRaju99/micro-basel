package com.baseltrack.dto.response;
import java.util.List;
public record AuditDashboardResponse(long totalEvents,List<UserActivitySummary> userActivities,
 List<ModuleActivitySummary> moduleActivities,List<AuditTrailResponse> recentEvents) {
 public record UserActivitySummary(String actorUserId,long eventCount) {}
 public record ModuleActivitySummary(String module,long eventCount) {}
}
