package com.baseltrack.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.junit.jupiter.api.Test;

import java.util.Base64;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

class JwtTokenServiceTest {
    private static final String SECRET = Base64.getEncoder().encodeToString(
            "01234567890123456789012345678901".getBytes());

    @Test
    void createsHs256AccessTokenWithRequiredClaims() {
        JwtTokenService service = new JwtTokenService(SECRET, "baseltrack", "baseltrack-api", 900_000);

        String token = service.createAccessToken(
                "1", "alice", List.of("ADMIN"), List.of("USER_READ"), List.of("bank-1"), "session-1");
        Claims claims = Jwts.parser()
                .verifyWith(Keys.hmacShaKeyFor(Base64.getDecoder().decode(SECRET)))
                .build()
                .parseSignedClaims(token)
                .getPayload();

        assertEquals("alice", claims.getSubject());
        assertEquals("baseltrack", claims.getIssuer());
        assertEquals("access", claims.get("type"));
        assertEquals("session-1", claims.get("sessionId"));
    }
}
