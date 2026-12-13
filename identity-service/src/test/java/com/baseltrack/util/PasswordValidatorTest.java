package com.baseltrack.util;

import com.baseltrack.entity.PasswordPolicy;
import com.baseltrack.exception.InvalidPasswordException;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PasswordValidatorTest {
    @Test
    void acceptsPolicyCompliantPassword() {
        assertDoesNotThrow(() -> PasswordValidator.validate("Secure1!", policy()));
    }

    @Test
    void rejectsMissingComplexity() {
        assertThrows(InvalidPasswordException.class,
                () -> PasswordValidator.validate("securepassword", policy()));
    }

    @Test
    void rejectsPasswordBeyondBcryptUtf8InputLimit() {
        String password = "Aa1!" + "x".repeat(69);

        assertThrows(InvalidPasswordException.class,
                () -> PasswordValidator.validate(password, policy()));
    }

    private static PasswordPolicy policy() {
        PasswordPolicy policy = new PasswordPolicy();
        policy.setMinimumLength(8);
        policy.setMaximumLength(128);
        return policy;
    }
}
