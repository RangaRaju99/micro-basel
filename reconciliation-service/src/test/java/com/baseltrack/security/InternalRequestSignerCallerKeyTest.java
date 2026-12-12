package com.baseltrack.security;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;

import com.baseltrack.util.HeaderConstants;
import jakarta.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Base64;
import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import org.junit.jupiter.api.Test;
import org.springframework.mock.web.MockHttpServletRequest;

class InternalRequestSignerCallerKeyTest {
    private static final String GATEWAY_SECRET = secret((byte) 3);
    private static final String CALCULATION_SECRET = secret((byte) 4);

    @Test
    void acceptsCalculationRequestsOnlyWithTheCalculationToReconciliationKey() throws Exception {
        InternalRequestSigner signer = new InternalRequestSigner(GATEWAY_SECRET, CALCULATION_SECRET);
        assertDoesNotThrow(() -> signer.verify(
                request(CALCULATION_SECRET, "calculation-service", "calculation-nonce"),
                "reconciliation-service"));

        InternalRequestSigner gatewayOnly = new InternalRequestSigner(GATEWAY_SECRET, "");
        assertThrows(IllegalArgumentException.class, () -> gatewayOnly.verify(
                request(CALCULATION_SECRET, "calculation-service", "calculation-nonce-2"),
                "reconciliation-service"));
    }

    private static HttpServletRequest request(String secret, String caller, String nonce) throws Exception {
        String method = "GET";
        String path = "/api/dq/validated-risk-inputs";
        String target = "reconciliation-service";
        String timestamp = Long.toString(Instant.now().toEpochMilli());
        String userId = "42";
        String username = "employee";
        String roles = "ROLE_RISK_ANALYST";
        String permissions = "DQ_READ";
        String bankIds = "7";
        String sessionId = "session-2";
        String correlationId = "trace-2";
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
