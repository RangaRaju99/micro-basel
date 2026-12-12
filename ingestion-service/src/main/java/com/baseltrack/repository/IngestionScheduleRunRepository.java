package com.baseltrack.repository;
import com.baseltrack.entity.IngestionScheduleRun;
import org.springframework.data.domain.*;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface IngestionScheduleRunRepository extends JpaRepository<IngestionScheduleRun,Long>{
 List<IngestionScheduleRun> findByScheduleId(Long id);
 Page<IngestionScheduleRun> findByScheduleId(Long id,Pageable pageable);
 long countByStatus(String status);
}
