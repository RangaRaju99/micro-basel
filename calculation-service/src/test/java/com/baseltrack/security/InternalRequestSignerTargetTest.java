package com.baseltrack.security;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

class InternalRequestSignerTargetTest {
    @Test
    void outboundTargetUsesItsDistinctSecretAndFailsClosedWhenAbsent() {
        String inboundSecret = Base64.getEncoder().encodeToString(new byte[32]);
        byte[] outboundBytes = new byte[32];
        outboundBytes[0] = 1;
        String reconciliationSecret = Base64.getEncoder().encodeToString(outboundBytes);
        InternalRequestSigner signer = new InternalRequestSigner(inboundSecret, reconciliationSecret);

        assertNotEquals(signer.sign("GET", "/api/dq/validated-risk-inputs"),
                signer.signForTarget("reconciliation-service", "GET", "/api/dq/validated-risk-inputs"));
        assertThrows(IllegalStateException.class,
                () -> new InternalRequestSigner(inboundSecret, "").signForTarget(
                        "reconciliation-service", "GET", "/api/dq/validated-risk-inputs"));
    }
}
