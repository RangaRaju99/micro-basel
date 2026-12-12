package com.baseltrack.repository;

import com.baseltrack.entity.CapitalResult;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;

public interface CapitalResultRepository extends JpaRepository<CapitalResult, Long> {
    List<CapitalResult> findByCalculationRunIdIn(Collection<Long> ids);
}
