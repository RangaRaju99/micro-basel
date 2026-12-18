package com.baseltrack.entity;
import jakarta.persistence.*; import java.time.Instant; import java.util.UUID;
/**
 * Maps refresh token persistence data to the identity_schema schema. Table: refresh_tokens. Database keys and indexes are managed by the service migrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="refresh_tokens",schema="identity_schema")
public class RefreshToken extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="token_hash",nullable=false,unique=true,length=64) private String tokenHash;
 @Column(name="session_id",nullable=false) private UUID sessionId;
 @Column(name="user_id",nullable=false) private Long userId;
 @Column(name="expires_at",nullable=false) private Instant expiresAt;
 @Column(name="revoked_at") private Instant revokedAt;
 @Column(name="replaced_by_hash",length=64) private String replacedByHash;

 public Long getId(){return id;} public String getTokenHash(){return tokenHash;} public void setTokenHash(String v){tokenHash=v;}
 public UUID getSessionId(){return sessionId;} public void setSessionId(UUID v){sessionId=v;}
 public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
 public Instant getExpiresAt(){return expiresAt;} public void setExpiresAt(Instant v){expiresAt=v;}
 public Instant getRevokedAt(){return revokedAt;} public void setRevokedAt(Instant v){revokedAt=v;}
 public String getReplacedByHash(){return replacedByHash;} public void setReplacedByHash(String v){replacedByHash=v;}
}
