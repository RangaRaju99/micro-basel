package com.baseltrack.security;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;

class TargetedInternalRequestSignerTest {
    private static final String SECRET = Base64.getEncoder().encodeToString(
            "01234567890123456789012345678901".getBytes());

    private final TargetedInternalRequestSigner signer =
            new TargetedInternalRequestSigner(
                    SECRET,
                    encoded("11111111111111111111111111111111"),
                    encoded("22222222222222222222222222222222"),
                    encoded("33333333333333333333333333333333"),
                    encoded("44444444444444444444444444444444"),
                    encoded("55555555555555555555555555555555"),
                    encoded("66666666666666666666666666666666"));

    @Test
    void signsForSpecificTarget() {
        assertNotNull(signer.sign("identity-service", "POST", "/api/users"));
    }

    @Test
    void targetValuesAreBoundToSignature() {
        String identity = signer.sign("identity-service", "POST", "/api/users");
        String reporting = signer.sign("reporting-service", "POST", "/api/users");

        assertNotEquals(identity, reporting);
    }

    private static String encoded(String value) {
        return Base64.getEncoder().encodeToString(value.getBytes());
    }
}
