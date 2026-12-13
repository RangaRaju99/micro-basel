package com.baseltrack.security;

import com.baseltrack.util.HeaderConstants;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

import java.time.Instant;
import java.util.Base64;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

class InternalRequestSignerTest {
    private static final String SECRET = Base64.getEncoder().encodeToString(
            "0123456789abcdef0123456789abcdef".getBytes());
    private final InternalRequestSigner signer = new InternalRequestSigner(SECRET);

    @Test
    void acceptsValidGatewayRequestAndRejectsReplay() {
        MockHttpServletRequest request = signedRequest("nonce-1");

        assertDoesNotThrow(() -> signer.verify(request, "ingestion-service"));
        assertThrows(IllegalArgumentException.class,
                () -> signer.verify(request, "ingestion-service"));
    }

    @Test
    void rejectsShortSigningSecret() {
        String shortSecret = Base64.getEncoder().encodeToString("too-short".getBytes());

        assertThrows(IllegalArgumentException.class,
                () -> new InternalRequestSigner(shortSecret));
    }

    @Test
    void rejectsMissingDuplicateAndUntrustedHeaders() {
        MockHttpServletRequest missing = new MockHttpServletRequest("GET", "/api/submissions");
        assertThrows(IllegalArgumentException.class,
                () -> signer.verify(missing, "ingestion-service"));

        MockHttpServletRequest duplicate = signedRequest("nonce-2");
        duplicate.addHeader(HeaderConstants.INTERNAL_NONCE, "another-nonce");
        assertThrows(IllegalArgumentException.class,
                () -> signer.verify(duplicate, "ingestion-service"));

        MockHttpServletRequest untrusted = signedRequest("nonce-3");
        untrusted.removeHeader(HeaderConstants.CALLER_SERVICE);
        untrusted.addHeader(HeaderConstants.CALLER_SERVICE, "reporting-service");
        assertThrows(IllegalArgumentException.class,
                () -> signer.verify(untrusted, "ingestion-service"));
    }

    @Test
    void rejectsWrongTargetMalformedOrExpiredTimestampAndLongNonce() {
        MockHttpServletRequest wrongTarget = signedRequest("nonce-4");
        assertThrows(IllegalArgumentException.class,
                () -> signer.verify(wrongTarget, "identity-service"));

        MockHttpServletRequest malformed = signedRequest("nonce-5");
        malformed.removeHeader(HeaderConstants.INTERNAL_TIMESTAMP);
        malformed.addHeader(HeaderConstants.INTERNAL_TIMESTAMP, "not-a-timestamp");
        assertThrows(IllegalArgumentException.class,
                () -> signer.verify(malformed, "ingestion-service"));

        MockHttpServletRequest expired = signedRequest("nonce-6");
        expired.removeHeader(HeaderConstants.INTERNAL_TIMESTAMP);
        expired.addHeader(HeaderConstants.INTERNAL_TIMESTAMP, "1");
        assertThrows(IllegalArgumentException.class,
                () -> signer.verify(expired, "ingestion-service"));

        MockHttpServletRequest longNonce = signedRequest("nonce-7");
        longNonce.removeHeader(HeaderConstants.INTERNAL_NONCE);
        longNonce.addHeader(HeaderConstants.INTERNAL_NONCE, "n".repeat(129));
        assertThrows(IllegalArgumentException.class,
                () -> signer.verify(longNonce, "ingestion-service"));
    }

    @Test
    void rejectsTamperedIdentityAndSignature() {
        MockHttpServletRequest tamperedIdentity = signedRequest("nonce-8");
        tamperedIdentity.removeHeader(HeaderConstants.USERNAME);
        tamperedIdentity.addHeader(HeaderConstants.USERNAME, "changed");
        assertThrows(IllegalArgumentException.class,
                () -> signer.verify(tamperedIdentity, "ingestion-service"));

        MockHttpServletRequest malformedSignature = signedRequest("nonce-9");
        malformedSignature.removeHeader(HeaderConstants.INTERNAL_SIGNATURE);
        malformedSignature.addHeader(HeaderConstants.INTERNAL_SIGNATURE, "not-base64!");
        assertThrows(IllegalArgumentException.class,
                () -> signer.verify(malformedSignature, "ingestion-service"));
    }

    @Test
    void rejectsDuplicateOptionalIdentityHeaders() {
        MockHttpServletRequest request = signedRequest("nonce-10");
        request.addHeader(HeaderConstants.USERNAME, "duplicate");

        assertThrows(IllegalArgumentException.class,
                () -> signer.verify(request, "ingestion-service"));
    }

    private MockHttpServletRequest signedRequest(String nonce) {
        MockHttpServletRequest request = new MockHttpServletRequest("POST", "/api/submissions");
        request.setQueryString("bankId=1");
        String timestamp = Long.toString(Instant.now().toEpochMilli());
        request.addHeader(HeaderConstants.INTERNAL_TARGET, "ingestion-service");
        request.addHeader(HeaderConstants.CALLER_SERVICE, "api-gateway");
        request.addHeader(HeaderConstants.INTERNAL_TIMESTAMP, timestamp);
        request.addHeader(HeaderConstants.INTERNAL_NONCE, nonce);
        request.addHeader(HeaderConstants.USER_ID, "1001");
        request.addHeader(HeaderConstants.USERNAME, "EMP1001");
        request.addHeader(HeaderConstants.ROLES, "Super Admin");
        request.addHeader(HeaderConstants.PERMISSIONS, "SUBMISSION_READ");
        request.addHeader(HeaderConstants.BANK_IDS, "1");
        request.addHeader(HeaderConstants.SESSION_ID, "session-1");
        request.addHeader(HeaderConstants.CORRELATION_ID, "trace-1");
        request.addHeader(HeaderConstants.INTERNAL_SIGNATURE, signer.sign(
                request.getMethod(), request.getRequestURI(), request.getQueryString(),
                "ingestion-service", "api-gateway", timestamp, nonce, "1001",
                "EMP1001", "Super Admin", "SUBMISSION_READ", "1",
                "session-1", "trace-1"));
        return request;
    }
}
