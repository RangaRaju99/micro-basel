package com.baseltrack.util;
import java.math.BigDecimal;
import java.util.Map;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;
/**
 * Provides safe validation rule engine behavior in the Data Quality & Reconciliation Service module.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Keeps safe validation rule engine responsibilities within the Data Quality & Reconciliation Service boundary.
 */
@Component
public class SafeValidationRuleEngine {
 private static final Pattern DEFINITION=Pattern.compile("(?i)^([A-Z][A-Z0-9_]{0,63})\\s+(NOT_NULL|GT|GTE|LT|LTE|EQ|REGEX|IN)(?:\\s+(.*))?$");
 public boolean evaluate(String definition,Map<String,Object> record){
  var m=DEFINITION.matcher(definition==null?"":definition.trim());
  if(!m.matches())throw new IllegalArgumentException("Unsupported validation rule expression");
  Object value=record.get(m.group(1));String op=m.group(2).toUpperCase();String expected=m.group(3)==null?"":m.group(3).trim();
  if("NOT_NULL".equals(op))return value!=null;
  if(value==null)return false;
  if("REGEX".equals(op)){try{return value.toString().matches(expected);}catch(RuntimeException e){throw new IllegalArgumentException("Invalid rule regex");}}
  if("IN".equals(op))return java.util.Arrays.asList(expected.split(",")).contains(value.toString());
  try{BigDecimal actual=new BigDecimal(value.toString());BigDecimal wanted=new BigDecimal(expected);int c=actual.compareTo(wanted);return switch(op){case "GT"->c>0;case "GTE"->c>=0;case "LT"->c<0;case "LTE"->c<=0;case "EQ"->c==0;default->false;};}catch(NumberFormatException e){return "EQ".equals(op)&&value.toString().equals(expected);}
 }
}
