package com.baseltrack.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Set;

/**
 * Enforces targeted internal request signer security or request-boundary behavior.
 *
 * Module: API Gateway
 *
 * Module Owner(s): Not specified in the provided ownership matrix
 *
 * Responsibilities:
 * - Applies authentication, authorization, trusted-context, or request checks at this boundary.
 */
@Component
public class TargetedInternalRequestSigner {
    private static final Set<String> ALLOWED_TARGETS = Set.of(
            "identity-service",
            "configuration-service",
            "ingestion-service",
            "calculation-service",
            "reconciliation-service",
            "reporting-service",
            "notification-service");
    private final byte[] key;

    public TargetedInternalRequestSigner(
            @Value("${internal-signing.secret}") String secret) {
        this.key = decode(secret);
    }

    public String sign(String target, String... values) {
        if (!ALLOWED_TARGETS.contains(target)) {
            throw new IllegalArgumentException("No internal signing target is configured: " + target);
        }
        try {
            Mac mac = Mac.getInstance("HmacSHA256");
            mac.init(new SecretKeySpec(key, "HmacSHA256"));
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

    private static byte[] decode(String secret) {
        byte[] decoded = Base64.getDecoder().decode(secret);
        if (decoded.length < 32) {
            throw new IllegalArgumentException("Internal signing secret must decode to at least 32 bytes");
        }
        return decoded;
    }

    private static byte[] intBytes(int value) {
        return new byte[] {
                (byte) (value >>> 24), (byte) (value >>> 16),
                (byte) (value >>> 8), (byte) value
        };
    }
}
