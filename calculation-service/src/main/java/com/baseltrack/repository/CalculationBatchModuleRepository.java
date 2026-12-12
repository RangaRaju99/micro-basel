package com.baseltrack.repository;

import com.baseltrack.entity.CalculationBatchModule;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CalculationBatchModuleRepository extends JpaRepository<CalculationBatchModule, Long> {
    List<CalculationBatchModule> findByBatchIdOrderByModuleType(Long batchId);
}
