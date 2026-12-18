package com.baseltrack.repository;

import com.baseltrack.entity.InvestigationFinding;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

/** Ordered evidence history for an investigation case.
 *
 * Module: Data Quality & Reconciliation Service
 *
 * Module Owner(s): Yogapriya, Sathish
 *
 * Responsibilities:
 * - Encapsulates database queries and persistence operations for service-owned records.
 */
public interface InvestigationFindingRepository extends JpaRepository<InvestigationFinding, Long> {
    List<InvestigationFinding> findByInvestigationIdOrderByCreatedAtAsc(Long id);
}
