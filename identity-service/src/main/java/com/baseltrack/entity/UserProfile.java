package com.baseltrack.entity;
import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps user profile persistence data to the identity_schema schema. Table: user_profiles. Database keys and indexes are managed by the service migrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="user_profiles",schema="identity_schema")
public class UserProfile extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="user_id",nullable=false,unique=true) private Long userId;
 @Column(name="display_name",length=200) private String displayName;
 @Column(length=100) private String timezone;
 @Column(length=20) private String locale;

 public Long getId(){return id;} public Long getUserId(){return userId;} public void setUserId(Long v){userId=v;}
 public String getDisplayName(){return displayName;} public void setDisplayName(String v){displayName=v;}
 public String getTimezone(){return timezone;} public void setTimezone(String v){timezone=v;}
 public String getLocale(){return locale;} public void setLocale(String v){locale=v;}

}
