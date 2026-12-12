package com.baseltrack.dto.response;
import java.time.Instant; import java.util.UUID;
public record SessionResponse(UUID sessionId,Long userId,Instant createdAt,Instant expiresAt,
 String status,Instant logoutAt,Instant revokedAt) {}
