package com.baseltrack.security;

import com.baseltrack.util.HeaderConstants;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.time.Instant;
import java.util.Base64;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InternalRequestSignerTest {
    private static final String SECRET = Base64.getEncoder().encodeToString(
            "abcdefghijklmnopqrstuvwxyzABCDEF".getBytes());

    private final InternalRequestSigner signer = new InternalRequestSigner(SECRET);

    @Test
    void acceptsValidSignedRequest() {
        MockHttpServletRequest request = signedRequest("nonce-1");

        assertDoesNotThrow(() -> signer.verify(request, "identity-service"));
    }

    @Test
    void rejectsTamperedIdentityHeader() {
        MockHttpServletRequest request = signedRequest("nonce-2");
        request.addHeader(HeaderConstants.USERNAME, "tampered");

        assertThrows(IllegalArgumentException.class,
                () -> signer.verify(request, "identity-service"));
    }

    @Test
    void rejectsReplayedNonce() {
        MockHttpServletRequest request = signedRequest("nonce-3");
        signer.verify(request, "identity-service");

        assertThrows(IllegalArgumentException.class,
                () -> signer.verify(request, "identity-service"));
    }

    private MockHttpServletRequest signedRequest(String nonce) {
        MockHttpServletRequest request = new MockHttpServletRequest("GET", "/api/users");
        String timestamp = Long.toString(Instant.now().toEpochMilli());
        request.addHeader(HeaderConstants.INTERNAL_TARGET, "identity-service");
        request.addHeader(HeaderConstants.CALLER_SERVICE, "api-gateway");
        request.addHeader(HeaderConstants.INTERNAL_TIMESTAMP, timestamp);
        request.addHeader(HeaderConstants.INTERNAL_NONCE, nonce);
        request.addHeader(HeaderConstants.USER_ID, "1");
        request.addHeader(HeaderConstants.USERNAME, "alice");
        request.addHeader(HeaderConstants.ROLES, "ADMIN");
        request.addHeader(HeaderConstants.PERMISSIONS, "USER_READ");
        request.addHeader(HeaderConstants.BANK_IDS, "bank-1");
        request.addHeader(HeaderConstants.SESSION_ID, UUID.randomUUID().toString());
        request.addHeader(HeaderConstants.CORRELATION_ID, UUID.randomUUID().toString());
        String signature = signer.sign("GET", "/api/users", null, "identity-service", "api-gateway",
                timestamp, nonce, "1", "alice", "ADMIN", "USER_READ", "bank-1",
                request.getHeader(HeaderConstants.SESSION_ID),
                request.getHeader(HeaderConstants.CORRELATION_ID));
        request.addHeader(HeaderConstants.INTERNAL_SIGNATURE, signature);
        return request;
    }
}
