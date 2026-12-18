package com.baseltrack.security;

import com.baseltrack.exception.BankAccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

import java.util.List;

/**
 * Enforces calculation principal access security or request-boundary behavior.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies authentication, authorization, trusted-context, or request checks at this boundary.
 */
public final class CalculationPrincipalAccess {
    private CalculationPrincipalAccess() {}

    public static GatewayPrincipal requirePrincipal() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()
                || !(authentication.getPrincipal() instanceof GatewayPrincipal principal)) {
            throw new BankAccessDeniedException("Verified calculation identity is required");
        }
        return principal;
    }

    public static Long requireBank(Long requestedBankId) {
        GatewayPrincipal principal = requirePrincipal();
        if (requestedBankId == null || requestedBankId <= 0
                || !authorizedBanks(principal).contains(requestedBankId)) {
            throw new BankAccessDeniedException("Bank is outside the authorized calculation scope");
        }
        return requestedBankId;
    }

    public static List<Long> requireBanks() {
        List<Long> banks = authorizedBanks(requirePrincipal());
        if (banks.isEmpty()) {
            throw new BankAccessDeniedException("No authorized calculation banks are available");
        }
        return banks;
    }

    public static boolean canAccessBank(Long bankId) {
        return bankId != null && requireBanks().contains(bankId);
    }

    public static Long requireSingleScopeBank() {
        List<Long> banks = requireBanks();
        if (banks.size() != 1) {
            throw new BankAccessDeniedException("A single authorized bank scope is required");
        }
        return banks.get(0);
    }

    public static Long requireActorId() {
        String value = requirePrincipal().userId();
        try {
            long actorId = Long.parseLong(value);
            if (actorId > 0) {
                return actorId;
            }
        } catch (NumberFormatException ignored) {
            throw new BankAccessDeniedException("Verified calculation actor is invalid");
        }
        throw new BankAccessDeniedException("Verified calculation actor is invalid");
    }

    private static List<Long> authorizedBanks(GatewayPrincipal principal) {
        if (principal.bankIds() == null) {
            throw new BankAccessDeniedException("Authorized bank scope is invalid");
        }
        try {
            return principal.bankIds().stream()
                    .map(Long::valueOf)
                    .filter(id -> id > 0)
                    .distinct()
                    .toList();
        } catch (NumberFormatException exception) {
            throw new BankAccessDeniedException("Authorized bank scope is invalid");
        }
    }
}
