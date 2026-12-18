package com.baseltrack.service;import com.baseltrack.dto.request.CreateIdentityRequest;import com.baseltrack.dto.response.IdentityResponse;import java.util.List;/**
 * Defines or coordinates identity business operations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Provides the service-level contract or workflow for this module.
 */
public interface IdentityService{IdentityResponse create(CreateIdentityRequest r);IdentityResponse get(Long id);List<IdentityResponse>list();}
