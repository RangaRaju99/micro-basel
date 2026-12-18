package com.baseltrack.util;
import java.math.*;
/**
 * Provides financial math behavior in the Basel IV Calculation Service module.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Keeps financial math responsibilities within the Basel IV Calculation Service boundary.
 */
public final class FinancialMath {
 private static final MathContext MC=new MathContext(28,RoundingMode.HALF_UP);
 private FinancialMath(){}
 public static BigDecimal divide(BigDecimal numerator,BigDecimal denominator){
  if(numerator==null||denominator==null)throw new IllegalArgumentException("Financial values are required");
  if(denominator.compareTo(BigDecimal.ZERO)==0)throw new ArithmeticException("Division by zero");
  return numerator.divide(denominator,MC).setScale(12,RoundingMode.HALF_UP);
 }
 public static BigDecimal multiply(BigDecimal amount,BigDecimal factor){
  if(amount==null||factor==null)throw new IllegalArgumentException("Financial values are required");
  return amount.multiply(factor,MC).setScale(12,RoundingMode.HALF_UP);
 }
 public static BigDecimal required(String name,String input){
  if(input==null||input.isBlank())throw new IllegalArgumentException("Missing required financial input: "+name);
  try{return new BigDecimal(input).setScale(12,RoundingMode.HALF_UP);}catch(NumberFormatException e){throw new IllegalArgumentException("Invalid financial input: "+name);}
 }
 public static BigDecimal positiveRequired(String name,String input){
  BigDecimal value=required(name,input);
  if(value.compareTo(BigDecimal.ZERO)<=0)throw new IllegalArgumentException("Financial input must be positive: "+name);
  return value;
 }
}
