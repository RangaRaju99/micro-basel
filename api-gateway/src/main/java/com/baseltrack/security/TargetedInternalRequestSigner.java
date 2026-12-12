package com.baseltrack.security;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;
import java.nio.charset.StandardCharsets;
import java.security.InvalidKeyException;
import java.security.NoSuchAlgorithmException;
import java.util.Base64;
import java.util.Map;

@Component
public class TargetedInternalRequestSigner {
    private final Map<String, byte[]> keys;

    public TargetedInternalRequestSigner(
            @Value("${gateway.identity-signing-secret}") String identity,
            @Value("${gateway.configuration-signing-secret}") String configuration,
            @Value("${gateway.ingestion-signing-secret}") String ingestion,
            @Value("${gateway.calculation-signing-secret}") String calculation,
            @Value("${gateway.reconciliation-signing-secret}") String reconciliation,
            @Value("${gateway.reporting-signing-secret}") String reporting,
            @Value("${gateway.notification-signing-secret}") String notification) {
        keys = Map.of(
                "identity-service", decode(identity),
                "configuration-service", decode(configuration),
                "ingestion-service", decode(ingestion),
                "calculation-service", decode(calculation),
                "reconciliation-service", decode(reconciliation),
                "reporting-service", decode(reporting),
                "notification-service", decode(notification));
    }

    public String sign(String target, String... values) {
        byte[] key = keys.get(target);
        if (key == null) {
            throw new IllegalArgumentException("No internal signing credential for target: " + target);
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
