package com.baseltrack.entity;
import jakarta.persistence.*; import java.time.Instant;
@Entity @Table(name="system_configurations",schema="configuration_schema")
public class SystemConfiguration extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="config_key",nullable=false,unique=true,length=200) private String configKey;
 @Column(name="config_value",nullable=false,columnDefinition="text") private String configValue;
 @Column(name="module_id") private Long moduleId;
 @Column(length=500) private String description;
 @Column(nullable=false) private String status="ACTIVE";


 @Version private long version;
 public Long getId(){return id;}
 public String getConfigKey(){return configKey;} public void setConfigKey(String v){configKey=v;}
 public String getConfigValue(){return configValue;} public void setConfigValue(String v){configValue=v;}
 public Long getModuleId(){return moduleId;} public void setModuleId(Long v){moduleId=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}

 public long getVersion(){return version;}
}
