package com.baseltrack.entity;

import jakarta.persistence.*;
import java.time.Instant;

/**
 * Maps password reset token persistence data to the identity_schema schema. Table: password_reset_tokens. Database keys and indexes are managed by the service migrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="password_reset_tokens", schema="identity_schema")
public class PasswordResetToken extends BaseEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="token_hash", nullable=false, unique=true, length=64) private String tokenHash;
    @Column(name="user_id", nullable=false) private Long userId;
    @Column(name="expires_at", nullable=false) private Instant expiresAt;
    @Column(name="consumed_at") private Instant consumedAt;

    public Long getId(){return id;} public String getTokenHash(){return tokenHash;} public void setTokenHash(String v){tokenHash=v;}
    public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
    public Instant getExpiresAt(){return expiresAt;} public void setExpiresAt(Instant v){expiresAt=v;}
    public Instant getConsumedAt(){return consumedAt;} public void setConsumedAt(Instant v){consumedAt=v;}
}
