package com.baseltrack.security;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.baseltrack.util.HeaderConstants;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import java.util.List;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class InternalRequestSignerCallerKeyTest {
    private static final String GATEWAY_SECRET = secret((byte) 1);
    private static final String IDENTITY_SECRET = secret((byte) 2);

    @Test
    void acceptsIdentityRequestsOnlyWithTheIdentityToConfigurationKey() throws Exception {
        InternalRequestSigner signer = new InternalRequestSigner(GATEWAY_SECRET, IDENTITY_SECRET);
        assertDoesNotThrow(() -> signer.verify(
                request(IDENTITY_SECRET, "identity-service", "identity-nonce"),
                "configuration-service"));

        InternalRequestSigner gatewayOnly = new InternalRequestSigner(GATEWAY_SECRET, "");
        assertThrows(IllegalArgumentException.class, () -> gatewayOnly.verify(
                request(IDENTITY_SECRET, "identity-service", "identity-nonce-2"),
                "configuration-service"));
    }

    private static HttpServletRequest request(String secret, String caller, String nonce) throws Exception {
        String method = "POST";
        String path = "/internal/audit";
        String target = "configuration-service";
        String timestamp = Long.toString(Instant.now().toEpochMilli());
        String userId = "42";
        String username = "employee";
        String roles = "ROLE_AUDITOR";
        String permissions = "AUDIT_CREATE";
        String bankIds = "7";
        String sessionId = "session-1";
        String correlationId = "trace-1";
        String signature = signature(secret, method, path, null, target, caller, timestamp, nonce,
                userId, username, roles, permissions, bankIds, sessionId, correlationId);

        MockHttpServletRequest request = new MockHttpServletRequest();
        request.setMethod(method);
        request.setRequestURI(path);
        request.addHeader(HeaderConstants.INTERNAL_TARGET, target);
        request.addHeader(HeaderConstants.CALLER_SERVICE, caller);
        request.addHeader(HeaderConstants.INTERNAL_TIMESTAMP, timestamp);
        request.addHeader(HeaderConstants.INTERNAL_NONCE, nonce);
        request.addHeader(HeaderConstants.INTERNAL_SIGNATURE, signature);
        request.addHeader(HeaderConstants.USER_ID, userId);
        request.addHeader(HeaderConstants.USERNAME, username);
        request.addHeader(HeaderConstants.ROLES, roles);
        request.addHeader(HeaderConstants.PERMISSIONS, permissions);
        request.addHeader(HeaderConstants.BANK_IDS, bankIds);
        request.addHeader(HeaderConstants.SESSION_ID, sessionId);
        request.addHeader(HeaderConstants.CORRELATION_ID, correlationId);
        return request;
    }

    private static String signature(String secret, String... values) throws Exception {
        Mac mac = Mac.getInstance("HmacSHA256");
        mac.init(new SecretKeySpec(Base64.getDecoder().decode(secret), "HmacSHA256"));
        for (String value : values) {
            byte[] bytes = value == null ? new byte[0] : value.getBytes(StandardCharsets.UTF_8);
            mac.update(intBytes(bytes.length));
            mac.update(bytes);
        }
        return Base64.getEncoder().encodeToString(mac.doFinal());
    }

    private static byte[] intBytes(int value) {
        return new byte[] {
                (byte) (value >>> 24), (byte) (value >>> 16), (byte) (value >>> 8), (byte) value
        };
    }

    private static String secret(byte value) {
        byte[] bytes = new byte[32];
        java.util.Arrays.fill(bytes, value);
        return Base64.getEncoder().encodeToString(bytes);
    }
}
