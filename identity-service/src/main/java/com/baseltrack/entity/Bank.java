package com.baseltrack.entity;
import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps bank persistence data to the identity_schema schema. Table: banks. Database keys and indexes are managed by the service migrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="banks", schema="identity_schema")
public class Bank extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=30) private String code;
 @Column(nullable=false,length=255) private String name;
 @Column(length=100) private String country;
 @Column(nullable=false) private String status="ACTIVE";

 public Long getId(){return id;} public String getCode(){return code;} public void setCode(String v){code=v;}
 public String getName(){return name;} public void setName(String v){name=v;} public String getStatus(){return status;}
 public String getCountry(){return country;} public void setCountry(String v){country=v;} public void setStatus(String v){status=v;}
}
