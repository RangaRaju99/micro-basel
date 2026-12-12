package com.baseltrack.response;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
class ApiResponseContractTest {
 @Test void exposesStandardContract(){ApiResponse<String> r=new ApiResponse<>(true,"OK","OK","data",null,200,"/api/data-submissions","GET","trace"); assertTrue(r.isSuccess()); assertEquals(200,r.getStatus()); assertEquals("trace",r.getTraceId()); assertNotNull(r.getTimestamp());}
}
