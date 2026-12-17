package com.baseltrack.security;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class InternalRequestSignerTargetTest {
    @Test
    void outboundTargetUsesSharedSecretAndRejectsUnknownTarget() {
        String sharedSecret = Base64.getEncoder().encodeToString(new byte[32]);
        InternalRequestSigner signer = new InternalRequestSigner(sharedSecret);

        assertEquals(signer.sign("GET", "/api/dq/validated-risk-inputs"),
                signer.signForTarget("reconciliation-service", "GET", "/api/dq/validated-risk-inputs"));
        assertThrows(IllegalStateException.class,
                () -> signer.signForTarget("unconfigured-service", "GET", "/api/dq/validated-risk-inputs"));
    }
}
