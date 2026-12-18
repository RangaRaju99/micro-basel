package com.baseltrack.util;
import com.baseltrack.exception.InvalidRequestException;
import java.util.Map;
/**
 * Provides query parameter behavior in the Identity & Access Service module.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Keeps query parameter responsibilities within the Identity & Access Service boundary.
 */
public final class QueryParameterValidator {
 private QueryParameterValidator(){}
 public static void validate(Map<String,String> query){
  if(query==null)return;
  validateInteger(query,"page",0,Integer.MAX_VALUE);
  validateInteger(query,"size",1,100);
  String direction=query.get("sortDirection");
  if(direction!=null&&!direction.matches("(?i)ASC|DESC"))throw new InvalidRequestException("Sort direction must be ASC or DESC");
  String sortBy=query.get("sortBy");
  if(sortBy!=null&&!sortBy.matches("[A-Za-z0-9_.]{1,100}"))throw new InvalidRequestException("Sort field contains unsupported characters");
 }
 private static void validateInteger(Map<String,String> query,String name,int min,int max){
  String value=query.get(name);if(value==null)return;try{int parsed=Integer.parseInt(value);if(parsed<min||parsed>max)throw new InvalidRequestException(name+" is outside the allowed range");}catch(NumberFormatException e){throw new InvalidRequestException(name+" must be an integer");}
 }
}
