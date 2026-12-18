package com.baseltrack.util;
import com.baseltrack.exception.InvalidRequestException; import java.util.Map;
/**
 * Provides query parameter behavior in the Regulatory Reporting & Workflow Service module.
 *
 * Module: Regulatory Reporting & Workflow Service
 *
 * Module Owner(s): Sohail, Yuvan, Raju, Lakshmi
 *
 * Responsibilities:
 * - Keeps query parameter responsibilities within the Regulatory Reporting & Workflow Service boundary.
 */
public final class QueryParameterValidator {private QueryParameterValidator(){} public static void validate(Map<String,String> q){if(q==null)return;integer(q,"page",0,Integer.MAX_VALUE);integer(q,"size",1,100);String d=q.get("sortDirection");if(d!=null&&!d.matches("(?i)ASC|DESC"))throw new InvalidRequestException("Sort direction must be ASC or DESC");String s=q.get("sortBy");if(s!=null&&!s.matches("[A-Za-z0-9_.]{1,100}"))throw new InvalidRequestException("Sort field contains unsupported characters");}private static void integer(Map<String,String>q,String n,int min,int max){String v=q.get(n);if(v==null)return;try{int x=Integer.parseInt(v);if(x<min||x>max)throw new InvalidRequestException(n+" is outside the allowed range");}catch(NumberFormatException e){throw new InvalidRequestException(n+" must be an integer");}}}
