package com.baseltrack.entity;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class DataSubmissionEntityTest {
 @Test void defaultsToUnverifiedAndPending(){var submission=new DataSubmission(); assertEquals("PENDING",submission.getProcessingStatus()); assertEquals("UNVERIFIED",submission.getMalwareScanStatus());}
 @Test void storesBankAndFeedReferences(){var submission=new DataSubmission(); submission.setBankId(7L); submission.setDataFeedId(11L); assertEquals(7L,submission.getBankId()); assertEquals(11L,submission.getDataFeedId());}
}
