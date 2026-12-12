package com.baseltrack.entity;

import jakarta.persistence.*;
import java.time.Instant;

@Entity @Table(name="users", schema="identity_schema")
public class User {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false, unique=true, length=100) private String username;
    @Column(nullable=false, unique=true) private String email;
    @Column(name="first_name", length=100) private String firstName;
    @Column(name="last_name", length=100) private String lastName;
    @Column(name="mobile_number", length=30) private String mobileNumber;
    @Column(name="password_hash", nullable=false) private String passwordHash;
    @Column(nullable=false) private String status="ACTIVE";
    @Column(name="failed_login_attempts", nullable=false) private int failedLoginAttempts;
    @Column(name="account_locked", nullable=false) private boolean accountLocked;
    @Column(name="password_changed_at") private Instant passwordChangedAt;
    @Column(name="password_expires_at") private Instant passwordExpiresAt;
    @Column(name="last_login_at") private Instant lastLoginAt;
    @Column(name="created_at", nullable=false) private Instant createdAt=Instant.now();
    @Column(name="updated_at", nullable=false) private Instant updatedAt=Instant.now();
    @Version private long version;
    public Long getId(){return id;} public void setId(Long value){id=value;} public String getUsername(){return username;} public void setUsername(String v){username=v;}
    public String getEmail(){return email;} public void setEmail(String v){email=v;}
    public String getFirstName(){return firstName;} public void setFirstName(String v){firstName=v;}
    public String getLastName(){return lastName;} public void setLastName(String v){lastName=v;}
    public String getMobileNumber(){return mobileNumber;} public void setMobileNumber(String v){mobileNumber=v;}
    public String getPasswordHash(){return passwordHash;} public void setPasswordHash(String v){passwordHash=v;}
    public String getStatus(){return status;} public void setStatus(String v){status=v;}
    public int getFailedLoginAttempts(){return failedLoginAttempts;} public void setFailedLoginAttempts(int v){failedLoginAttempts=v;}
    public boolean isAccountLocked(){return accountLocked;} public void setAccountLocked(boolean v){accountLocked=v;}
    public Instant getPasswordChangedAt(){return passwordChangedAt;} public void setPasswordChangedAt(Instant v){passwordChangedAt=v;}
    public Instant getPasswordExpiresAt(){return passwordExpiresAt;} public void setPasswordExpiresAt(Instant v){passwordExpiresAt=v;}
    public Instant getLastLoginAt(){return lastLoginAt;} public void setLastLoginAt(Instant v){lastLoginAt=v;}
    public Instant getCreatedAt(){return createdAt;} public Instant getUpdatedAt(){return updatedAt;} public void setUpdatedAt(Instant v){updatedAt=v;}
}
