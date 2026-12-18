package com.baseltrack.entity; import jakarta.persistence.*; import java.time.*;
/**
 * Maps regulatory query persistence data to the notification_schema schema. Table: regulatory_queries. Database keys and indexes are managed by the service migrations.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="regulatory_queries",schema="notification_schema")
public class RegulatoryQuery extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(nullable=false,length=250) private String title;
 @Column(nullable=false,columnDefinition="text") private String description;
 @Column(name="report_id") private Long reportId;
 @Column(name="bank_id") private Long bankId;
 @Column(nullable=false) private String priority="NORMAL";
 @Column(name="assigned_role",length=100) private String assignedRole;
 @Column(name="assigned_user_id") private Long assignedUserId;
 @Column(name="due_date") private LocalDate dueDate;
 @Column(nullable=false) private String status="OPEN";


 @Column(name="closed_at") private Instant closedAt;
 @Version private long version;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public String getTitle(){return title;} public void setTitle(String v){title=v;}
 public String getDescription(){return description;} public void setDescription(String v){description=v;}
 public Long getReportId(){return reportId;} public void setReportId(Long v){reportId=v;}
 public Long getBankId(){return bankId;} public void setBankId(Long v){bankId=v;}
 public String getPriority(){return priority;} public void setPriority(String v){priority=v;}
 public String getAssignedRole(){return assignedRole;} public void setAssignedRole(String v){assignedRole=v;}
 public Long getAssignedUserId(){return assignedUserId;} public void setAssignedUserId(Long v){assignedUserId=v;}
 public LocalDate getDueDate(){return dueDate;} public void setDueDate(LocalDate v){dueDate=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}

 public Instant getClosedAt(){return closedAt;} public void setClosedAt(Instant v){closedAt=v;}

}
