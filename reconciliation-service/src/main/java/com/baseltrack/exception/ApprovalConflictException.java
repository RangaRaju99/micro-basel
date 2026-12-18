package com.baseltrack.exception;

/** Raised when an approval update loses a concurrent optimistic-lock race.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Provides a consistent error type or response for the owning service.
 */
public class ApprovalConflictException extends DataConflictException {
    public ApprovalConflictException() {
        super("The approval case changed concurrently; reload it before deciding");
    }
}
