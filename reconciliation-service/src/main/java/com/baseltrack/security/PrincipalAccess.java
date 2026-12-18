package com.baseltrack.security;

import com.baseltrack.exception.BankAccessDeniedException;

import java.util.List;

/** Reads trusted bank and user identifiers from the gateway-authenticated principal.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Applies authentication, authorization, trusted-context, or request checks at this boundary.
 */
public final class PrincipalAccess {
    private PrincipalAccess() {
    }

    public static List<Long> bankIds(GatewayPrincipal principal) {
        if (principal == null || principal.bankIds() == null || principal.bankIds().isEmpty()) {
            throw new BankAccessDeniedException("No authorized bank scope is available");
        }
        try {
            List<Long> ids = principal.bankIds().stream().map(Long::valueOf).toList();
            if (ids.stream().anyMatch(id -> id <= 0)) {
                throw new NumberFormatException("Bank identifiers must be positive");
            }
            return ids;
        } catch (NumberFormatException exception) {
            throw new BankAccessDeniedException("The authenticated bank scope is invalid");
        }
    }

    public static Long singleBankId(GatewayPrincipal principal) {
        List<Long> ids = bankIds(principal);
        if (ids.size() != 1) {
            throw new BankAccessDeniedException("A single authorized bank is required");
        }
        return ids.get(0);
    }

    public static Long userId(GatewayPrincipal principal) {
        if (principal == null || principal.userId() == null || principal.userId().isBlank()) {
            throw new BankAccessDeniedException("Authenticated user identity is unavailable");
        }
        try {
            long id = Long.parseLong(principal.userId());
            if (id <= 0) {
                throw new NumberFormatException("User identifier must be positive");
            }
            return id;
        } catch (NumberFormatException exception) {
            throw new BankAccessDeniedException("Authenticated user identity is invalid");
        }
    }
}
