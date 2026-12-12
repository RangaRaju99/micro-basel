package com.baseltrack.repository; import com.baseltrack.entity.CalculationSnapshot; import org.springframework.data.jpa.repository.JpaRepository; import java.util.List;
public interface CalculationSnapshotRepository extends JpaRepository<CalculationSnapshot,Long>{List<CalculationSnapshot> findByCalculationRunId(Long id);}
