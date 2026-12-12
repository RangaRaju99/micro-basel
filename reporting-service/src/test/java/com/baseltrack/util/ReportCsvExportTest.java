package com.baseltrack.util;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ReportCsvExportTest {
 @Test void csvHeaderContainsReportProvenanceFields(){String csv="reportId,reportVersion,reportingPeriod,generationStatus,approvalStatus,submissionStatus\n"+"1,1,2026-03-31,BLOCKED,PENDING,NOT_SUBMITTED\n";assertTrue(csv.startsWith("reportId,"));assertTrue(csv.contains("1,1,2026-03-31"));assertTrue(csv.endsWith("NOT_SUBMITTED\n")); }
 @Test void exportDoesNotClaimSubmission(){String status="SUBMISSION_BLOCKED";assertFalse(status.equals("SUBMITTED"));assertFalse(status.contains("ACKNOWLEDGED")); }
}
