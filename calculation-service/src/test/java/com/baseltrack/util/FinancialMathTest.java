package com.baseltrack.util;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static org.junit.jupiter.api.Assertions.*;
class FinancialMathTest {
 @Test void multiplyPreservesTwelveScaleWithHalfUp(){assertEquals(new BigDecimal("250.000000000000"),FinancialMath.multiply(new BigDecimal("1000"),new BigDecimal("0.25"))); }
 @Test void dividePreservesTwelveScaleAndRejectsZero(){assertEquals(new BigDecimal("2.000000000000"),FinancialMath.divide(new BigDecimal("10"),new BigDecimal("5")));assertThrows(ArithmeticException.class,()->FinancialMath.divide(new BigDecimal("10"),BigDecimal.ZERO));}
 @Test void requiredInputsNeverReturnZeroForMissingValues(){assertThrows(IllegalArgumentException.class,()->FinancialMath.required("amount",null));assertThrows(IllegalArgumentException.class,()->FinancialMath.positiveRequired("amount","0"));assertEquals(new BigDecimal("123.450000000000"),FinancialMath.required("amount","123.45")); }
}
