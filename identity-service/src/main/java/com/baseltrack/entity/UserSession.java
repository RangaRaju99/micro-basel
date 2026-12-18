package com.baseltrack.entity;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

/**
 * Maps user session persistence data to the identity_schema schema. Table: user_sessions. Database keys and indexes are managed by the service migrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="user_sessions", schema="identity_schema")
public class UserSession extends BaseEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="session_id", nullable=false, unique=true) private UUID sessionId;
    @Column(name="user_id", nullable=false) private Long userId;

    @Column(name="expires_at", nullable=false) private Instant expiresAt;
    @Column(nullable=false) private String status="ACTIVE";
    @Column(name="logout_at") private Instant logoutAt;
    @Column(name="revoked_at") private Instant revokedAt;
    @Column(name="refresh_token_hash", length=64) private String refreshTokenHash;
    @Column(columnDefinition="text") private String metadata;
    public Long getId(){return id;} public UUID getSessionId(){return sessionId;} public void setSessionId(UUID v){sessionId=v;}
    public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
     public Instant getExpiresAt(){return expiresAt;} public void setExpiresAt(Instant v){expiresAt=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public Instant getLogoutAt(){return logoutAt;} public void setLogoutAt(Instant v){logoutAt=v;}
    public Instant getRevokedAt(){return revokedAt;} public void setRevokedAt(Instant v){revokedAt=v;}
    public String getRefreshTokenHash(){return refreshTokenHash;} public void setRefreshTokenHash(String v){refreshTokenHash=v;}
}
