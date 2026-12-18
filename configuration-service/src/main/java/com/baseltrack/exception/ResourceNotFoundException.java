package com.baseltrack.exception;/**
 * Represents or handles resource not found exception failures.
 *
 * Module: Configuration & Audit Service
 *
 * Module Owner(s): Lakshmi
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class ResourceNotFoundException extends RuntimeException{public ResourceNotFoundException(String m){super(m);}}
