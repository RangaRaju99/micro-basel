package com.baseltrack.repository;

import com.baseltrack.entity.RwaResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface RwaResultRepository extends JpaRepository<RwaResult, Long> {
    List<RwaResult> findByCalculationRunIdIn(Collection<Long> ids);
}
