package com.baseltrack.repository;

import com.baseltrack.entity.CalculationApproval;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface CalculationApprovalRepository extends JpaRepository<CalculationApproval, Long> {
    List<CalculationApproval> findByCalculationRunId(Long id);
    List<CalculationApproval> findByCalculationRunIdInAndStatus(
            Collection<Long> calculationRunIds, String status);
    boolean existsByCalculationRunIdAndStatus(Long id, String status);
}
