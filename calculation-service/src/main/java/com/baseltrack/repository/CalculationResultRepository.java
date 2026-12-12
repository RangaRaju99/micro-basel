package com.baseltrack.repository;

import com.baseltrack.entity.CalculationResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface CalculationResultRepository extends JpaRepository<CalculationResult, Long> {
    List<CalculationResult> findByCalculationRunId(Long id);
    List<CalculationResult> findByCalculationRunIdIn(Collection<Long> ids);
    List<CalculationResult> findByCalculationRunIdInAndApprovedTrue(Collection<Long> ids);
    boolean existsByCalculationRunIdAndApprovedTrue(Long id);
    boolean existsByCalculationRunId(Long id);
}
