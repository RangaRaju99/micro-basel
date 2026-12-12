package com.baseltrack.repository;
import com.baseltrack.entity.RegulatoryRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface RegulatoryRecordRepository extends JpaRepository<RegulatoryRecord,Long>{
    List<RegulatoryRecord> findByResourceTypeOrderByCreatedAtDesc(String resourceType);
}
