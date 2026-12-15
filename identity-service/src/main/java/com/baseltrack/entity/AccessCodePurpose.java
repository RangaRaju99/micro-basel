package com.baseltrack.entity;

/** Separates access codes so a code issued for one flow cannot be used in another. */
public enum AccessCodePurpose {
    LOGIN,
    PASSWORD_RESET
}
