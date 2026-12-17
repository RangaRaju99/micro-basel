package com.baseltrack.security;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class TargetedInternalRequestSignerTest {
    private static final String SECRET = Base64.getEncoder().encodeToString(
            "01234567890123456789012345678901".getBytes());

    private final TargetedInternalRequestSigner signer =
            new TargetedInternalRequestSigner(SECRET);

    @Test
    void signsForSpecificTarget() {
        assertNotNull(signer.sign("identity-service", "POST", "/api/users"));
    }

    @Test
    void targetValuesAreBoundToSignature() {
        String identity = signer.sign("identity-service", "identity-service", "POST", "/api/users");
        String reporting = signer.sign("reporting-service", "reporting-service", "POST", "/api/users");

        assertNotEquals(identity, reporting);
    }

    @Test
    void rejectsUnknownTargets() {
        assertThrows(IllegalArgumentException.class,
                () -> signer.sign("unknown-service", "unknown-service", "GET", "/internal"));
    }
}
