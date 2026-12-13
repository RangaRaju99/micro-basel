package com.baseltrack.repository;
import com.baseltrack.entity.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
public interface NotificationEntityRepository extends JpaRepository<Notification,Long>{
    List<Notification> findByRecipientUserIdAndStatus(Long id,String status);
    Optional<Notification> findByRelatedEntityAndRelatedEntityId(String relatedEntity, String relatedEntityId);
}
