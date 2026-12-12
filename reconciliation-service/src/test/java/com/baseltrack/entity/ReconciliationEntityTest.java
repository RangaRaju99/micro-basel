package com.baseltrack.entity;
import org.junit.jupiter.api.Test; import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class ReconciliationEntityTest {
 @Test void preservesVariancePrecision(){var result=new ReconciliationResult(); result.setVariance(new BigDecimal("0.000000000001")); assertEquals(0,new BigDecimal("0.000000000001").compareTo(result.getVariance()));}
 @Test void storesRunReference(){var result=new ReconciliationResult(); result.setReconciliationRunId(9L); assertEquals(9L,result.getReconciliationRunId());}
}
