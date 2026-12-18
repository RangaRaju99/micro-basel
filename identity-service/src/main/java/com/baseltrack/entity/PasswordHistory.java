package com.baseltrack.entity;
import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps password history persistence data to the identity_schema schema. Table: password_history. Database keys and indexes are managed by the service migrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="password_history",schema="identity_schema")
public class PasswordHistory extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="user_id",nullable=false) private Long userId;
 @Column(name="password_hash",nullable=false) private String passwordHash;
 @Column(name="changed_at",nullable=false) private Instant changedAt=Instant.now();
 public Long getId(){return id;} public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
 public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
 public Instant getChangedAt(){return changedAt;}
}
