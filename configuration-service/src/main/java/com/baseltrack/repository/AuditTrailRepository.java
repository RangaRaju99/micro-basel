package com.baseltrack.repository; import com.baseltrack.entity.AuditTrail; import org.springframework.data.jpa.repository.JpaRepository; import java.util.Optional;
public interface AuditTrailRepository extends JpaRepository<AuditTrail,Long>{Optional<AuditTrail> findByEventId(java.util.UUID eventId);}
