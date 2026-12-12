package com.baseltrack.repository;
import com.baseltrack.entity.NotificationRecord;
import org.springframework.data.jpa.repository.JpaRepository;
public interface NotificationRepository extends JpaRepository<NotificationRecord,Long>{}
