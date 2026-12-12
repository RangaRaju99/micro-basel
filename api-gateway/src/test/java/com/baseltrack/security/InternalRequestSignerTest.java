package com.baseltrack.security;

import org.junit.jupiter.api.Test;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;

class InternalRequestSignerTest {
    private static final String SECRET = Base64.getEncoder().encodeToString(
            "abcdefghijklmnopqrstuvwxyzABCDEF".getBytes());

    private final InternalRequestSigner signer = new InternalRequestSigner(SECRET);

    @Test
    void producesDeterministicSignatureForSameValues() {
        String first = signer.sign("GET", "/api/users", "identity-service", "api-gateway",
                "1700000000000", "nonce-1", "1", "alice", "ADMIN", "USER_READ", "bank-1",
                "session-1", "trace-1");
        String second = signer.sign("GET", "/api/users", "identity-service", "api-gateway",
                "1700000000000", "nonce-1", "1", "alice", "ADMIN", "USER_READ", "bank-1",
                "session-1", "trace-1");

        assertEquals(first, second);
    }

    @Test
    void changesSignatureWhenTrustedValueIsModified() {
        String original = signer.sign("GET", "/api/users", "identity-service", "api-gateway",
                "1700000000000", "nonce-1", "1", "alice", "ADMIN", "USER_READ", "bank-1",
                "session-1", "trace-1");
        String tampered = signer.sign("GET", "/api/users", "identity-service", "api-gateway",
                "1700000000000", "nonce-1", "1", "tampered", "ADMIN", "USER_READ", "bank-1",
                "session-1", "trace-1");

        assertNotEquals(original, tampered);
    }
}
