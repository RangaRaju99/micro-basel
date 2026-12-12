package com.baseltrack.util;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
class SafeValidationRuleEngineTest {
 private final SafeValidationRuleEngine engine=new SafeValidationRuleEngine();
 @Test void evaluatesNumericComparisonsWithoutScripts(){assertTrue(engine.evaluate("AMOUNT GT 10",Map.of("AMOUNT",new BigDecimal("11"))));assertTrue(engine.evaluate("AMOUNT LTE 10",Map.of("AMOUNT",new BigDecimal("10"))));assertFalse(engine.evaluate("AMOUNT LT 10",Map.of("AMOUNT",new BigDecimal("10"))));}
 @Test void rejectsMissingRecordValueAndUnsupportedExpression(){assertFalse(engine.evaluate("AMOUNT GT 10",Map.of()));assertThrows(IllegalArgumentException.class,()->engine.evaluate("AMOUNT; SYSTEM_EXIT",Map.of("AMOUNT","1")));assertThrows(IllegalArgumentException.class,()->engine.evaluate("AMOUNT JS 10",Map.of("AMOUNT","11")));}
 @Test void evaluatesNullRegexAndMembership(){assertTrue(engine.evaluate("NAME NOT_NULL",Map.of("NAME","A")));assertFalse(engine.evaluate("NAME NOT_NULL",Map.of()));assertTrue(engine.evaluate("CODE IN A,B,C",Map.of("CODE","B")));assertTrue(engine.evaluate("NAME REGEX A.*",Map.of("NAME","ABC")));}
}
