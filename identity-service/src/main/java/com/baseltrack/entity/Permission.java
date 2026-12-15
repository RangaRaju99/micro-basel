package com.baseltrack.entity;
import jakarta.persistence.*;
@Entity @Table(name="permissions", schema="identity_schema")
public class Permission extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,unique=true,length=100) private String code;
 @Column(nullable=false,length=150) private String name;
 @Column(length=500) private String description;
 @Column(nullable=false) private String status="ACTIVE";
 public Long getId(){return id;} public String getCode(){return code;} public void setCode(String v){code=v;}
 public String getName(){return name;} public void setName(String v){name=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
