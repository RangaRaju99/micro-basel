package com.baseltrack.security;

import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;

/** Creates HS256 access tokens after authentication has been completed by the identity workflow.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Applies authentication, authorization, trusted-context, or request checks at this boundary.
 */
@Service
public class JwtTokenService {
    private final SecretKey key;
    private final String issuer;
    private final String audience;
    private final long expirationMs;

    public JwtTokenService(
            @Value("${jwt.secret}") String secret,
            @Value("${jwt.issuer}") String issuer,
            @Value("${jwt.audience}") String audience,
            @Value("${jwt.expiration-ms}") long expirationMs) {
        byte[] decoded = Base64.getDecoder().decode(secret);
        if (decoded.length < 32) {
            throw new IllegalArgumentException("JWT secret must decode to at least 32 bytes");
        }
        this.key = Keys.hmacShaKeyFor(decoded);
        this.issuer = issuer;
        this.audience = audience;
        this.expirationMs = expirationMs;
    }

    public String createAccessToken(
            String userId,
            String username,
            List<String> roles,
            List<String> permissions,
            List<String> bankIds,
            String sessionId) {
        Instant now = Instant.now();
        return Jwts.builder()
                .subject(username)
                .issuer(issuer)
                .audience()
                .add(audience)
                .and()
                .issuedAt(Date.from(now))
                .expiration(Date.from(now.plusMillis(expirationMs)))
                .id(java.util.UUID.randomUUID().toString())
                .claim("type", "access")
                .claim("userId", userId)
                .claim("sessionId", sessionId)
                .claim("roles", roles)
                .claim("permissions", permissions)
                .claim("bankIds", bankIds)
                .signWith(key, Jwts.SIG.HS256)
                .compact();
    }
}
