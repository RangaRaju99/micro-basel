package com.baseltrack.service;
import com.baseltrack.dto.request.ProfileRequest; import com.baseltrack.dto.response.ProfileResponse;
/**
 * Defines or coordinates profile business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface ProfileService {ProfileResponse get();ProfileResponse update(ProfileRequest request,String traceId);}
