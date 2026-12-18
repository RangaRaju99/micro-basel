package com.baseltrack.entity;

import jakarta.persistence.*;

/**
 * Maps password persistence data to the identity_schema schema. Table: password_policies. Database keys and indexes are managed by the service migrations.
 *
 * Module: Identity & Access Service
 *
 * Module Owner(s): Raju, Charan, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="password_policies", schema="identity_schema")
public class PasswordPolicy extends BaseEntity {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(name="minimum_length", nullable=false) private int minimumLength=12;
    @Column(name="maximum_length", nullable=false) private int maximumLength=128;
    @Column(name="expiry_days", nullable=false) private int expiryDays=90;
    @Column(name="lockout_attempts", nullable=false) private int lockoutAttempts=5;
    @Column(name="require_uppercase", nullable=false) private boolean requireUppercase=true;
    @Column(name="require_lowercase", nullable=false) private boolean requireLowercase=true;
    @Column(name="require_digit", nullable=false) private boolean requireDigit=true;
    @Column(name="require_special", nullable=false) private boolean requireSpecial=true;
    @Column(name="history_count", nullable=false) private int historyCount=5;
    public Long getId(){return id;} public int getMinimumLength(){return minimumLength;} public int getMaximumLength(){return maximumLength;}
    public int getExpiryDays(){return expiryDays;} public int getLockoutAttempts(){return lockoutAttempts;}
    public void setMinimumLength(int value){minimumLength=value;} public void setMaximumLength(int value){maximumLength=value;}
    public void setExpiryDays(int value){expiryDays=value;} public void setLockoutAttempts(int value){lockoutAttempts=value;}
    public boolean isRequireUppercase(){return requireUppercase;} public void setRequireUppercase(boolean value){requireUppercase=value;}
    public boolean isRequireLowercase(){return requireLowercase;} public void setRequireLowercase(boolean value){requireLowercase=value;}
    public boolean isRequireDigit(){return requireDigit;} public void setRequireDigit(boolean value){requireDigit=value;}
    public boolean isRequireSpecial(){return requireSpecial;} public void setRequireSpecial(boolean value){requireSpecial=value;}
    public int getHistoryCount(){return historyCount;} public void setHistoryCount(int value){historyCount=value;}
}
