package com.baseltrack.entity;import jakarta.persistence.*;import java.time.Instant;/**
 * Maps notification records to the notification_schema schema.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Persists service-owned notification state and inherited audit metadata.
 */
@Entity @Table(name="notification_records")public class NotificationRecord extends BaseEntity {@Id @GeneratedValue(strategy=GenerationType.IDENTITY)private Long id;@Column(nullable=false)private String name;@Column(nullable=false)private String status="ACTIVE";protected NotificationRecord(){}public NotificationRecord(String name){this.name=name;}public Long getId(){return id;}public String getName(){return name;}public void setName(String n){name=n;}public String getStatus(){return status;}}
