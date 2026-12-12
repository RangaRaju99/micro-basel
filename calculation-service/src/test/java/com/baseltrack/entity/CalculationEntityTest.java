package com.baseltrack.entity;
import org.junit.jupiter.api.Test; import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class CalculationEntityTest {
 @Test void preservesDecimalPrecision(){var result=new CalculationResult(); result.setResultValue(new BigDecimal("123456789012345678901234.123456789012")); assertEquals(0,new BigDecimal("123456789012345678901234.123456789012").compareTo(result.getResultValue()));}
 @Test void storesRunReference(){var result=new CalculationResult(); result.setCalculationRunId(5L); assertEquals(5L,result.getCalculationRunId());}
}
