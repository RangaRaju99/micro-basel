package com.baseltrack.repository;
import com.baseltrack.entity.IngestionSchedule;
import org.springframework.data.jpa.repository.*;
import java.util.List;
public interface IngestionScheduleRepository extends JpaRepository<IngestionSchedule,Long>, JpaSpecificationExecutor<IngestionSchedule>{List<IngestionSchedule> findByStatus(String status);}
