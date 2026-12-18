package com.baseltrack.security;

import com.baseltrack.util.HeaderConstants;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.SecretKey;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.Base64;
import java.util.Collections;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

/** Verifies and signs trusted internal requests with a secret separate from JWT_SECRET.
 *
 * Module: Basel IV Calculation Service
 *
 * Module Owner(s): Naveen
 *
 * Responsibilities:
 * - Applies authentication, authorization, trusted-context, or request checks at this boundary.
 */
@Component
public class InternalRequestSigner {
    private static final long MAX_AGE_MS = 300_000L;
    private static final Set<String> ALLOWED_CALLERS = Set.of("api-gateway", "reporting-service");
    private static final Set<String> ALLOWED_TARGETS = Set.of("reconciliation-service");
    private final SecretKey key;
    private final ConcurrentHashMap<String, Long> replayCache = new ConcurrentHashMap<>();

    public InternalRequestSigner(@Value("${internal-signing.secret}") String secret) {
        this.key = decode(secret, "Inbound internal signing secret");
    }

    public void verify(HttpServletRequest request, String expectedTarget) {
        String method = request.getMethod();
        String path = request.getRequestURI();
        String target = required(request, HeaderConstants.INTERNAL_TARGET);
        String caller = required(request, HeaderConstants.CALLER_SERVICE);
        String timestamp = required(request, HeaderConstants.INTERNAL_TIMESTAMP);
        String nonce = required(request, HeaderConstants.INTERNAL_NONCE);
        String signature = required(request, HeaderConstants.INTERNAL_SIGNATURE);

        if (!ALLOWED_CALLERS.contains(caller) || !expectedTarget.equals(target)) {
            throw new IllegalArgumentException("Untrusted internal caller");
        }
        long issuedAt;
        try {
            issuedAt = Long.parseLong(timestamp);
        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException("Invalid internal timestamp", exception);
        }
        long now = Instant.now().toEpochMilli();
        if (Math.abs(now - issuedAt) > MAX_AGE_MS) {
            throw new IllegalArgumentException("Expired internal request");
        }
        if (nonce.length() > 128) {
            throw new IllegalArgumentException("Invalid internal nonce");
        }

        String expected = signWithKey(key, method, path, request.getQueryString(), target, caller, timestamp, nonce,
                value(request, HeaderConstants.USER_ID),
                value(request, HeaderConstants.USERNAME),
                value(request, HeaderConstants.ROLES),
                value(request, HeaderConstants.PERMISSIONS),
                value(request, HeaderConstants.BANK_IDS),
                value(request, HeaderConstants.SESSION_ID),
                value(request, HeaderConstants.CORRELATION_ID));
        if (!MessageDigest.isEqual(
                Base64.getDecoder().decode(signature),
                Base64.getDecoder().decode(expected))) {
            throw new IllegalArgumentException("Invalid internal request signature");
        }
        replayCache.entrySet().removeIf(entry -> entry.getValue() < now - MAX_AGE_MS);
        String replayKey = caller + ":" + nonce;
        if (replayCache.putIfAbsent(replayKey, now) != null) {
            throw new IllegalArgumentException("Replayed internal request");
        }
    }

    public String sign(String... values) {
        return signWithKey(key, values);
    }

    public String signForTarget(String target, String... values) {
        if (!ALLOWED_TARGETS.contains(target)) {
            throw new IllegalStateException("No internal signing target is configured: " + target);
        }
        return signWithKey(key, values);
    }

    private static String signWithKey(SecretKey secretKey, String... values) {
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(secretKey);
            for (String value : values) {
                byte[] bytes = value == null ? new byte[0] : value.getBytes(StandardCharsets.UTF_8);
                mac.update(intBytes(bytes.length));
                mac.update(bytes);
            }
            return Base64.getEncoder().encodeToString(mac.doFinal());
        } catch (NoSuchAlgorithmException | InvalidKeyException exception) {
            throw new IllegalStateException("Internal request signer is unavailable", exception);
        }
    }

    private static SecretKey decode(String secret, String label) {
        try {
            byte[] decoded = Base64.getDecoder().decode(secret);
            if (decoded.length < 32) {
                throw new IllegalArgumentException(label + " must decode to at least 32 bytes");
            }
            return new SecretKeySpec(decoded, "HmacSHA256");
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(label + " is invalid", exception);
        }
    }

    private static String required(HttpServletRequest request, String header) {
        var values = Collections.list(request.getHeaders(header));
        if (values.size() != 1 || values.get(0).isBlank()) {
            throw new IllegalArgumentException("Missing internal header: " + header);
        }
        return values.get(0);
    }

    private static String value(HttpServletRequest request, String header) {
        var values = Collections.list(request.getHeaders(header));
        if (values.isEmpty()) {
            return "";
        }
        if (values.size() != 1) {
            throw new IllegalArgumentException("Duplicate internal header: " + header);
        }
        return values.get(0);
    }

    private static byte[] intBytes(int value) {
        return new byte[] {
                (byte) (value >>> 24),
                (byte) (value >>> 16),
                (byte) (value >>> 8),
                (byte) value
        };
    }
}
