package com.baseltrack.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="roles", schema="identity_schema")
public class Role {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false, unique=true,length=100) private String name;
 @Column(length=500) private String description;
 @Column(nullable=false) private String status="ACTIVE";
 @Column(name="created_at",nullable=false) private Instant createdAt=Instant.now();
 public Long getId(){return id;} public String getName(){return name;} public void setName(String v){name=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
