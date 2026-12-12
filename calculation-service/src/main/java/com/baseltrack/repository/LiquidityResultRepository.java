package com.baseltrack.repository;

import com.baseltrack.entity.LiquidityResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface LiquidityResultRepository extends JpaRepository<LiquidityResult, Long> {
    List<LiquidityResult> findByCalculationRunIdIn(Collection<Long> ids);
}
