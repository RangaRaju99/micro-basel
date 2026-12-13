package com.baseltrack.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import javax.crypto.SecretKey;
import java.time.Instant;
import java.util.Base64;
import java.util.Date;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class JwtServiceTest {
    private static final String SECRET = Base64.getEncoder().encodeToString(
            "01234567890123456789012345678901".getBytes());
    private static final String ISSUER = "baseltrack";
    private static final String AUDIENCE = "baseltrack-api";

    private final JwtService service = new JwtService(SECRET, ISSUER, AUDIENCE);

    @Test
    void validatesHs256AccessTokenWithRequiredClaims() {
        Claims claims = service.validate(token("HS256", ISSUER, AUDIENCE));

        assertEquals("alice", claims.getSubject());
        assertEquals("session-1", claims.get("sessionId"));
    }

    @Test
    void rejectsWrongIssuer() {
        assertThrows(JwtException.class, () -> service.validate(token("HS256", "other", AUDIENCE)));
    }

    @Test
    void rejectsWrongAudience() {
        assertThrows(JwtException.class, () -> service.validate(token("HS256", ISSUER, "other")));
    }

    @Test
    void rejectsExpiredAccessToken() {
        assertThrows(JwtException.class, () -> service.validate(
                token("HS256", ISSUER, AUDIENCE, Instant.now().minusSeconds(1))));
    }

    @Test
    void rejectsNonHs256Algorithm() {
        assertThrows(JwtException.class, () -> service.validate(token("HS384", ISSUER, AUDIENCE)));
    }

    @Test
    void rejectsMissingRequiredClaim() {
        String token = Jwts.builder()
                .subject("alice")
                .issuer(ISSUER)
                .audience().add(AUDIENCE).and()
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(Instant.now().plusSeconds(300)))
                .claim("type", "access")
                .claim("userId", "1")
                .claim("roles", List.of("ADMIN"))
                .claim("permissions", List.of("USER_READ"))
                .claim("bankIds", List.of("bank-1"))
                .signWith(key(), Jwts.SIG.HS256)
                .compact();

        assertThrows(JwtException.class, () -> service.validate(token));
    }

    private static String token(String algorithm, String issuer, String audience) {
        return token(algorithm, issuer, audience, Instant.now().plusSeconds(300));
    }

    private static String token(String algorithm, String issuer, String audience, Instant expiresAt) {
        return Jwts.builder()
                .subject("alice")
                .issuer(issuer)
                .audience().add(audience).and()
                .issuedAt(Date.from(Instant.now()))
                .expiration(Date.from(expiresAt))
                .claim("type", "access")
                .claim("userId", "1")
                .claim("sessionId", "session-1")
                .claim("roles", List.of("ADMIN"))
                .claim("permissions", List.of("USER_READ"))
                .claim("bankIds", List.of("bank-1"))
                .signWith(key(), algorithm.equals("HS384") ? Jwts.SIG.HS384 : Jwts.SIG.HS256)
                .compact();
    }

    private static SecretKey key() {
        return Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET));
    }
}
