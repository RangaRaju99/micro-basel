package com.baseltrack.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.List;

/** Validates access tokens using the shared HS256 signing secret.
 *
 * Module: API Gateway
 *
 * Module Owner(s): Not specified in the provided ownership matrix
 *
 * Responsibilities:
 * - Applies authentication, authorization, trusted-context, or request checks at this boundary.
 */
@Service
public class JwtService {
    private final SecretKey key;
    private final String issuer;
    private final String audience;

    public JwtService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.issuer}") String issuer,
            @Value("${jwt.audience}") String audience) {
        byte[] decoded = Base64.getDecoder().decode(secret);
        if (decoded.length < 32) {
            throw new IllegalArgumentException("JWT secret must decode to at least 32 bytes");
        }
        this.key = Keys.hmacShaKeyFor(decoded);
        this.issuer = issuer;
        this.audience = audience;
    }

    public Claims validate(String token) {
        Jws<Claims> parsed = Jwts.parser()
                .verifyWith(key)
                .requireIssuer(issuer)
                .requireAudience(audience)
                .build()
                .parseSignedClaims(token);

        if (!"HS256".equals(parsed.getHeader().getAlgorithm())) {
            throw new JwtException("Only HS256 access tokens are accepted");
        }

        Claims claims = parsed.getPayload();
        requireText(claims, Claims.SUBJECT);
        requireText(claims, "userId");
        requireText(claims, "sessionId");
        requireList(claims, "roles");
        requireList(claims, "permissions");
        requireList(claims, "bankIds");
        if (!"access".equals(claims.get("type", String.class))) {
            throw new JwtException("Token type must be access");
        }
        return claims;
    }

    private static void requireText(Claims claims, String name) {
        String value = claims.get(name, String.class);
        if (value == null || value.isBlank()) {
            throw new JwtException("Required JWT claim is missing: " + name);
        }
    }

    private static void requireList(Claims claims, String name) {
        List<?> value = claims.get(name, List.class);
        if (value == null) {
            throw new JwtException("Required JWT claim is missing: " + name);
        }
    }
}
