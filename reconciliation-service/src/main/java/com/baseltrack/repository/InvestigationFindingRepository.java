package com.baseltrack.repository;

import com.baseltrack.entity.InvestigationFinding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Ordered evidence history for an investigation case. */
public interface InvestigationFindingRepository extends JpaRepository<InvestigationFinding, Long> {
    List<InvestigationFinding> findByInvestigationIdOrderByCreatedAtAsc(Long id);
}
