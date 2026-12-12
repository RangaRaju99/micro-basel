package com.baseltrack.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="password_reset_tokens", schema="identity_schema")
public class PasswordResetToken {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="token_hash", nullable=false, unique=true, length=64) private String tokenHash;
    @Column(name="user_id", nullable=false) private Long userId;
    @Column(name="expires_at", nullable=false) private Instant expiresAt;
    @Column(name="consumed_at") private Instant consumedAt;
    @Column(name="created_at", nullable=false) private Instant createdAt=Instant.now();
    public Long getId(){return id;} public String getTokenHash(){return tokenHash;} public void setTokenHash(String v){tokenHash=v;}
    public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
    public Instant getExpiresAt(){return expiresAt;} public void setExpiresAt(Instant v){expiresAt=v;}
    public Instant getConsumedAt(){return consumedAt;} public void setConsumedAt(Instant v){consumedAt=v;}
}
