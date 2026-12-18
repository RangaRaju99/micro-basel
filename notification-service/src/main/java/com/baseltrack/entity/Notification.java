package com.baseltrack.entity; import jakarta.persistence.*; import java.time.Instant;
/**
 * Maps notification persistence data to the notification_schema schema. Table: notifications. Database keys and indexes are managed by the service migrations.
 *
 * Module: Query & Notification Service
 *
 * Module Owner(s): Gowtham, Sankarrao, Subiksha
 *
 * Responsibilities:
 * - Defines the persistent state and mapping owned by the service.
 */
@Entity @Table(name="notifications",schema="notification_schema")
public class Notification extends BaseEntity {
 @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
 @Column(name="recipient_user_id") private Long recipientUserId;
 @Column(name="recipient_role",length=100) private String recipientRole;
 @Column(name="notification_type",nullable=false,length=100) private String notificationType;
 @Column(nullable=false,length=1000) private String message;
 @Column(name="related_entity",length=100) private String relatedEntity;
 @Column(name="related_entity_id",length=100) private String relatedEntityId;
 @Column(nullable=false) private String status="UNREAD";

 @Column(name="read_at") private Instant readAt;
 public Long getId(){return id;} public void setId(Long v){id=v;}
 public Long getRecipientUserId(){return recipientUserId;} public void setRecipientUserId(Long v){recipientUserId=v;}
 public String getRecipientRole(){return recipientRole;} public void setRecipientRole(String v){recipientRole=v;}
 public String getNotificationType(){return notificationType;} public void setNotificationType(String v){notificationType=v;}
 public String getMessage(){return message;} public void setMessage(String v){message=v;}
 public String getRelatedEntity(){return relatedEntity;} public void setRelatedEntity(String v){relatedEntity=v;}
 public String getRelatedEntityId(){return relatedEntityId;} public void setRelatedEntityId(String v){relatedEntityId=v;}
 public String getStatus(){return status;} public void setStatus(String v){status=v;}
}
