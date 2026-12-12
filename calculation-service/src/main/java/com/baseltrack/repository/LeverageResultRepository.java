package com.baseltrack.repository;

import com.baseltrack.entity.LeverageResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface LeverageResultRepository extends JpaRepository<LeverageResult, Long> {
    List<LeverageResult> findByCalculationRunIdIn(Collection<Long> ids);
}
