package com.baseltrack.util;

import com.baseltrack.entity.PasswordPolicy;
import com.baseltrack.exception.InvalidPasswordException;
import java.nio.charset.StandardCharsets;

/**
 * Provides password behavior in the Identity & Access Service module.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Keeps password responsibilities within the Identity & Access Service boundary.
 */
public final class PasswordValidator {
    private static final int BCRYPT_MAX_BYTES = 72;

    private PasswordValidator() {
    }

    public static void validate(String password, PasswordPolicy policy) {
        if (password == null
                || password.length() < policy.getMinimumLength()
                || password.length() > policy.getMaximumLength()) {
            throw new InvalidPasswordException("Password length does not satisfy the configured policy");
        }
        if (password.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
            throw new InvalidPasswordException("Password exceeds the supported BCrypt input length");
        }
        if (policy.isRequireUppercase() && password.chars().noneMatch(Character::isUpperCase)) {
            throw new InvalidPasswordException("Password must contain an uppercase letter");
        }
        if (policy.isRequireLowercase() && password.chars().noneMatch(Character::isLowerCase)) {
            throw new InvalidPasswordException("Password must contain a lowercase letter");
        }
        if (policy.isRequireDigit() && password.chars().noneMatch(Character::isDigit)) {
            throw new InvalidPasswordException("Password must contain a digit");
        }
        if (policy.isRequireSpecial()
                && password.chars().noneMatch(character -> !Character.isLetterOrDigit(character))) {
            throw new InvalidPasswordException("Password must contain a special character");
        }
    }
}
