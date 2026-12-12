package com.baseltrack.repository;
import com.baseltrack.entity.AuditOutbox;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.Instant;
import java.util.List;
public interface AuditOutboxRepository extends JpaRepository<AuditOutbox,Long>{
 List<AuditOutbox> findTop50ByStatusInAndNextAttemptAtLessThanEqual(List<String> statuses,Instant nextAttemptAt);
}
