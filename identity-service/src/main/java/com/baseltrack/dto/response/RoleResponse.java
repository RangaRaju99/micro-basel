package com.baseltrack.dto.response;
import java.util.List;
/**
 * Models role data exchanged by the application.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the data shape and validation boundary for this contract.
 */
public record RoleResponse(Long roleId,String roleName,String roleDescription,List<String> permissions,String status) {}
