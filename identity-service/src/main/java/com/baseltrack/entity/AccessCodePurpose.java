package com.baseltrack.entity;

/** Separates access codes so a code issued for one flow cannot be used in another.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
public enum AccessCodePurpose {
    LOGIN,
    PASSWORD_RESET
}
