package com.baseltrack.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="user_bank_access",schema="identity_schema",uniqueConstraints=@UniqueConstraint(columnNames={"user_id","bank_id"}/**
 * Maps user bank access persistence data to the identity_schema schema. Table: user_bank_access. Database keys and indexes are managed by the service migrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
))
public class UserBankAccess extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="user_id",nullable=false) private Long userId;
 @Column(name="bank_id",nullable=false) private Long bankId;
 @Column(nullable=false) private String status="ACTIVE";
 @Column(name="granted_at",nullable=false) private Instant grantedAt=Instant.now();
 public Long getId(){return id;} public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
 public Long getBankId(){return bankId;} public void setBankId(Long v){bankId=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
