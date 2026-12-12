package com.baseltrack.entity;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ReportingEntityTest {
 @Test void defaultsReportToPending(){assertEquals("PENDING",new ReportRequest().getStatus());}
 @Test void storesBankReference(){var request=new ReportRequest(); request.setBankId(3L); assertEquals(3L,request.getBankId());}
}
